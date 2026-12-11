<div align="center">

# Scriptable

![Material 3](https://img.shields.io/badge/Material_3-Expressive-D0BCFF?style=for-the-badge&logo=materialdesign&logoColor=black)
![Compose](https://img.shields.io/badge/Jetpack-Compose-A8C7FA?style=for-the-badge&logo=jetpackcompose&logoColor=black)
![Monet](https://img.shields.io/badge/Monet-Dynamic_Color-B7E4C7?style=for-the-badge)
![Kotlin](https://img.shields.io/badge/Kotlin-BCB0FF?style=for-the-badge&logo=kotlin&logoColor=black)

![Release](https://img.shields.io/github/v/release/uuoxz/Scriptable?style=flat-square&color=D0BCFF)
![Downloads](https://img.shields.io/github/downloads/uuoxz/Scriptable/total?style=flat-square&color=A8C7FA)
![License](https://img.shields.io/github/license/uuoxz/Scriptable?style=flat-square&color=B7E4C7)
![Stars](https://img.shields.io/github/stars/uuoxz/Scriptable?style=flat-square&color=D0BCFF)

[![Download](https://img.shields.io/badge/Download-APK-D0BCFF?style=for-the-badge&logo=android&logoColor=black)](https://github.com/uuoxz/Scriptable/releases/latest)
[![Source](https://img.shields.io/badge/Source-Code-A8C7FA?style=for-the-badge&logo=github&logoColor=black)](https://github.com/uuoxz/Scriptable/releases/latest)

Android 8.0+ · Monet 12+ · MIT

</div>

## English

Unofficial open-source Scriptable for Android.
JavaScript automation, custom widgets and HTML apps.

- Native Jetpack Compose
- Material 3 Expressive motion, shapes and icons
- System Monet and AMOLED themes
- JavaScript, HTML, CSS and WebView
- Frame-based animated widgets
- SVG, GIF and video
- File manager and cloud folders

## Русский

Неофициальный Scriptable для Android.
Автоматизация, пользовательские виджеты и HTML-приложения.

- Нативный Jetpack Compose
- Анимации, формы и иконки Material 3 Expressive
- Системный Monet и AMOLED
- JavaScript, HTML, CSS и WebView
- Покадровые анимации виджетов
- SVG, GIF и видео
- Файловый менеджер и облачные папки

> [!NOTE]
> Partial iOS API compatibility. Widget animations depend on Android and launcher limits.
>
> Частичная совместимость с API iOS. Анимации виджетов ограничены возможностями Android. Облачные папки используют Android SAF, а не Apple iCloud.

## Links

[Releases](https://github.com/uuoxz/Scriptable/releases)
· [Issues](https://github.com/uuoxz/Scriptable/issues)
· [Changelog](CHANGELOG.md)
· [License](LICENSE)

<details>
<summary>Build & Development</summary>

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

</details>
