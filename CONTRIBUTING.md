# Contributing to OpenFrame

Thanks for helping make OpenFrame better. This guide gets you from clone to pull request quickly.

By participating, you agree to follow our [Code of Conduct](CODE_OF_CONDUCT.md).

## Quick start

**Requirements:** JDK 17, Android SDK 35 (Android Studio or command-line tools). The Gradle wrapper handles the rest.

```bash
git clone https://github.com/<your-username>/OpenFrame.git
cd OpenFrame
./gradlew assembleDebug          # build
./gradlew testDebugUnitTest      # unit tests
./gradlew lintDebug              # Android Lint
```

On Windows PowerShell, use `.\gradlew.bat` instead of `./gradlew`.

The debug APK lands in `app/build/outputs/apk/debug/`.

## Project layout

```
app/                  Application shell: navigation, scaffold, top and bottom bars
core/
  model/              Pure Kotlin data models (no Android dependencies)
  data/               Repositories: MediaStore, playback progress, playlists, settings
  playback/           Media3 ExoPlayer wrapper behind OpenFramePlayer
  designsystem/       Theme, tokens, Frame Glass, and reusable components
  ui/                 Shared composables and helpers (panes, thumbnails, formatting)
feature/
  home/ folders/ playlists/ settings/ player/
build-logic/          Convention plugins: openframe.library, openframe.feature
```

## Architecture rules

These keep the modules clean and are checked in review.

- **Feature modules never import `androidx.media3`.** Use `OpenFramePlayer` and `PlayerSurface` from `core:playback`
- **Hex colors live only in** `core/designsystem/.../theme/Color.kt`. Everywhere else, use `OpenFrameTheme.colors`
- **`core:model` is pure Kotlin.** No Android imports
- **`core:designsystem` knows nothing about videos or playback**
- **Features depend on `core`, never on each other.** Cross-feature navigation is wired in `app`
- **ViewModels expose a single `StateFlow<UiState>`** and take dependencies through Hilt constructor injection
- **User-facing text goes in `strings.xml`** of the owning module

## Code style

- Kotlin official style (`kotlin.code.style=official`), 4-space indent, trailing commas, lines up to 120 characters
- Prefer small, stateless composables. Hoist state to the screen or ViewModel
- Every interactive element needs a content description or semantic role, and a 48 dp touch target
- Respect `OpenFrameTheme.reduceEffects` for any animation or glass effect
- Add a header comment with the file path, matching existing files

## Testing

- ViewModels and pure logic need unit tests (JUnit 4, [Turbine](https://github.com/cashapp/turbine), `kotlinx-coroutines-test`)
- Use fakes over mocks. See `HomeViewModelTest` and `PlayerViewModelTest` for the pattern
- Run `./gradlew testDebugUnitTest` before pushing

## Commits and branches

Use [Conventional Commits](https://www.conventionalcommits.org/):

```
feat(player): add playback speed control
fix(home): hide recent row when nothing is new
docs: update README screenshots
```

Types: `feat`, `fix`, `refactor`, `perf`, `test`, `docs`, `build`, `ci`, `chore`.

Branch from `develop` for features and fixes, and keep each PR focused on one change.

## Pull request process

1. Open an issue first for anything larger than a small fix
2. Make your change, with tests where it makes sense
3. Update `CHANGELOG.md` under **Unreleased**
4. Fill in the pull request template, with screenshots or a recording for UI changes
5. Make sure CI is green, then request a review

## Reporting issues

- 🐞 [Bug report](https://github.com/srinathnulidonda/OpenFrame/issues/new?template=bug_report.md): crashes and wrong behavior
- ✨ [Feature request](https://github.com/srinathnulidonda/OpenFrame/issues/new?template=feature_request.md): ideas and improvements
- 📱 [Device report](https://github.com/srinathnulidonda/OpenFrame/issues/new?template=device_report.md): codec, display, or permission behavior on specific devices
- 🔒 Security issues: follow the [Security Policy](SECURITY.md). Do not file a public issue

## Release signing (maintainers)

Release builds read signing details from `keystore.properties` (git-ignored) or environment variables:

`OPENFRAME_KEYSTORE_FILE`, `OPENFRAME_KEYSTORE_PASSWORD`, `OPENFRAME_KEY_ALIAS`, `OPENFRAME_KEY_PASSWORD`

Pushing a tag like `v0.2.0` sets `versionName` to `0.2.0` and `versionCode` to `major × 10000 + minor × 100 + patch`.

## License

By contributing, you agree that your contributions are licensed under the [Apache License 2.0](LICENSE).
