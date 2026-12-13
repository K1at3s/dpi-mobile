# DPI Mobile

[![CI](https://github.com/K1at3s/dpi-mobile/actions/workflows/android-ci.yml/badge.svg)](https://github.com/K1at3s/dpi-mobile/actions/workflows/android-ci.yml)
[![Version](https://img.shields.io/badge/version-0.7.0-blue)](https://github.com/K1at3s/dpi-mobile/releases)
[![Android](https://img.shields.io/badge/Android-API%2026%2B-green)](https://www.android.com)
[![Languages](https://img.shields.io/badge/locales-107-orange)](#supported-languages)
[![License](https://img.shields.io/badge/license-MIT-lightgrey)](LICENSE)

Android-native censorship-bypass client with a **local Rust DPI-desync engine**
and an iOS-style **Liquid Glass** interface. No remote VPN server, no tracking,
no accounts — the tunnel runs entirely on your device.

> **Upstream & credits:** DPI Mobile is an Android-focused fork of
> **[Vuln-Inc/vdpi](https://github.com/Vuln-Inc/vdpi)**. The core anti-DPI
> engine — the desync pipeline, TLS record/fragmentation strategies and the
> userspace TUN stack (`vdpi-core`, `vdpi-tun`) — is inherited from Vuln-Inc's
> vdpi infrastructure and kept in sync with upstream releases. This fork adds
> the Android-only app shell, the Liquid Glass UI, full 107-locale
> localization, signed releases and verified in-app updates. All credit for
> the engine design goes to the Vuln-Inc team.

## Screenshots

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/tunnel.png" width="290" alt="Tunnel screen"><br><b>Tunnel</b> — one-tap connect, live profile</td>
    <td align="center"><img src="docs/screenshots/settings.png" width="290" alt="Settings screen"><br><b>Settings</b> — desync engine &amp; DNS controls</td>
  </tr>
</table>

## Features

- **Local userspace VPN tunnel** — traffic is desynced on-device in Rust; no third-party VPN server ever sees it
- **11-stage desync engine** (see table below) with automatic stage escalation/repair, plus UDP low-TTL decoy pre-burst
- **DNS over HTTPS** presets (Cloudflare, Google, AdGuard, …) and custom resolvers
- **QUIC blocking** toggle for networks that steer QUIC to throttled paths
- **Per-app split tunneling** — include/exclude individual apps without `QUERY_ALL_PACKAGES`
- **Connection profiles** — save, apply, rename, duplicate, delete, with active-profile badge
- **Diagnostics & ISP auto-probe** — one-tap probe of your ISP's DPI behavior, exportable report (logs, config, device, telemetry, crash log)
- **Encrypted backup** export/import (AES-GCM / PBKDF2)
- **Widgets** (small + 2×2 detail), **Quick Settings tiles**, opt-in **reconnect after reboot**, pause-5-min notification action
- **Live telemetry & engine console** — searchable/filterable logs, copy-to-clipboard (marked sensitive)
- **In-app updates** — downloaded from GitHub Releases, host-allowlisted and **SHA-256 verified** against `SHA256SUMS.txt` before install; cancel/retry states included

### Desync stages

| # | Stage | Strategy |
|---|-------|----------|
| 1 | Combo | Multi-record TLS split + automatic repair ladder |
| 2 | OOB SNI | Out-of-band data on the SNI segment |
| 3 | Multi + OOB | Multiple TLS records + OOB |
| 4 | Fine Fragment | Byte-level TCP fragmentation of the first packet |
| 5 | Deep Storm | Aggressive multi-record storm |
| 6 | Slow SNI | Slow, paced SNI slicing |
| 7 | Passthrough | Direct passthrough (baseline) |
| 8 | Micro-Paced SNI | Micro-paced SNI lead segments |
| 9 | Record Flood + OOB | TLS record flood with OOB |
| 10 | TLS Header Split | Reverse TLS header split |
| 11 | Hybrid Max | Combined maximum strategy |

## Interface

- **Liquid Glass** design language modeled on Apple's HIG materials —
  four glass modes: **Off / Frosted (regular) / Soft / Liquid (clear)**,
  with a real AGSL lens shader, specular highlights and edge rim light
- Floating glass tab bar (Tunnel · Apps · Settings) with lens-drag thumb
- System / Dark / Light appearance, grouped iOS-style cards, full-contrast
  segmented controls in the light theme
- RTL-aware layout (Arabic, Persian, Hebrew, Urdu, Pashto, Sindhi, Uyghur, Yiddish and more)

## Supported languages

The UI is **fully translated into 107 locales** (378 strings each, including
in-app update and auto-probe flows). The app follows your system language by
default, and any language can also be picked manually in Settings
(flag icon, searchable bottom sheet).

<details>
<summary>All 107 supported locales &amp; codes</summary>

```text
af, am, ar, as, az, be, bg, bn, bs, ca, cs, cy, da, de, el, en, eo, es, et,
eu, fa, fi, fil, fr, fy, ga, gd, gl, gu, ha, he, hi, hr, ht, hu, hy, id, ig,
is, it, ja, jw, ka, kk, km, kn, ko, ku, ky, lb, lo, lt, lv, mg, mi, mk, ml,
mn, mr, ms, mt, my, nb, ne, nl, no, ny, or, pa, pl, ps, pt, pt-br, ro, ru,
sd, si, sk, sl, sm, sn, so, sq, sr, st, su, sv, sw, ta, te, tg, th, tk, tl,
tr, tt, ug, uk, ur, uz, vi, xh, yi, yo, zh-cn, zh-tw, zu
```

</details>

Including English, Türkçe, Deutsch, Español, Français, Italiano, Português,
Русский, العربية, فارسی, עברית, हिन्दी, 日本語, 한국어, 简体中文, 繁體中文 and
100+ more.

## Download & install

Signed universal APKs are published on the
[GitHub Releases page](https://github.com/K1at3s/dpi-mobile/releases) together
with `SHA256SUMS.txt`. Verify before installing:

```powershell
Get-FileHash .\dpi-mobile-android-universal.apk -Algorithm SHA256
```

and compare with the hash in `SHA256SUMS.txt`.

> **Note:** because the app is sideloaded, Google Play Protect may warn about
> "unverified" builds. The APK is open-source-built by GitHub Actions from this
> repository and signed with the release key — if the SHA-256 above matches,
> the file is genuine. You can also install it via ADB:
> `adb install dpi-mobile-android-universal.apk`

## Build from source

GitHub Actions builds everything (see `.github/workflows/`); locally you need:

- JDK 17, Android SDK (API 36), Android NDK 27
- Rust stable toolchain + `cargo-ndk` (`cargo install cargo-ndk`)

```bash
# 1) Build the native JNI libraries for arm64-v8a / armeabi-v7a / x86_64
./android/scripts/build-native.sh

# 2) Build the app (debug-signed by default; release signing reads
#    VDPI_KEYSTORE_PATH / VDPI_KEYSTORE_PASSWORD / VDPI_KEY_ALIAS / VDPI_KEY_PASSWORD)
cd android
./gradlew :app:assembleDebug   # or :app:assembleRelease / :app:lintDebug :app:testDebugUnitTest
```

## Project layout

```text
android/        Android app (Kotlin / Jetpack Compose) + Gradle project
android/native  Rust JNI bridge (dpi-mobile-android)
core/           Rust DPI engine crates (from Vuln-Inc/vdpi)
docs/screenshots/  README screenshots
```

## Privacy & security notes

- No backend server, no analytics, no ads; the engine runs locally
- `android:allowBackup="false"`, cleartext traffic disabled
- In-app updates are restricted to an HTTPS host allowlist and verified
  against `SHA256SUMS.txt` before the installer is launched
- Split tunneling uses a launcher-intent `<queries>` block instead of
  `QUERY_ALL_PACKAGES`

## License

MIT — see [`LICENSE`](LICENSE). Upstream engine originates from
[Vuln-Inc/vdpi](https://github.com/Vuln-Inc/vdpi) (MIT).
