# DPI Mobile

Android VPN app for DPI bypass. Built on a local Rust engine, with an iOS-style glass UI.

> Android-only project. Windows/desktop/iOS parts were removed from this fork.

## Features

- Local VPN tunnel (no remote VPN server)
- Desync modes + DNS/DoH controls
- Split tunnel by app
- Connection profiles (save/apply/rename/duplicate)
- Encrypted backup export/import (AES-GCM/PBKDF2)
- Live telemetry, logs, diagnostics export
- Widgets (small + detail) and Quick Settings tile
- 106+ locale UI (system language + manual selection)
- iOS-like glass UI (Off / Frosted / Soft / Liquid)

## Screenshots

> Add real app screenshots to `docs/screenshots/`.

| Tunnel | Settings | Apps |
|---|---|---|
| ![Tunnel](docs/screenshots/android-tunnel.png) | ![Settings](docs/screenshots/android-settings.png) | ![Apps](docs/screenshots/android-apps.png) |

## Build (Android)

Requirements:
- Android SDK / JDK 17
- Android NDK (for native Rust build)
- Rust toolchain

```bash
cd android
./gradlew :app:assembleDebug
```

Native library is built from `android/native` (Rust) and bundled by Gradle.

## Project layout

```text
android/        Android app (Kotlin/Compose) + Gradle project
android/native  Rust JNI bridge (dpi-mobile-android)
core/           Rust DPI engine crates
```

## Notes

- VPN permission is required.
- "Always-on VPN" can be configured from system VPN settings.
- Some networks may require different desync/DNS settings.

## License

MIT (see `LICENSE`).
