# Security Policy

## Supported Versions

Only the latest release line receives security fixes.

| Version | Supported |
| :--- | :--- |
| `0.6.x` | Yes |
| `< 0.6.0` | No |

## Reporting a Vulnerability

Do not open public GitHub issues for security vulnerabilities.

Report privately via GitHub Security Advisories:
https://github.com/K1at3s/dpi-mobile/security/advisories/new

Include:
- Affected DPI Mobile version and Android version
- Reproduction steps
- Impact and relevant logs (redact sensitive data)

## Notes

- DPI Mobile uses Android's `VpnService`; it never routes traffic through a remote server.
- Encrypted backups use AES-GCM with PBKDF2-derived keys. Keep your backup password safe; it is not recoverable.
