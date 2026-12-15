# Changelog

All notable changes to **DPI Mobile** (Android) are documented here.

## [Unreleased]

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
