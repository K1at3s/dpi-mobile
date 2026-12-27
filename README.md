# DPI Mobile

[![CI](https://github.com/K1at3s/dpi-mobile/actions/workflows/android-ci.yml/badge.svg)](https://github.com/K1at3s/dpi-mobile/actions/workflows/android-ci.yml)
[![Version](https://img.shields.io/badge/version-0.7.7-blue)](https://github.com/K1at3s/dpi-mobile/releases)
[![Android](https://img.shields.io/badge/Android-API%2026%2B-green)](https://www.android.com)
[![Languages](https://img.shields.io/badge/locales-107-orange)](#supported-languages)
[![License](https://img.shields.io/badge/license-MIT-lightgrey)](LICENSE)

<p align="center">
  <a href="https://buymeacoffee.com/haki27">
    <img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me A Coffee" height="50">
  </a>
</p>

**English** | [Türkçe](#turkce)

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

<p align="center"><img src="docs/screenshots/android-showcase.png" width="900" alt="DPI Mobile screens: Settings, Tunnel and Diagnostics"></p>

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
- **Low-end friendly defaults** — weak devices (low RAM / low-end flag / pre-GLES3 GPU) start with glass **off** on first run so the UI never janks; you can re-enable any glass mode in Settings anytime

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
with `SHA256SUMS.txt`. Release notes are generated from
[`CHANGELOG.md`](CHANGELOG.md). Verify before installing:

```powershell
Get-FileHash .\dpi-mobile-android-universal.apk -Algorithm SHA256
```

and compare with the hash in `SHA256SUMS.txt`.

> **Note:** because the app is sideloaded, Google Play Protect may warn about
> "unverified" builds. The APK is open-source-built by GitHub Actions from this
> repository and signed with the release key — if the SHA-256 above matches,
> the file is genuine. You can also install it via ADB:
> `adb install dpi-mobile-android-universal.apk`

## Building from source

### Easiest: GitHub Actions (uses this repo's own infrastructure)

1. Fork this repository to your GitHub account.
2. Go to the **Actions** tab and run one of the workflows:
   - **Android CI** — lint + unit tests on every push/PR.
   - **Android Debug Build** — produces a downloadable debug APK artifact.
   - **Android Release (Signed)** — produces the signed release APK +
     `SHA256SUMS.txt`; needs the keystore secrets described below, otherwise
     enable only the first two. On a `v*` tag push it also publishes the
     GitHub Release with notes taken from `CHANGELOG.md`.
3. Download the result from the workflow run's **Artifacts** section.

### Local build

Prerequisites:

- **JDK 17** (Temurin recommended)
- **Android SDK** platform 36 + build-tools 36, and **NDK 27.2.12479018**
- **Rust** stable with targets `aarch64-linux-android`,
  `armv7-linux-androideabi`, `x86_64-linux-android`
- **cargo-ndk**: `cargo install cargo-ndk --locked`
- On Windows, run the shell scripts from **Git Bash** or **WSL**

```bash
# 1) Build the native JNI libraries (arm64-v8a / armeabi-v7a / x86_64)
#    -> android/app/src/main/jniLibs/*/libdpi_mobile_android.so
#    (Gradle's verifyNativeLibs task fails the build without them)
./android/scripts/build-native.sh

# 2) Build the app
cd android
./gradlew :app:assembleDebug                    # debug APK (applicationIdSuffix .debug)
./gradlew :app:lintDebug :app:testDebugUnitTest # lint + unit tests
./gradlew :app:assembleRelease                  # release build
```

Release signing (optional, for your own key):

```bash
export VDPI_KEYSTORE_PATH=/path/to/your-release.jks
export VDPI_KEYSTORE_PASSWORD=...
export VDPI_KEY_ALIAS=...
export VDPI_KEY_PASSWORD=...
./gradlew :app:assembleRelease
```

Without these variables the release build falls back to debug signing.
CI instead passes `-Pandroid.injected.signing.*` properties from GitHub
secrets. Outputs land in `android/app/build/outputs/apk/{debug,release}/`.

## Project layout

```text
android/        Android app (Kotlin / Jetpack Compose) + Gradle project
android/native  Rust JNI bridge (dpi-mobile-android)
core/           Rust DPI engine crates (from Vuln-Inc/vdpi)
.github/        GitHub Actions workflows + composite native-build action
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
[Vuln-Inc/vdpi](https://github.com/Vuln-Inc/vdpi) (MIT). The Liquid Glass
backdrop effects use the [Kyant Backdrop](https://github.com/Kyant0/AndroidLiquidGlass)
library (Apache-2.0, vendored — see `android/app/src/main/java/com/kyant/backdrop/NOTICE.md`).

---

<a id="turkce"></a>

# DPI Mobile <sub>(Türkçe)</sub>

[![CI](https://github.com/K1at3s/dpi-mobile/actions/workflows/android-ci.yml/badge.svg)](https://github.com/K1at3s/dpi-mobile/actions/workflows/android-ci.yml)
[![Sürüm](https://img.shields.io/badge/version-0.7.7-blue)](https://github.com/K1at3s/dpi-mobile/releases)
[![Android](https://img.shields.io/badge/Android-API%2026%2B-green)](https://www.android.com)
[![Diller](https://img.shields.io/badge/locales-107-orange)](#desteklenen-diller)
[![Lisans](https://img.shields.io/badge/license-MIT-lightgrey)](LICENSE)

[English](#dpi-mobile) | **Türkçe**

Yerel Rust DPI‑desync motoru ve iOS tarzı **Liquid Glass** arayüzüyle çalışan,
Android'e özgü sansür aşma istemcisi. Uzak VPN sunucusu yok, takip yok, hesap
yok — tünel tamamen cihazınızda çalışır.

> **Upstream & kaynak:** DPI Mobile, **[Vuln-Inc/vdpi](https://github.com/Vuln-Inc/vdpi)**
> projesinin Android odaklı bir çatalıdır (fork). Temel anti‑DPI motoru —
> desync hattı, TLS kayıt/parçalama stratejileri ve kullanıcı alanı TUN
> yığını (`vdpi-core`, `vdpi-tun`) — Vuln‑Inc'in vdpi altyapısından alınmış
> olup upstream sürümlerle senkron tutulur. Bu çatal; Android uygulama
> kabuğunu, Liquid Glass arayüzünü, 107 dilde tam yerelleştirmeyi, imzalı
> sürümleri ve doğrulanmış uygulama içi güncellemeleri ekler. Motor
> tasarımının tüm kredisi Vuln‑Inc ekibine aittir.

## Ekran görüntüleri

<p align="center"><img src="docs/screenshots/android-showcase.png" width="900" alt="DPI Mobile ekranları: Ayarlar, Tünel ve Tanılama"></p>

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/tunnel.png" width="290" alt="Tünel ekranı"><br><b>Tünel</b> — tek dokunuşla bağlanma, canlı profil</td>
    <td align="center"><img src="docs/screenshots/settings.png" width="290" alt="Ayarlar ekranı"><br><b>Ayarlar</b> — desync motoru &amp; DNS denetimleri</td>
  </tr>
</table>

## Özellikler

- **Yerel kullanıcı alanı VPN tüneli** — trafik Rust ile cihazda desync edilir; hiçbir üçüncü taraf VPN sunucusu görmez
- **11 aşamalı desync motoru** (aşağıdaki tablo) otomatik aşama yükseltme/onarımı ve UDP düşük‑TTL tuzak paketi (pre‑burst) ile
- **DNS over HTTPS** hazır ayarları (Cloudflare, Google, AdGuard, …) ve özel çözümleyiciler
- **QUIC engelleme** anahtarı — QUIC'i kısılan yollara yönlendiren ağlar için
- **Uygulama bazlı bölünmüş tünel** — `QUERY_ALL_PACKAGES` olmadan uygulama seçimi
- **Bağlantı profilleri** — kaydet, uygula, yeniden adlandır, çoğalt, sil; aktif profil rozetiyle
- **Tanılama & ISS otomatik probu** — ISS'in DPI davranışını tek dokunuşla ölçen prob, dışa aktarılabilir rapor (günlükler, ayar, cihaz, telemetri, çökme kaydı)
- **Şifreli yedek** dışa/içe aktarma (AES‑GCM / PBKDF2)
- **Widget'lar** (küçük + 2×2 detay), **Hızlı Ayarlar döşemeleri**, isteğe bağlı **cihaz yeniden açılınca bağlanma**, bildirime 5 dk duraklatma eylemi
- **Canlı telemetri & motor konsolu** — aranabilir/filtrelenebilir günlükler, panoya kopyalama (hassas işaretli)
- **Uygulama içi güncellemeler** — GitHub Releases'ten indirilir, ana makine allowlist'iyle sınırlanır ve kurulmadan önce `SHA256SUMS.txt` ile **SHA‑256 doğrulanır**; iptal/tekrar deneme durumları dahil
- **Düşük donanıma uygun varsayılanlar** — zayıf cihazlar (düşük RAM / Android'in low‑RAM bayrağı / GLES3 öncesi GPU) ilk açılışta camı **kapalı** başlatır; arayüz takılmaz. İstediğinizde Ayarlar'dan cam modunu geri açabilirsiniz

### Desync aşamaları

| # | Aşama | Strateji |
|---|-------|----------|
| 1 | Kombo | Çok kayıtlı TLS bölme + otomatik onarım merdiveni |
| 2 | OOB SNI | SNI segmentinde bant dışı (out‑of‑band) veri |
| 3 | Multi + OOB | Birden çok TLS kaydı + OOB |
| 4 | Fine Fragment | İlk pakette bayt düzeyinde TCP parçalama |
| 5 | Deep Storm | Agresif çok kayıt fırtınası |
| 6 | Slow SNI | Yavaş, tempolu SNI dilimleme |
| 7 | Passthrough | Doğrudan geçiş (temel çizgi) |
| 8 | Micro‑Paced SNI | Mikro tempolu SNI ön segmentleri |
| 9 | Record Flood + OOB | OOB ile TLS kayıt seli |
| 10 | TLS Header Split | Ters TLS başlığı bölme |
| 11 | Hybrid Max | Birleşik maksimum strateji |

## Arayüz

- Apple'ın HIG materyallerinden modellenen **Liquid Glass** tasarım dili —
  dört cam modu: **Kapalı / Buzlu (regular) / Yumuşak / Sıvı (clear)**;
  gerçek AGSL lens shader'ı, parlama vurguları ve kenar ışık halkası ile
- Yüzen cam sekme çubuğu (Tünel · Uygulamalar · Ayarlar) ve lens‑sürüklemeli başparmak
- Sistem / Koyu / Açık görünüm, iOS tarzı gruplanmış kartlar, açık temada tam kontrastlı segment denetimleri
- RTL uyumlu yerleşim (Arapça, Farsça, İbranice, Urduca, Peştuca, Sindhi, Uygurca, Yidiş ve daha fazlası)

## Desteklenen diller

Arayüz **107 dile tam olarak çevrilidir** (her dilde 378 metin; uygulama içi
güncelleme ve otomatik prob akışları dahil). Uygulama varsayılan olarak
sistem dilinizi izler; herhangi bir dil Ayarlar'dan elle de seçilebilir
(bayrak simgesi, aranabilir alt sayfa).

<details>
<summary>Desteklenen 107 dil ve kodları</summary>

```text
af, am, ar, as, az, be, bg, bn, bs, ca, cs, cy, da, de, el, en, eo, es, et,
eu, fa, fi, fil, fr, fy, ga, gd, gl, gu, ha, he, hi, hr, ht, hu, hy, id, ig,
is, it, ja, jw, ka, kk, km, kn, ko, ku, ky, lb, lo, lt, lv, mg, mi, mk, ml,
mn, mr, ms, mt, my, nb, ne, nl, no, ny, or, pa, pl, ps, pt, pt-br, ro, ru,
sd, si, sk, sl, sm, sn, so, sq, sr, st, su, sv, sw, ta, te, tg, th, tk, tl,
tr, tt, ug, uk, ur, uz, vi, xh, yi, yo, zh-cn, zh-tw, zu
```

</details>

English, Türkçe, Deutsch, Español, Français, Italiano, Português, Русский,
العربية, فارسی, עברית, हिन्दी, 日本語, 한국어, 简体中文, 繁體中文 ve 100'den
fazlası dahil.

## İndirme & kurulum

İmzalı evrensel APK'lar [GitHub Releases](https://github.com/K1at3s/dpi-mobile/releases)
sayfasında `SHA256SUMS.txt` dosyasıyla birlikte yayınlanır. Sürüm notları
[`CHANGELOG.md`](CHANGELOG.md) dosyasından üretilir. Kurmadan önce doğrulayın:

```powershell
Get-FileHash .\dpi-mobile-android-universal.apk -Algorithm SHA256
```

Sonucu `SHA256SUMS.txt` içindeki değerle karşılaştırın.

> **Not:** Uygulama cihazınıza yandan yüklendiği için Google Play Protect
> "doğrulanmamış" uyarısı verebilir. APK, bu depodan GitHub Actions ile açık
> kaynak olarak derlenir ve sürüm anahtarıyla imzalanır — yukarıdaki SHA‑256
> eşleşiyorsa dosya gerçektir. ADB ile de kurabilirsiniz:
> `adb install dpi-mobile-android-universal.apk`

## Kaynaktan derleme

### En kolayı: GitHub Actions (bu deponun kendi altyapısıyla)

1. Bu depoyu GitHub hesabınıza fork'layın.
2. **Actions** sekmesinden bir iş akışını çalıştırın:
   - **Android CI** — her push/PR'da lint + birim testleri.
   - **Android Debug Build** — indirilebilir bir debug APK artefaktı üretir.
   - **Android Release (Signed)** — imzalı sürüm APK'sı + `SHA256SUMS.txt`
     üretir; aşağıdaki anahtar sırları gerekir, yoksa ilk ikisini kullanın.
     `v*` etiketi push'unda GitHub Release'i de yayınlar ve notlarını
     `CHANGELOG.md`'den alır.
3. Sonucu iş akışı çalıştırmasının **Artifacts** bölümünden indirin.

### Yerel derleme

Gereksinimler:

- **JDK 17** (Temurin önerilir)
- **Android SDK** platform 36 + build-tools 36 ve **NDK 27.2.12479018**
- `aarch64-linux-android`, `armv7-linux-androideabi`, `x86_64-linux-android`
  hedefleriyle **Rust** stable
- **cargo‑ndk**: `cargo install cargo-ndk --locked`
- Windows'ta kabuk komutlarını **Git Bash** veya **WSL** ile çalıştırın

```bash
# 1) Native JNI kütüphanelerini derleyin (arm64-v8a / armeabi-v7a / x86_64)
#    -> android/app/src/main/jniLibs/*/libdpi_mobile_android.so
#    (Gradle'ın verifyNativeLibs görevi yoksa derlemeyi durdurur)
./android/scripts/build-native.sh

# 2) Uygulamayı derleyin
cd android
./gradlew :app:assembleDebug                    # debug APK (.debug ekiyle)
./gradlew :app:lintDebug :app:testDebugUnitTest # lint + birim testleri
./gradlew :app:assembleRelease                  # sürüm derlemesi
```

Sürüm imzalama (isteğe bağlı, kendi anahtarınızla):

```bash
export VDPI_KEYSTORE_PATH=/path/to/your-release.jks
export VDPI_KEYSTORE_PASSWORD=...
export VDPI_KEY_ALIAS=...
export VDPI_KEY_PASSWORD=...
./gradlew :app:assembleRelease
```

Bu değişkenler yoksa sürüm derlemesi debug imzasına düşer. CI ise GitHub
sırlarından `-Pandroid.injected.signing.*` özelliklerini geçirir. Çıktılar
`android/app/build/outputs/apk/{debug,release}/` altına gelir.

## Proje yapısı

```text
android/        Android uygulaması (Kotlin / Jetpack Compose) + Gradle projesi
android/native  Rust JNI köprüsü (dpi-mobile-android)
core/           Rust DPI motoru paketleri (Vuln-Inc/vdpi'den)
.github/        GitHub Actions iş akışları + birleşik native derleme eylemi
docs/screenshots/  README ekran görüntüleri
```

## Gizlilik & güvenlik notları

- Arka uç sunucusu, analiz (analytics) veya reklam yok; motor yerelde çalışır
- `android:allowBackup="false"`, düz metin (cleartext) trafik devre dışı
- Uygulama içi güncellemeler bir HTTPS ana makine allowlist'iyle sınırlanır ve
  kurucu başlatılmadan önce `SHA256SUMS.txt` ile doğrulanır
- Bölünmüş tünel, `QUERY_ALL_PACKAGES` yerine başlatıcı‑niyetli bir `<queries>`
  bloğu kullanır

## Lisans

MIT — bkz. [`LICENSE`](LICENSE). Upstream motoru
[Vuln-Inc/vdpi](https://github.com/Vuln-Inc/vdpi) kökenlidir (MIT). Liquid Glass
backdrop efektleri [Kyant Backdrop](https://github.com/Kyant0/AndroidLiquidGlass)
kütüphanesini kullanır (Apache-2.0, vendored — bkz.
`android/app/src/main/java/com/kyant/backdrop/NOTICE.md`).
