# Changelog

All notable changes to **DPI Mobile** (Android) are documented here.

## [Unreleased]

## [0.7.10] - 2026-12-30

### Changed
- "What's new" is now shown in the language of the app. Each release carries short notes in all 107 languages; the English text of the release page is used when they cannot be loaded.
- The tunnel now comes back by itself when Android closes the app in the background, instead of staying off without a notice. Phones with their own autostart control, such as Xiaomi with HyperOS, block this until autostart is allowed for DPI Mobile. On Xiaomi phones, Settings now has a row that opens the autostart permission.
- Long-pressing the Quick Settings tile opens Settings also when the app is already running.
- The share dialog of the engine log is now translated.

### Fixed
- App lock: rotating the screen no longer locks the app again, and the result of a profile QR scan is no longer lost.
- Reopening the app from Recents after a "Connect" shortcut, widget or tile launch no longer reconnects the tunnel.
- An outdated "Pause 5 min" button no longer starts a stopped tunnel five minutes later.
- Importing a backup no longer clears the profiles chosen for Wi-Fi and mobile data.
- Tunnel state updates from different threads can no longer overwrite each other.

### Security
- Other apps could make DPI Mobile start the tunnel by launching it with a special intent. Only the app itself, its shortcut, widgets and tiles can do that now.
- With the app lock on, the notification and the widgets no longer control the tunnel; they open the app. The app also locks after two minutes when it is left through a file picker, share sheet or permission screen.
- Profile QR codes carry only connection settings. Preferences such as the language, the app lock and the per-network profiles are left out, and scanned codes are cleaned before import.
- URLs are now removed from the crash log that is added to a diagnostics export.
- DNS transaction ids of plain UDP queries use a random seed.
- Updated `etherparse` and `serde_json` to versions without known advisories. The reported problems did not affect the app.
- The Gradle download is now verified by checksum when building from source.

## [0.7.9] - 2026-12-28

### Added
- Added a trusted Wi-Fi rule: while the tunnel is on, it pauses on the Wi-Fi networks you choose and starts again when you leave. Connecting by hand on such a network overrides the rule until the network changes. The rule is off until you add a network, and it is ignored while Android's "Block connections without VPN" is on.
- The app now declares location permissions. They are requested only when you add a trusted Wi-Fi network, because Android does not reveal the Wi-Fi name without them. The app does not read your location, and the saved names stay on the device and are not part of backups, profiles or diagnostics.
- Added `android/scripts/release_local.py`, which builds, tests, signs and verifies a release on a local machine and publishes it with `--publish`.

### Fixed
- Fixed connection history: ended sessions were not saved.
- "What's new" in Settings showed the notes of a much older version. It now loads the release notes of the installed version from GitHub after each update and keeps them for offline use.
- Saving, copying or importing a profile when 12 are already stored no longer deletes the last one. The app now says that the list is full.
- Auto-Probe no longer reports a blocked host as a plain timeout when a busy device finishes the probe just after the deadline.

### Changed
- Translated the connection history and profile QR texts, which were still in English in most languages, and removed stray line breaks from many existing translations.

## [0.7.8] - 2026-12-27

### Added
- Added a "Connect" launcher shortcut: long-press the app icon to start the tunnel directly.
- Added connection history in Settings: the last 30 sessions with their time and traffic, stored only on the device, with a clear action.
- Added profile sharing by QR code: show a saved profile as a QR code and import it on another device. Imported settings are validated, and a name collision gets a numeric suffix instead of overwriting the existing profile.
- The app now declares the `CAMERA` permission. It is used only to scan profile QR codes, and a camera is not required to install the app.

### Documentation
- Added a "Buy Me a Coffee" badge to the README.

## [0.7.7] - 2026-12-24

### Fixed
- Fixed backdrop (liquid glass) layer offset: the offset is now resolved only from valid, attached layer-local coordinates. The old window-space fallback was wrong under ancestor transforms, so the frame is skipped instead of drawn misaligned.

### Changed
- Release pipeline is faster: the three native ABIs build in parallel, Gradle build cache and parallel execution are enabled, and the preinstalled Android NDK is reused. `cargo-ndk` is fetched as a prebuilt binary with a `cargo install` fallback.

