# Scriptable

<img src="app/src/main/assets/brand/app-icon-v3.png" width="96" alt="Scriptable icon">

An independent JavaScript automation app for Android. This fork of [EdenleeGitHub/scriptable-android](https://github.com/EdenleeGitHub/scriptable-android) uses a native Kotlin/Jetpack Compose interface with Material 3 Expressive. It is not the official iOS Scriptable app.

**Version:** 0.2.25 · **Android:** 8.0+ · **License:** MIT

## Features

- JavaScript scripts, HTML pages, script editor and offline API reference.
- HTTP requests, local files, Keychain and Android system integrations.
- Home-screen widgets, including short frame-based animations.
- WebView media, separate live wallpaper and overlay tools.
- Material 3 Expressive, system dynamic colors (Android 12+), dark and AMOLED themes.
- Internal file picker and user-authorized cloud folders through Android's Storage Access Framework.

Not every iOS API has an equivalent on Android. Home-screen widgets do not host arbitrary WebViews: animation quality and rate are limited by the launcher and Android bitmap memory budget. `FileManager.iCloud()` uses a selected Android folder, not Apple's iCloud service. See [compatibility](docs/compatibility.md) (upstream notes in Chinese).

## Build

Requirements: JDK 17 or 21, Android SDK Platform 36, compatible Build Tools, and network access to Gradle/Maven repositories. The wrapper uses Gradle 8.11.1.

Open the project in Android Studio or run:

```sh
./gradlew assembleDebug
```

The debug APK is at `app/build/outputs/apk/debug/app-debug.apk`. On Termux (with a working ARM64 Android build environment and native `aapt2`):

```sh
bash build-compose.sh --debug
```

To build a signed release, provide your own private `signing.properties` outside the repository via `SCRIPTABLE_SIGNING_PROPERTIES`. Its fields are `storeFile`, `storePassword`, `keyAlias` and `keyPassword`.

```sh
bash build-compose.sh --release
```

An existing private fork signing archive is also supported using `--key-archive /private/path/signing.zip`. Never publish that archive. Installing an update requires the same package name and signing certificate as the installed APK.

## Development

```sh
npm ci
npm run test:focused
npm run test:api
npm test
./gradlew testDebugUnitTest lintDebug
```

The focused suite covers the Compose runtime bridge, widget animation configuration, localization and imported scripts. The API inventory checks member presence, not behavioral equivalence. The full suite includes older demo/graphics regressions; see [test status](docs/test-status.md) for known failures. The browser preview (`npm run preview`) is a legacy development tool, not a preview of the native Compose UI.

## Project layout

- `app/src/main/java/` — Kotlin Compose UI and Android integration.
- `app/src/main/assets/` — JS runtime, offline docs and examples, legacy browser preview.
- `app/src/main/res/` — Android resources, layouts and icons.
- `tests/`, `app/src/test/` — runtime and Android regression tests.
- `ports/` — imported examples and their licenses.

## Credits

Based on EdenleeGitHub's MIT-licensed project, with examples from PascalBru/ios-scriptable. See [LICENSE](LICENSE), [third-party notices](THIRD_PARTY_NOTICES.md) and [contributing](CONTRIBUTING.md). Scriptable and Apple are not affiliated with this fork.
