# Security Policy

OpenFrame is a local-first player. It has no accounts, no servers, and no network access, which keeps the attack surface small. We still take reports seriously.

## Supported versions

| Version | Supported |
| ------- | :-------: |
| 0.1.x   | ✅ |

## Reporting a vulnerability

**Please do not open a public issue.** Report privately through GitHub:

👉 [**Report a vulnerability**](https://github.com/srinathnulidonda/OpenFrame/security/advisories/new)

Include what you found, steps to reproduce, the affected version, and the impact as you see it. A proof of concept helps.

**What to expect**
1. Acknowledgement within **72 hours**
2. Assessment and severity triage
3. A fix in the next patch release, or sooner for critical issues
4. Public disclosure after a fix is available, with credit if you want it

## Security design

### Network
- No `INTERNET` permission. OpenFrame cannot send or receive network traffic
- `usesCleartextTraffic` is `false`
- No analytics, crash reporting, ads, or tracking SDKs

### Permissions
| Permission | Purpose |
|---|---|
| `READ_MEDIA_VIDEO` | Read videos on Android 13+ |
| `READ_MEDIA_VISUAL_USER_SELECTED` | Support "Selected photos and videos" access on Android 14+ |
| `READ_EXTERNAL_STORAGE` (max SDK 32) | Read videos on Android 12 and below |

No `MANAGE_EXTERNAL_STORAGE`, and no background services.

### Media access
- Videos are read through `MediaStore` content URIs, never raw file paths
- Sharing uses a one-time read grant (`FLAG_GRANT_READ_URI_PERMISSION`) for the selected video only
- Playback is handled by Media3 ExoPlayer

### Data storage
- Playback positions, playlists, and settings are stored in the app's private `SharedPreferences`
- Nothing is written to shared storage, and nothing leaves the device
- `allowBackup` is `false`, so app data is not copied to cloud backups

### Release builds
- R8 minification and resource shrinking are enabled
- Dependency metadata is excluded from the APK and bundle
- Signing keys and `keystore.properties` are git-ignored and never committed
- CI uses least-privilege permissions (`contents: read`)

## Out of scope
- Issues that require a rooted device or physical access to an unlocked device
- Vulnerabilities in upstream libraries with no OpenFrame-specific impact (please report those upstream)
- Malformed media crashing the player with no security impact. File a [bug report](https://github.com/srinathnulidonda/OpenFrame/issues/new?template=bug_report.md) instead
