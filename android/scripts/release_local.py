"""Build, test, sign and optionally publish a release on this machine, without GitHub Actions.

    python android/scripts/release_local.py             build, test, sign and verify; publishes nothing
    python android/scripts/release_local.py --publish   the same, then push main, tag and create the release

Paths come from the environment, or from android/release.local.properties (git-ignored, KEY=VALUE lines):

    ANDROID_HOME         Android SDK with build-tools 36.0.0 and an NDK
    ANDROID_NDK_HOME     optional; defaults to the newest NDK in the SDK
    CARGO_HOME           optional; for a Rust toolchain that is not on PATH
    RUSTUP_HOME          optional
    DPIM_KEYSTORE        path of the release keystore
    DPIM_KEYSTORE_INFO   text file with alias=, store_password= and key_password= lines

Passwords go to apksigner through its environment only and are never printed.
"""
import argparse
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import time
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
ANDROID = ROOT / "android"
OUT = ROOT / "dist"
REPO = "K1at3s/dpi-mobile"
APP_ID = "com.k1at3s.dpimobile"
ABIS = ("arm64-v8a", "armeabi-v7a", "x86_64")
ASSET = "dpi-mobile-android-universal.apk"
# "What's new" in the app reads this asset, so its name must not change.
NOTES_ASSET = "release-notes.json"
# Public certificate fingerprint. An APK signed with anything else cannot update existing installs.
CERT_SHA256 = "a92eeeac360548a85b2ea3040aaea2549a414b6c26be31ee5779cad56c99203c"
LOCAL_CONFIG = ANDROID / "release.local.properties"
CONFIG_KEYS = ("ANDROID_HOME", "ANDROID_NDK_HOME", "CARGO_HOME", "RUSTUP_HOME", "DPIM_KEYSTORE", "DPIM_KEYSTORE_INFO")
LOW_PRIORITY = {"creationflags": subprocess.BELOW_NORMAL_PRIORITY_CLASS} if os.name == "nt" else {}


def fail(message):
    sys.exit(f"error: {message}")


def read_pairs(path):
    pairs = {}
    for line in path.read_text(encoding="utf-8-sig").splitlines():
        key, sep, value = line.partition("=")
        if sep and not key.lstrip().startswith("#"):
            pairs[key.strip()] = value.strip()
    return pairs


def output(*cmd, **kwargs):
    result = subprocess.run([str(c) for c in cmd], capture_output=True, text=True, encoding="utf-8",
                            errors="replace", cwd=ROOT, **kwargs)
    if result.returncode:
        fail(f"{Path(str(cmd[0])).name} {cmd[1]} failed:\n{result.stdout}{result.stderr}")
    return result.stdout.strip()


def step(name, cmd, cwd=ROOT, env=None):
    print(f"\n== {name}", flush=True)
    started = time.monotonic()
    if subprocess.run([str(c) for c in cmd], cwd=cwd, env=env, **LOW_PRIORITY).returncode:
        fail(f"{name} failed")
    print(f"-- {name}: {time.monotonic() - started:.0f}s", flush=True)


def load_config():
    env = dict(os.environ)
    if LOCAL_CONFIG.is_file():
        for key, value in read_pairs(LOCAL_CONFIG).items():
            if key in CONFIG_KEYS:
                env.setdefault(key, value)
    for key in ("ANDROID_HOME", "DPIM_KEYSTORE", "DPIM_KEYSTORE_INFO"):
        if not env.get(key):
            fail(f"{key} is not set (environment or {LOCAL_CONFIG.relative_to(ROOT)})")
        if not Path(env[key]).exists():
            fail(f"{key} does not exist: {env[key]}")
    if not env.get("ANDROID_NDK_HOME"):
        ndks = sorted((Path(env["ANDROID_HOME"]) / "ndk").glob("*"),
                      key=lambda p: [int(n) for n in re.findall(r"\d+", p.name)])
        if not ndks:
            fail("no NDK found in ANDROID_HOME/ndk")
        env["ANDROID_NDK_HOME"] = str(ndks[-1])
    if env.get("CARGO_HOME"):
        env["PATH"] = str(Path(env["CARGO_HOME"]) / "bin") + os.pathsep + env["PATH"]
    for tool in ("cargo", "cargo-ndk", "java"):
        if not shutil.which(tool, path=env["PATH"]):
            fail(f"{tool} was not found")
    return env