### Documentation
- Refreshed the Play / F-Droid store screenshots (tunnel while connected, settings, apps, log, diagnostics, profiles) and added the `docs/screenshots/android-showcase.png` overview image.

## [0.7.6] - 2026-12-19

### Added
- Added `github` and `fdroid` product flavors for F-Droid / IzzyOnDroid readiness: `REQUEST_INSTALL_PACKAGES` is now declared only in the `github` flavor manifest, and the in-app updater is gated behind `BuildConfig.ENABLE_SELF_UPDATE`.
- Added Fastlane store assets under `fastlane/metadata/android/en-US/images/` (`icon.png` 512×512 and phone screenshots).
- Added a "Update with current" action to saved connection profiles in Settings so existing profiles can be overwritten in place.
- Completed translations for all 5 new profile/auto-switch string keys across all 107 locales (383 keys per locale, 100% parity).

### Changed
- Redesigned profile rows in Settings to use a primary `Apply` button and a compact `⋯` overflow menu (`Update with current`, `Rename`, `Duplicate`, `Delete`) to prevent crowding on narrow screens.
- Upgraded the Android build toolchain to Gradle `9.9.4`, AGP `9.5.3` (built-in Kotlin `2.2.10`), Compose BOM `2025.12.00`, `core-ktx` `1.18.0`, `activity-compose` `1.12.4`, `lifecycle` `2.10.0`, `datastore-preferences` `1.2.1`, `fragment-ktx` `1.8.9`, `kotlinx-coroutines-android` `1.10.2`, and `kotlinx-serialization-json` `1.9.0`.
- Updated GitHub Actions CI, Debug, and Release workflows for the new `github` / `fdroid` flavor tasks (`lintGithubDebug`, `lintFdroidDebug`, `testGithubDebugUnitTest`, `assembleGithubDebug`, `assembleGithubRelease`).

### Removed
- Removed the unused `splitDomains` dead field from `SettingsRepository` and settings backups (legacy backups containing `split_domains` continue to import cleanly via `ignoreUnknownKeys = true`).
- Removed unused desktop CLI/TUI code under `core/src`, `core/tests`, `core/build.rs`, and `core/Cargo.toml`, pruned `Cargo.lock` accordingly (with strict `--locked` restored), and cleared remaining Gradle/Cargo/Kotlin warnings.

## [0.7.5] - 2026-12-18

### Fixed
- Fixed automatic update checks: added a rate-limit-free `releases/latest` web redirect fallback when `api.github.com` returns 403/429 (common on carrier CGNAT IPs), re-checked on `onResume()` and tunnel `CONNECTED`, reduced cooldown from 6 hours to 1 hour, and updated Settings status immediately when an update is found.

### Added
- Added Wi-Fi and cellular auto-profile switching: assign saved profiles for Wi-Fi and mobile data in Settings → Profiles so the tunnel switches and reconnects automatically when the transport changes (localized across all 107 locales).
- Completed per-profile split tunnel and domain persistence: `split_domains` is now persisted in DataStore, included in backup/restore (`KNOWN_BACKUP_KEYS`), and compared in `tunnelMatches()`; profile rows now show a compact summary of mode, DNS, app/domain counts, and auto-switch assignment.
- Added TalkBack `heading()` semantics on `SectionOverline` section headers.

## [0.7.4] - 2026-12-17

### Fixed
- Fixed Quick Settings profile tile manifest label (`@string/tile_profile_label`) so both QS tiles are clearly distinguishable in the Android tile editor.
- Populated the last-updated timestamp (`HH:mm`) in the 2×2 detail home screen widget, switched widget status dot tinting to `android:tint` for `RemoteViews`, and added `android:importantForAccessibility="no"` on the detail widget status dot.
- Fixed Fastlane / F-Droid metadata (`title.txt`, 80-character `short_description.txt` limit, and versioned changelogs).
- Resolved remaining Kotlin compiler warnings (`LiquidGlass.kt` smart-cast check, deprecated `Locale` constructors in `I18nTest.kt`) and cleaned up unused imports.

### Changed
- Upgraded Gradle wrapper from `8.12.1` to `8.14.9`.
- Hardened GitHub Actions CI and Release workflows: added Gradle caching (`setup-gradle@v6`), upgraded actions to Node 24 (`checkout@v7`, `upload-artifact@v7`), aligned `ANDROID_NDK_HOME`/`ANDROID_NDK_ROOT`, added `dpi-mobile-android` to Rust CI tests, verified `x86_64` in debug APKs, and added `apksigner verify` release signature verification.

