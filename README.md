# Scriptable for Android
![Material 3](https://img.shields.io/badge/Material_3-Expressive-D0BCFF?style=flat-square&logo=materialdesign&logoColor=black)
![Compose](https://img.shields.io/badge/Jetpack-Compose-A8C7FA?style=flat-square&logo=jetpackcompose)
![Kotlin](https://img.shields.io/badge/Kotlin-BCB0FF?style=flat-square&logo=kotlin)
![Monet](https://img.shields.io/badge/Monet-Dynamic_Color-B7E4C7?style=flat-square)
![Android](https://img.shields.io/badge/Android-8.0%2B-C4E7BA?style=flat-square&logo=android)

## English

Scriptable is an open-source JavaScript automation
application for Android, inspired by Scriptable for iOS.

Create scripts, interactive HTML applications,
custom home-screen widgets and automation tools.

### Features

- Native Kotlin and Jetpack Compose interface.
- Material 3 Expressive components, motion and shapes.
- System Monet colors and custom color palettes.
- Light, dark, system and AMOLED themes.
- JavaScript runtime with Scriptable-compatible APIs.
- Script editor, execution console and offline API reference.
- HTML, CSS, Canvas, SVG and WebView.
- GIF, video and audio playback.
- Custom home-screen widgets with frame-based animations.
- Adjustable animation quality and requested frame rate.
- Live wallpapers and floating widgets.
- HTTP requests, Keychain and device integrations.
- Internal file manager, import and export.
- External and cloud folders through Android SAF.
- English and Russian localization.

> [!NOTE]
> This is an independent Android implementation,
> not the official Scriptable application.

## Русский

Scriptable — приложение с открытым исходным кодом
для автоматизации Android на JavaScript,
создания виджетов и интерактивных HTML-приложений.

### Возможности

- Нативный интерфейс Kotlin и Jetpack Compose.
- Компоненты и анимации Material 3 Expressive.
- Системный Monet и пользовательские цветовые палитры.
- Светлая, тёмная, системная и AMOLED-темы.
- JavaScript-движок с поддержкой API Scriptable.
- Редактор скриптов, консоль и документация API.
- HTML, CSS, Canvas, SVG и WebView.
- Воспроизведение GIF, видео и аудио.
- Пользовательские анимированные виджеты.
- Настройка качества и частоты кадров.
- Живые обои и плавающие виджеты.
- HTTP-запросы, Keychain и системные API.
- Встроенный файловый менеджер.
- Импорт, экспорт и облачные папки.
- Русский и английский языки.

## Compatibility / Совместимость

| Component | Requirement |
| --- | --- |
| Android | 8.0+ |
| System Monet | Android 12+ |
| Themed icons | Android 13+ |
| Root | Not required |
| License | MIT |

> [!IMPORTANT]
> iOS API compatibility is partial. Home-screen widget
> animation quality and FPS depend on Android memory
> limits and launcher capabilities.
>
> Совместимость с API iOS частичная. Качество
> и FPS виджетов зависят от Android и лаунчера.

> [!NOTE]
> FileManager.iCloud() uses Android Storage Access
> Framework, not Apple's iCloud service.

## Documentation / Документация

<details>
<summary><b>Scriptable APIs</b></summary>

The runtime supports JavaScript execution, HTTP requests,
file operations, secure storage, device information,
notifications, contacts, calendar and widget generation.

Android-specific extensions:

### WebView

- `loadPage()`
- `loadMedia()`
- `setCSS()`
- `removeCSS()`
- `setText()`
- `setHTML()`
- `setAttribute()`
- `querySelector()`
- `animate()`
- `mediaControl()`
- `evaluateAsyncJavaScript()`
- `presentFullScreen()`

### HomeWidget

- `HomeWidget.presets()`
- `HomeWidget.capabilities()`
- `HomeWidget.qualityProfiles()`
- `HomeWidget.plan()`
- `ListWidget.setAnimation()`
- `ListWidget.setAnimationFrames()`
- `ListWidget.clearAnimation()`
- `ListWidget.animationInfo()`
- `ListWidget.setAnimationQuality()`
- `ListWidget.setAnimationFPS()`

### Live Wallpaper and Live Widget

Separate Android engines for native animated wallpapers
and floating HTML, Canvas and media content.

Floating widgets require overlay permission.

### Animation quality

SD, HD, Full HD, QHD, 2K, 4K, 8K and adaptive profiles.

Requested resolution is adjusted to available
widget bitmap memory.

</details>

<details>
<summary><b>Build from source / Сборка</b></summary>

Requirements:

- JDK 17 or 21
- Android SDK Platform 36
- Compatible Android Build Tools
- Gradle 8.11.1

Android Studio / Gradle:

```bash
./gradlew assembleDebug
```

Termux:

```bash
bash build-compose.sh --debug
```

Release:

```bash
bash build-compose.sh --release
```

Release builds require private signing properties
provided through `SCRIPTABLE_SIGNING_PROPERTIES`.

Required properties:

- storeFile
- storePassword
- keyAlias
- keyPassword

Never publish private signing keys.

</details>

<details>
<summary><b>Development and testing / Разработка</b></summary>

```bash
npm ci
npm run test:focused
npm run test:api
npm test
./gradlew testDebugUnitTest lintDebug
```

API inventory tests verify member presence,
not complete behavioral compatibility.

The full test suite contains known graphics
and legacy example regressions.

### Project structure

| Directory | Contents |
| --- | --- |
| app/src/main/java | Kotlin and Java |
| app/src/main/assets | JavaScript runtime and examples |
| app/src/main/res | Android resources |
| app/src/test | Android unit tests |
| docs | Documentation |
| ports | Imported scripts |
| tests | Runtime tests |
| tools | Development utilities |

</details>

## Credits

Maintained by [uuoxz](https://github.com/uuoxz).

Based on:
- [EdenleeGitHub/scriptable-android](https://github.com/EdenleeGitHub/scriptable-android)
- [PascalBru/ios-scriptable](https://github.com/PascalBru/ios-scriptable)

## License

[MIT License](LICENSE) · [Changelog](CHANGELOG.md) · [Contributing](CONTRIBUTING.md)


## Website

[Scriptable for Android](https://uuoxz.github.io/Scriptable/)