def read_version():
    return re.search(r'(?m)^version\s*=\s*"([^"]+)"', (ROOT / "Cargo.toml").read_text(encoding="utf-8"))[1]


def release_notes(version):
    text = (ROOT / "CHANGELOG.md").read_text(encoding="utf-8")
    section = re.search(r"^## \[" + re.escape(version) + r"\][^\n]*\n(.*?)(?=^## \[|\Z)", text, re.M | re.S)
    if not section or not section[1].strip():
        fail(f"CHANGELOG.md has no notes for {version}")
    return f"""## DPI Mobile v{version}

{section[1].strip()}

### Download & verify

- `{ASSET}` — signed universal build (arm64-v8a, armeabi-v7a, x86_64)
- `SHA256SUMS.txt` — verify with `sha256sum -c SHA256SUMS.txt` (Linux/macOS) or `Get-FileHash -Algorithm SHA256` (PowerShell)

Full changelog: [CHANGELOG.md](https://github.com/{REPO}/blob/main/CHANGELOG.md)
"""


def copy_app_notes(version):
    """Copy release-notes/<version>.json, the "What's new" text of the app, after checking its languages."""
    source = ROOT / "release-notes" / f"{version}.json"
    if not source.is_file():
        fail(f"{source.relative_to(ROOT)} is missing; write its \"en\" and \"tr\" items, then run "
             f"android/scripts/translate_i18n.py --release-notes {version}")
    notes = json.loads(source.read_text(encoding="utf-8"))
    languages = {p.stem for p in (ANDROID / "app/src/main/assets/i18n").glob("*.json")}
    missing = sorted(code for code in languages if len(notes.get(code, [])) != len(notes["en"]))
    if missing:
        fail(f"{source.relative_to(ROOT)} is incomplete for: {', '.join(missing)}")
    (OUT / NOTES_ASSET).write_bytes(source.read_bytes())


def check_publishable(tag):
    if output("git", "status", "--porcelain"):
        fail("the working tree has uncommitted changes")
    if output("git", "branch", "--show-current") != "main":
        fail("publishing is only allowed from main")
    output("git", "fetch", "origin", "main", "--tags")
    if output("git", "rev-list", "--count", "HEAD..origin/main") != "0":
        fail("origin/main has commits that are not here; pull first")
    if output("git", "ls-remote", "--tags", "origin", f"refs/tags/{tag}") or output("git", "tag", "--list", tag):
        fail(f"tag {tag} already exists")
    if "[skip ci]" not in output("git", "log", "-1", "--format=%B"):
        fail("the last commit needs [skip ci], so a workflow cannot replace the APK")


def sign_and_verify(env, version):
    tools = Path(env["ANDROID_HOME"]) / "build-tools" / "36.0.0"
    exe = ".exe" if os.name == "nt" else ""
    source = ANDROID / "app/build/outputs/apk/github/release/app-github-release.apk"
    apk = OUT / ASSET
    info = read_pairs(Path(env["DPIM_KEYSTORE_INFO"]))
    apksigner = ["java", "--enable-native-access=ALL-UNNAMED", "-jar", str(tools / "lib" / "apksigner.jar")]

    def try_sign(key_password):
        sign_env = dict(env, KS_PASS=info["store_password"], KEY_PASS=key_password)
        return subprocess.run(
            apksigner + ["sign", "--ks", env["DPIM_KEYSTORE"], "--ks-key-alias", info["alias"],
                         "--ks-pass", "env:KS_PASS", "--key-pass", "env:KEY_PASS",
                         "--v4-signing-enabled", "false", "--out", str(apk), str(source)],
            env=sign_env, capture_output=True, text=True)

    # PKCS12 keystores normally protect the key with the store password.
    result = try_sign(info["store_password"])
    if result.returncode and info.get("key_password"):
        result = try_sign(info["key_password"])
    if result.returncode:
        text = result.stdout + result.stderr
        for key in ("store_password", "key_password"):
            if info.get(key):
                text = text.replace(info[key], "***")
        fail("signing failed:\n" + text)

    certs = set(re.findall(r"certificate SHA-256 digest: (\w+)", output(*apksigner, "verify", "--print-certs", apk)))
    if certs != {CERT_SHA256}:
        fail(f"unexpected signing certificate: {certs}")
    output(tools / f"zipalign{exe}", "-c", "-P", "16", "4", apk)
    libs = {n for n in zipfile.ZipFile(apk).namelist() if n.endswith("/libdpi_mobile_android.so")}
    if libs != {f"lib/{abi}/libdpi_mobile_android.so" for abi in ABIS}:
        fail(f"unexpected engine libraries: {sorted(libs)}")
    badging = output(tools / f"aapt2{exe}", "dump", "badging", apk)
    if f"name='{APP_ID}'" not in badging or f"versionName='{version}'" not in badging:
        fail("the APK has the wrong package name or version:\n" + badging.splitlines()[0])
    if "application-debuggable" in badging:
        fail("the APK is debuggable")
    digest = hashlib.sha256(apk.read_bytes()).hexdigest()
    (OUT / "SHA256SUMS.txt").write_bytes(f"{digest}  {ASSET}\n".encode())
    print(f"\nSigned and verified: {apk}\nSHA-256: {digest}")
    return digest