## [0.7.3] - 2026-12-15

### Security
- Hardened biometric app lock: switching connection profiles now merges only
  tunnel/network fields (preserving biometric lock and UI preferences), Quick
  Settings tiles and home widgets no longer bypass the lock, `FLAG_SECURE`
  hides app content in Recents, backgrounding re-locks automatically,
  disabling the lock requires biometric authentication, and `EXTRA_AUTO_CONNECT`
  is deferred until unlocked.
- Added APK package-name, signing-certificate digest, and version-code upgrade
  verification in the in-app updater before launching installation, and pinned
  initial GitHub Release asset and release-page URLs to this repository.
- Hardened encrypted backups (format v2): PBKDF2-HMAC-SHA256 upgraded to
  600,000 iterations with AES-GCM AAD header binding (fully backward-compatible
  with v1 backups), strict envelope size/nonce validation, key/password memory
  zeroization, and masked password inputs.
- Redacted private DNS/DoH URLs and tokens in Settings "Export Diagnostics".
- Hardened the Rust TUN netstack against fragmented IPv4 TCP header spoofing,
  multicast/broadcast TCP destinations, and unroutable/port-0 inbound Full-Cone
  UDP NAT replies.

### Fixed
- Fixed "Test DNS latency" in Settings: wired the callback and results into
  `DnsSettingsSection`, added an inline loading spinner and per-resolver RTT
  summary, added TCP/443 fallback when TCP/53 is blocked, and allowed
  re-running tests cleanly.
- Fixed the Quick Settings Profile tile getting stuck on the last profile
  instead of wrapping around.
- Wired Android's `udp_desync_preburst` configuration through `TunnelConfig`
  into the Rust engine.
- Fixed Android Foreground Service contract edge cases (`ACTION_PAUSE_5M`,
  `ACTION_RESUME`, and `ACTION_RECONNECT` backoff cancellation), moved
  `BootReceiver` off the main thread, eliminated a `MainActivity` leak in the
  crash logger, and added error handling around encrypted backup export.
- Cancelled detached adaptive-cache persist tasks on tunnel shutdown, fixed
  auto-probe `preferred_isp_stage` 24-hour TTL tracking and drain/flush
  timeouts, and guarded nullable JNI strings in `NativeEngine`.
- Added AGSL shader `NaN`, `Size.Zero`, and `RuntimeShader` compile guards in
  Liquid Glass, and fixed API 31–32 tab-bar droplet gating.

### Changed
- Enforced 16 KB ELF LOAD segment alignment on 64-bit Android native libraries
  (`arm64-v8a` and `x86_64`) for Android 15+ devices and verified alignment in
  release CI.
- Eliminated full-screen double-drawing in `LayerBackdropNode`, added
  `ShapeProvider` equality, cached ambient canvas gradient brushes, and avoided
  allocating unused offscreen backdrop layers when Liquid Droplet is inactive.
- Added RFC 6052 NAT64 (`64:ff9b::/96`) IPv6 routing and improved physical
  network detection during VPN reconnects.

## [0.7.2] - 2026-12-15

### Added
- iOS 26-style Liquid Glass rendering powered by the vendored Kyant Backdrop
  pipeline (Apache-2.0, see `com/kyant/backdrop/NOTICE.md`) with real SDF lens
  refraction, chromatic dispersion, 3D curved bevel Fresnel reflections, and
  tilt-reactive two-lobe specular rim lighting.
- Interactive Liquid Glass droplet lens in the floating bottom tab bar: frames
  the active tab in crisp curved crystal optics at rest and lifts into a
  magnifying, spring-animated droplet with chromatic aberration when pressing,
  dragging, or switching tabs.
- Dedicated sibling canvas backdrop layer so top circular glass toolbar buttons
  (`Diagnostics`, `Logs`, and `Reset`) render real backdrop refraction and
  specular highlights without nested layer recording.

