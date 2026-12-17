<div align="center">

<h1>OpenFrame</h1>

<p><strong>A fast, private, beautifully minimal video player for Android.</strong><br/>
Your videos stay on your device. No ads, no accounts, no network.</p>

<p>
  <a href="https://github.com/srinathnulidonda/OpenFrame/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/srinathnulidonda/OpenFrame/actions/workflows/ci.yml/badge.svg"></a>
  <img alt="Version" src="https://img.shields.io/badge/version-0.1.0-2C67C5">
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white">
  <a href="LICENSE"><img alt="License" src="https://img.shields.io/badge/license-Apache%202.0-blue"></a>
</p>

<p>
  <a href="#-features">Features</a> ·
  <a href="#-getting-started">Getting started</a> ·
  <a href="#-architecture">Architecture</a> ·
  <a href="#-roadmap">Roadmap</a> ·
  <a href="CONTRIBUTING.md">Contributing</a>
</p>

</div>

<!-- Add screenshots here once captured, for example:
<p align="center">
  <img src="docs/screenshots/home.png" width="24%"/>
  <img src="docs/screenshots/player.png" width="24%"/>
</p>
-->

---

## ✨ Features

| | |
|---|---|
| 🏠 **Home** | Pick up where you left off with a Continue Watching hero, a Recently Added row, and your full library |
| 📁 **Folders** | Browse by device folder with video counts and sizes |
| 🎶 **Playlists** | Create playlists and add or remove videos with a multi-select picker |
| ▶️ **Player** | Media3 ExoPlayer with ±10 s seek, double-tap to skip, a scrub bar, auto-hiding controls, and an orientation toggle |
| ⏱️ **Resume playback** | Remembers your position in every video |
| 🪟 **Frame Glass design** | A dark, glass-style interface with a fluid animated navigation bar |
| ♿ **Accessible** | Semantic labels, large touch targets, font-scale-aware layout, and reduced-effects mode |
| 🔒 **Private by design** | No internet permission, no analytics, no tracking |

## 🔐 Privacy

OpenFrame never connects to the internet. It has no `INTERNET` permission, and your library, playlists, and watch progress live only in the app's private storage. Read the full [security design](SECURITY.md#security-design).

## 🚀 Getting started

### Requirements
- JDK 17
- Android SDK 35
- A device or emulator running Android 8.0 (API 26) or newer

### Build and run

```bash
git clone https://github.com/srinathnulidonda/OpenFrame.git
cd OpenFrame

./gradlew assembleDebug         # build the debug APK
./gradlew installDebug          # install on a connected device
```

On Windows PowerShell, use `.\gradlew.bat`.

<details>
<summary><strong>More commands</strong></summary>

```bash
./gradlew testDebugUnitTest     # unit tests
./gradlew lintDebug             # Android Lint
./gradlew bundleRelease         # release app bundle (needs signing config)
```

**Release signing.** Provide either a git-ignored `keystore.properties` file with `storeFile`, `storePassword`, `keyAlias`, and `keyPassword`, or the environment variables `OPENFRAME_KEYSTORE_FILE`, `OPENFRAME_KEYSTORE_PASSWORD`, `OPENFRAME_KEY_ALIAS`, and `OPENFRAME_KEY_PASSWORD`. Tagged builds (`vX.Y.Z`) set the app version automatically.
</details>

## 🧱 Architecture

OpenFrame is a multi-module Gradle project with strict, one-directional dependencies.

```mermaid
flowchart TD
  app["app<br/>navigation and scaffold"]

  subgraph features["feature modules"]
    home["home"]
    folders["folders"]
    playlists["playlists"]
    settings["settings"]
    player["player"]
  end

  subgraph core["core modules"]
    ui["ui"]
    designsystem["designsystem"]
    data["data"]
    playback["playback"]
    model["model"]
  end

  app --> features
  features --> ui
  features --> data
  player --> playback
  ui --> designsystem
  ui --> model
  data --> model
```

| Layer | Stack |
|---|---|
| UI | Jetpack Compose, Material 3, custom Frame Glass design system |
| State | ViewModel, `StateFlow`, lifecycle-aware collection |
| DI | Hilt |
| Playback | Media3 ExoPlayer behind a small `OpenFramePlayer` interface |
| Data | MediaStore, `SharedPreferences` |
| Images | Coil with a custom video-thumbnail fetcher |
| Navigation | Navigation Compose with type-safe routes |
| Build | Gradle Kotlin DSL, version catalog, convention plugins |
| CI | GitHub Actions |

Rules and conventions are in [CONTRIBUTING.md](CONTRIBUTING.md#architecture-rules).

## 🗺️ Roadmap

**Shipped in 0.1.0**
- [x] Home, Folders, Playlists, Settings
- [x] Player with resume and gestures
- [x] Frame Glass design system

**Planned**
- [ ] Search
- [ ] Picture-in-picture
- [ ] Subtitle and audio track selection
- [ ] Playback speed
- [ ] Background audio

Ideas welcome. Open a [feature request](https://github.com/srinathnulidonda/OpenFrame/issues/new?template=feature_request.md).

## 🤝 Contributing

Contributions are welcome. Start with the [contributing guide](CONTRIBUTING.md), and please follow the [Code of Conduct](CODE_OF_CONDUCT.md). Found a device-specific problem? File a [device report](https://github.com/srinathnulidonda/OpenFrame/issues/new?template=device_report.md).

## 🛡️ Security

Please report vulnerabilities privately. See the [security policy](SECURITY.md).

## 📄 License

Released under the [Apache License 2.0](LICENSE). Third-party notices are in [NOTICE](NOTICE).

<div align="center">
<sub>Built with ❤️ by <a href="https://github.com/srinathnulidonda">@srinathnulidonda</a></sub>
</div>
