# Changelog

All notable changes to **DPI Mobile** (Android) are documented here.

## [Unreleased]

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
