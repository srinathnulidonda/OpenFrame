# Changelog

All notable changes to OpenFrame are documented here.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.0.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.1.0] - 2026-12-17

First public release. A local-first video player for Android, built with Jetpack Compose and Media3.

### Added
- **Home**: Continue Watching hero card with progress, Recently Added row (last 7 days, up to 10), and an All Videos list with resume progress strips
- **Folders**: browse videos grouped by device folder, with video counts and total size
- **Playlists**: create, delete, and manage playlists; add and remove videos with a multi-select picker
- **Player**: Media3 ExoPlayer playback with play/pause, ±10 s seek buttons, double-tap seek, scrub bar, auto-hiding controls, and error states with retry
- **Resume playback**: remembers position per video (last 50 entries)
- **Player controls**: immersive mode, orientation toggle, and optional keep-screen-on
- **Video actions**: play, share, and details (name, duration, resolution, date added)
- **Settings**: toggles for remembering playback position and keeping the screen on
- **Frame Glass design system**: dark theme, smoked-glass navigation bar with animated pill indicator, and a reduced-effects mode that follows the system animation scale
- **Library access**: MediaStore-backed library that updates live, with full support for Android 14 partial media access
- **Accessibility**: semantic headings, content descriptions, touch-exploration-aware controls, and font-scale-aware navigation
- **Release pipeline**: R8 minification and resource shrinking, signing from `keystore.properties` or environment variables, and version derived from `vX.Y.Z` tags
- **CI**: lint, unit tests, debug APK, and release bundle workflow on GitHub Actions
- **Project docs**: README, contributing guide, code of conduct, security policy, and issue and PR templates

### Notes
- Search is a placeholder and shows "coming soon"
- OpenFrame requests no internet permission and collects no data

[Unreleased]: https://github.com/srinathnulidonda/OpenFrame/compare/v0.1.0...HEAD
[0.1.0]: https://github.com/srinathnulidonda/OpenFrame/releases/tag/v0.1.0