### Changed
- Differentiated all Glass UI modes cleanly: **Liquid** (ultra-clear `2dp` blur
  with strong curved refraction and prism dispersion), **Soft** (balanced
  `3.5dp` blur with regular iOS 26 crystal optics), and **Frosted** (classic
  `16dp` frosted acrylic).
- Removed outer `.clip()` around `drawBackdrop` so floating glass shadows
  render unclipped, and replaced blurry inner top-edge fog with a razor-thin
  directional specular bevel for both dark and light themes.
- Fixed nested `LayerBackdrop` / `exportedBackdrop` recording for consistent
  backdrop capture across OEM RenderNode implementations (including HyperOS).
- Added Google Maven Central mirror ahead of Maven Central in Gradle settings
  for more reliable CI builds.

## [0.7.1] - 2026-12-13

### Added
- Low-end devices now start with glass OFF on first run (device-capability
  heuristic: low-RAM flag, ≤3 GiB RAM, weak CPU+RAM combo, pre-GLES3 GPU).
  Saved user preference always wins.
- Adaptive glass rendering cost by device tier: LOW tier skips backdrop
  capture/blur (cheap translucent fill), MID tier shrinks the blur radius
  and skips the lens shader pass, HIGH tier keeps the full material stack.
- ISP auto-probe now persists the winning stage even when the tunnel is
  disconnected (previously the result was only applied to a live session);
  it is restored from the adaptive cache on the next connection.
- DNS latency test probes all resolvers concurrently and automatically
  applies the fastest reachable one.
- Live throughput sparkline shows separate download (↓) and upload (↑)
  series with per-direction rates.
- Performance: 1 Hz telemetry now recomposes only the telemetry card
  (flows collected at the card boundary) instead of the whole dashboard.
- Haptic feedback added to the Diagnostics/Logs header actions and the
  DNS latency test row.
- Fixed biometric app lock not engaging on cold start: the persisted
  setting is now read from storage instead of the not-yet-loaded
  StateFlow seed value, and a synchronous mirror pre-locks the UI from
  the first frame. Cancelling the prompt no longer unlocks the app, and
  the lock screen gained a Retry action (previously a dismissed prompt
  left a dead-end lock screen). Authenticator selection now uses a valid
  combination (STRONG, else WEAK for class-2 face unlock) — combining
  STRONG|WEAK made the framework reject the prompt and skip the lock.
  While locked, the app content is no longer composed at all (previously
  it sat under a translucent overlay whose disabled clickable let touches
  fall through to the UI beneath). Biometric diagnostic codes are now
  recorded in the diagnostics report.
- GitHub Release notes are generated from this changelog; commit lists are
  no longer published.

## [0.7.0] - 2026-12-13

### Added
- Upstream v0.7.3 sync without design changes: desync stages 8-11
  (Micro-Paced SNI, Record Flood + OOB, TLS Header Split, Hybrid Max),
  UDP low-TTL decoy pre-burst, ISP auto-probe in Diagnostics.
- In-app update download with SHA-256 verification (`SHA256SUMS.txt`),
  URL allowlist, cancel/retry/install states; GitHub Release assets on tags.
- Full engine console log copy (sensitive-clip marked) from the log sheet.
- 378 localization keys fully translated in all 107 locales.

### Changed
- Segmented control: full-contrast labels and white track in light theme.
- Diagnostics report now includes the auto-probe section when available.

## [0.6.5] - 2026-12-09

### Added
- Glass UI modes (Off / Frosted / Soft / Liquid) with iOS-style tab bar and lens drag.
- In-app update download/install with permission flow.
- Diagnostics export (logs, config, device, version, telemetry, crash log).
- Connection profiles: save, apply, rename, duplicate, delete, active badge.
- Encrypted backup export/import (AES-GCM / PBKDF2) with password prompt.
- Boot auto-connect (opt-in), notification reconnect/pause 5m, QS tile deep-link.
- Widgets (small + 2x2 detail) with connect/pause actions and last update time.
- Log sheet level filter, text search, filtered copy/share.
- 106+ locale translations with system-language detection.
- Connectivity test section, friendly connection error messages, diagnosis card.

### Changed
- Android-only repository: desktop/iOS sources removed.
- README rewritten for DPI Mobile.
- Upstream v0.6.5 core sync (`--stop-file` / `--parent-pid`).

## [0.6.4]
- Initial fork of vdpi as DPI Mobile.