def publish(tag, digest):
    print(f"\n== Publish {tag}", flush=True)
    output("git", "push", "origin", "main")
    output("git", "tag", tag)
    output("git", "push", "origin", tag)
    print(output("gh", "release", "create", tag, OUT / ASSET, OUT / "SHA256SUMS.txt",
                 OUT / NOTES_ASSET, "--verify-tag", "--title", tag, "--notes-file", OUT / "release-notes.md", "-R", REPO))
    check = OUT / "download-check"
    output("gh", "release", "download", tag, "-p", ASSET, "-D", check, "--clobber", "-R", REPO)
    if hashlib.sha256((check / ASSET).read_bytes()).hexdigest() != digest:
        fail("the published APK differs from the local one")
    print("The published APK matches the local one.")


def main():
    parser = argparse.ArgumentParser(description="Build, test, sign and optionally publish a release locally.")
    parser.add_argument("--publish", action="store_true", help="push main, tag and create the GitHub release")
    parser.add_argument("--jobs", type=int, default=min(4, os.cpu_count() or 1),
                        help="CPU cores to use (default: up to 4, to keep the machine cool)")
    args = parser.parse_args()

    version = read_version()
    tag = f"v{version}"
    if args.publish:
        check_publishable(tag)
    env = load_config()
    OUT.mkdir(exist_ok=True)
    (OUT / "release-notes.md").write_text(release_notes(version), encoding="utf-8", newline="\n")
    copy_app_notes(version)
    env["CARGO_BUILD_JOBS"] = str(args.jobs)
    print(f"DPI Mobile {version}, {args.jobs} cores")

    cargo = shutil.which("cargo", path=env["PATH"])
    targets = [arg for abi in ABIS for arg in ("-t", abi)]
    step("Native libraries", [cargo, "ndk", "-P", "26", *targets, "-o", "android/app/src/main/jniLibs",
                              "build", "-p", "dpi-mobile-android", "--release", "--locked"], env=env)
    step("Rust tests", [cargo, "test", "-p", "vdpi-core", "-p", "vdpi-tun", "-p", "dpi-mobile-android",
                        "--locked", "--", f"--test-threads={args.jobs}"], env=env)
    gradlew = [str(ANDROID / "gradlew.bat")] if os.name == "nt" else ["sh", str(ANDROID / "gradlew")]
    # --no-daemon ends only this build's process; "gradlew --stop" would also kill other projects' builds.
    step("Android tests, lint and release build",
         gradlew + ["--no-daemon", f"--max-workers={args.jobs}", "--priority=low",
                    f"-Dorg.gradle.jvmargs=-Xmx3g -XX:ActiveProcessorCount={args.jobs} -Dfile.encoding=UTF-8",
                    "-Pkotlin.compiler.execution.strategy=in-process", ":app:testGithubDebugUnitTest",
                    ":app:lintGithubDebug", ":app:lintFdroidDebug", ":app:assembleGithubRelease",
                    "--console=plain"], cwd=ANDROID, env=env)
    digest = sign_and_verify(env, version)
    if args.publish:
        publish(tag, digest)
    else:
        print("Nothing was published. Use --publish to release this version.")


if __name__ == "__main__":
    main()
