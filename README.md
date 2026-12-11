# Scriptable

![Material 3](https://img.shields.io/badge/Material_3-Expressive-D0BCFF?style=flat-square&logo=materialdesign&logoColor=black)
![Compose](https://img.shields.io/badge/Jetpack-Compose-A8C7FA?style=flat-square&logo=jetpackcompose)
![Kotlin](https://img.shields.io/badge/Kotlin-BCB0FF?style=flat-square&logo=kotlin)
![Android](https://img.shields.io/badge/Android-8.0%2B-B7E4C7?style=flat-square&logo=android)
![License](https://img.shields.io/badge/License-MIT-E8DEF8?style=flat-square)

## English

Scriptable is an independent, open-source JavaScript
automation environment for Android, inspired by
Scriptable for iOS.

It provides a scripting runtime, code editor,
custom home-screen widgets, HTML applications,
file management and Android system integrations.

The application interface is built with Kotlin,
Jetpack Compose and Material 3 Expressive.

<details>
<summary><b>Interface and customization</b></summary>

- Native Jetpack Compose interface.
- Material 3 Expressive components.
- Expressive motion and spring animations.
- Animated navigation and screen transitions.
- Tonal surfaces and adaptive color schemes.
- System dynamic colors (Monet).
- Custom accent colors and HEX input.
- Light, dark, system and AMOLED themes.
- Material Rounded vector icons.
- Adaptive launcher icon.
- Themed launcher icon on supported devices.
- Russian and English localization.
- Initial configuration wizard.
- Native settings, dialogs and bottom sheets.

</details>

<details>
<summary><b>JavaScript runtime</b></summary>

Execute JavaScript scripts using a runtime designed
around the Scriptable API.

The runtime provides access to supported Android
system services through a native bridge.

Supported areas include:

- JavaScript execution and asynchronous operations.
- HTTP and HTTPS requests.
- Local file operations.
- JSON and binary data.
- Secure key-value storage.
- Device information.
- Notifications.
- Calendar and contacts.
- Date and time operations.
- Image processing.
- Widget generation.
- WebView presentation.
- Script arguments and URL schemes.

The application includes offline API documentation
and example scripts.

</details>

<details>
<summary><b>Script editor</b></summary>

- JavaScript and HTML script creation.
- Script import and export.
- Editing existing scripts.
- Custom script names, icons and colors.
- Configurable editor font size.
- Execution console.
- Script output and error messages.
- Built-in examples and code snippets.
- Script search and sorting.

The editor uses native Compose components.
Advanced editor features are still being developed.

</details>

<details>
<summary><b>HTML Studio and WebView</b></summary>

Create interactive HTML applications using
standard web technologies.

- HTML5.
- CSS and CSS animations.
- JavaScript and DOM operations.
- Canvas 2D.
- SVG graphics and animations.
- GIF and WebP images.
- MP4 and WebM video.
- Audio playback.
- Local and remote content.
- Media playback controls.
- Full-screen presentation.
- Dynamic CSS injection.
- Asynchronous JavaScript evaluation.

Custom WebView extensions include:

| Method | Description |
| --- | --- |
| loadPage() | Load page content |
| loadMedia() | Load media content |
| setCSS() | Apply custom styles |
| removeCSS() | Remove injected styles |
| setText() | Update element text |
| setHTML() | Update element content |
| setAttribute() | Modify element attributes |
| querySelector() | Query page elements |
| animate() | Configure element animation |
| mediaControl() | Control media playback |
| evaluateAsyncJavaScript() | Evaluate asynchronous code |
| presentFullScreen() | Present a full-size WebView |

These extensions are specific to this Android fork.

</details>

<details>
<summary><b>Home-screen widgets</b></summary>

Create Android home-screen widgets directly
from JavaScript scripts.

Widgets use the native Android AppWidget
and RemoteViews infrastructure.

- Custom widget layouts.
- Text, images and backgrounds.
- Configurable colors and typography.
- Launcher-controlled widget resizing.
- Widget configuration screens.
- Frame-based animations.
- Custom animation frames.
- Adjustable animation quality.
- Adjustable requested frame rate.
- GIF and video frame conversion.

Built-in effects include Matrix Rain, snow,
rain, stars, particles and animated waves.

Android-specific widget extensions:

| API | Description |
| --- | --- |
| HomeWidget.presets() | Available animation presets |
| HomeWidget.capabilities() | Engine capabilities |
| HomeWidget.qualityProfiles() | Quality profiles |
| HomeWidget.plan() | Animation resource planning |
| ListWidget.setAnimation() | Configure an animation |
| ListWidget.setAnimationFrames() | Set custom frames |
| ListWidget.clearAnimation() | Remove animation |
| ListWidget.animationInfo() | Animation configuration |
| ListWidget.setAnimationQuality() | Requested quality |
| ListWidget.setAnimationFPS() | Requested frame rate |

Quality profiles range from SD to 8K.
Actual frame dimensions are automatically
adjusted to Android memory limits.

Standard Android widgets cannot host arbitrary
WebViews or continuously render Canvas content.

</details>

<details>
<summary><b>Wallpaper and overlay engines</b></summary>

Separate engines are available for animated
wallpapers and floating overlay widgets.

Live Wallpaper:

- Native Canvas effects.
- GIF and video wallpapers.
- Experimental HTML wallpapers.
- Configurable colors and animation speed.
- Frame rate and density settings.

Live Widget:

- Floating HTML and Canvas content.
- Embedded media and animated effects.
- Window resizing and positioning.
- Pause, resume and close controls.

Floating widgets require Android overlay permission.
They are separate from standard home-screen widgets.

</details>

<details>
<summary><b>File management and cloud folders</b></summary>

The application includes a native Compose file
browser connected to its internal storage.

- File and directory creation.
- Import and export.
- Rename and delete operations.
- File search and sorting.
- Editing supported text formats.
- Local media storage.
- Internal script selection.
- User-authorized external folders.
- Cloud folder configuration.
- Manual synchronization.
- Pending synchronization operations.

External folders are accessed through the
Android Storage Access Framework.

FileManager.iCloud() uses an Android folder
integration. It does not connect directly
to Apple's iCloud service.

</details>

---

## Русский

Scriptable — независимое приложение с открытым
исходным кодом для автоматизации Android
на JavaScript.

Позволяет создавать скрипты, пользовательские
виджеты рабочего стола, интерактивные
HTML-приложения и инструменты автоматизации.

Интерфейс разработан на Kotlin и Jetpack Compose
с использованием Material 3 Expressive.

<details>
<summary><b>Интерфейс и персонализация</b></summary>

- Нативный Jetpack Compose.
- Компоненты Material 3 Expressive.
- Пружинные анимации и изменение формы.
- Анимированная навигация.
- Тональные поверхности и цветовые схемы.
- Системные динамические цвета Monet.
- Пользовательские HEX-цвета.
- Светлая, тёмная, системная и AMOLED-темы.
- Векторные Material Rounded Icons.
- Адаптивная иконка приложения.
- Поддержка тематических иконок Android.
- Русский и английский языки.
- Мастер первоначальной настройки.
- Нативные диалоги и нижние панели.

</details>

<details>
<summary><b>JavaScript и системные API</b></summary>

Среда выполнения JavaScript ориентирована
на совместимость с API оригинального Scriptable.

Доступные категории функций:

- Выполнение JavaScript.
- Асинхронные операции.
- HTTP и HTTPS запросы.
- Работа с файлами.
- JSON и бинарные данные.
- Защищённое хранилище Keychain.
- Информация об устройстве.
- Уведомления.
- Календарь и контакты.
- Работа с датой и временем.
- Обработка изображений.
- Создание виджетов.
- WebView.
- Аргументы скриптов и URL-схемы.

В приложение встроены документация API
и примеры скриптов, доступные без интернета.

Некоторые API iOS реализованы частично
или заменены аналогами Android.

</details>

<details>
<summary><b>Редактор скриптов</b></summary>

- Создание JavaScript и HTML файлов.
- Импорт и экспорт скриптов.
- Редактирование исходного кода.
- Настройка названия, значка и цвета.
- Настраиваемый размер шрифта.
- Консоль выполнения.
- Отображение ошибок.
- Готовые примеры.
- Вставки кода.
- Поиск и сортировка.

Редактор использует нативные компоненты
Jetpack Compose.

</details>

<details>
<summary><b>HTML Studio и WebView</b></summary>

Создание собственных мини-приложений
с использованием веб-технологий.

Поддерживаются:

- HTML5, CSS и JavaScript.
- CSS-анимации.
- Canvas 2D.
- SVG-графика.
- Анимированные SVG.
- GIF, PNG, JPG и WebP.
- Видео MP4 и WebM.
- Воспроизведение аудио.
- Полноразмерное представление WebView.
- Управление мультимедиа.
- Динамическое изменение HTML и CSS.
- Асинхронное выполнение JavaScript.

Дополнительные методы WebView разработаны
специально для Android-версии Scriptable.

</details>

<details>
<summary><b>Виджеты рабочего стола</b></summary>

Виджеты добавляются через стандартное
меню виджетов Android.

- Пользовательские макеты.
- Текст, изображения и фоны.
- Настраиваемые цвета и шрифты.
- Изменение размера через лаунчер.
- Покадровые анимации.
- Пользовательские последовательности кадров.
- Конвертация GIF и видео.
- Настройка запрашиваемого качества и FPS.

Профили качества:

| Профиль | Разрешение по длинной стороне |
| --- | --- |
| SD | 480 px |
| HD | 720 px |
| Full HD | 1080 px |
| QHD | 1440 px |
| 2K | 2048 px |
| 4K | 3840 px |
| 8K | 7680 px |
| Auto | Адаптивное |

Указанные значения являются запрашиваемыми,
а не гарантированными разрешениями.

Доступны Matrix Rain, снег, дождь, звёзды,
частицы и другие эффекты.

Фактическое качество зависит от ограничений
RemoteViews, памяти Android и лаунчера.

</details>

<details>
<summary><b>Живые обои и плавающие виджеты</b></summary>

Отдельные движки для анимированных обоев
и плавающих окон.

Живые обои:

- Нативные Canvas-анимации.
- Видео и GIF.
- Экспериментальный HTML-рендерер.
- Настройка цвета, скорости и плотности.
- Управление частотой кадров.

Плавающие виджеты:

- HTML, CSS и JavaScript.
- Canvas и встроенное мультимедиа.
- Перемещение и изменение размера.
- Пауза и возобновление анимации.

Плавающие окна требуют отдельного разрешения
Android и не заменяют обычные виджеты.

</details>

<details>
<summary><b>Файлы и облачное хранилище</b></summary>

Встроенный файловый менеджер реализован
на Jetpack Compose.

- Создание файлов и папок.
- Импорт и экспорт.
- Переименование и удаление.
- Редактирование текстовых форматов.
- Хранение фотографий и видео.
- Поиск и сортировка.
- Выбор файлов при импорте скриптов.
- Подключение внешних папок.
- Настройки облачной папки.
- Ручная синхронизация.
- Очередь операций синхронизации.

Доступ к внешним папкам осуществляется через
Android Storage Access Framework.

Интеграция FileManager.iCloud() не является
подключением к сервису Apple iCloud.

</details>

---

## Compatibility / Совместимость

| Component | Requirement |
| --- | --- |
| Android | 8.0+ |
| System Monet | Android 12+ |
| Themed icons | Android 13+ |
| Root | Not required |
| Interface | Jetpack Compose |
| Design system | Material 3 Expressive |
| License | MIT |

> [!NOTE]
> Scriptable is an unofficial Android implementation.
> It is not affiliated with the original iOS application.
>
> Scriptable является неофициальной реализацией
> для Android и не связан с разработчиком приложения iOS.

> [!IMPORTANT]
> iOS API compatibility is partial. Widget animation
> resolution and frame rate depend on Android system
> limits and launcher behavior.
>
> Совместимость с API iOS частичная.
> Качество и FPS виджетов зависят от Android
> и используемого лаунчера.

## Development / Разработка

<details>
<summary><b>Project architecture / Архитектура</b></summary>

The project combines a native Compose interface,
Android system integration and a JavaScript runtime.

| Technology | Purpose |
| --- | --- |
| Kotlin | Compose interface |
| Java | Android services and native bridge |
| JavaScript | Scriptable runtime and APIs |
| HTML / CSS | User-created web applications |
| WebView | JavaScript and HTML execution |
| RemoteViews | Home-screen widgets |
| WallpaperService | Live wallpapers |
| WindowManager | Overlay widgets |
| Android SAF | External and cloud folders |
| Gradle | Build system |

WebView is used for scripting and user-created
HTML content. The primary application interface
uses native Jetpack Compose.

</details>

<details>
<summary><b>Project structure / Структура проекта</b></summary>

    app/
      src/main/java/
      src/main/assets/
      src/main/res/
      src/test/
    docs/
    gradle/wrapper/
    ports/
    tests/
    tools/

- `app/src/main/java/` — Kotlin and Java sources.
- `app/src/main/assets/` — runtime, API documentation
  and bundled examples.
- `app/src/main/res/` — Android resources and icons.
- `app/src/test/` — Android unit tests.
- `docs/` — technical documentation.
- `ports/` — imported script examples.
- `tests/` — JavaScript runtime tests.
- `tools/` — development and build utilities.

</details>

<details>
<summary><b>Build from source / Сборка</b></summary>

Requirements:

- JDK 17 or 21.
- Android SDK Platform 36.
- Compatible Android Build Tools.
- Gradle 8.11.1.
- Access to Gradle and Maven repositories.

Android Studio or Gradle:

```bash
./gradlew assembleDebug
```

Debug APK:

    app/build/outputs/apk/debug/app-debug.apk

Termux with a configured ARM64 build environment:

```bash
bash build-compose.sh --debug
```

Signed release:

```bash
bash build-compose.sh --release
```

Release signing requires private signing properties.

The SCRIPTABLE_SIGNING_PROPERTIES environment
variable can point to a private signing.properties
file containing:

- storeFile
- storePassword
- keyAlias
- keyPassword

Private signing files must remain outside
the public repository.

</details>

<details>
<summary><b>Testing / Тестирование</b></summary>

Install JavaScript development dependencies:

```bash
npm ci
```

Run focused runtime tests:

```bash
npm run test:focused
```

Check API inventory:

```bash
npm run test:api
```

Run the full JavaScript test suite:

```bash
npm test
```

Android unit tests and lint:

```bash
./gradlew testDebugUnitTest lintDebug
```

API inventory tests verify member presence.
They do not guarantee complete behavioral
compatibility with the iOS application.

The full test suite contains known graphics
and legacy example regressions.

</details>

<details>
<summary><b>Security and permissions / Безопасность</b></summary>

Permissions depend on the APIs and features used
by individual scripts.

External file access requires user authorization.
Floating widgets require overlay permission.
System integrations may require Android runtime
permissions.

Review third-party scripts before executing them.

Never publish private signing keys, credentials
or API tokens.

</details>

<details>
<summary><b>Credits / Авторы</b></summary>

Based on:

- [EdenleeGitHub/scriptable-android](https://github.com/EdenleeGitHub/scriptable-android)
- [PascalBru/ios-scriptable](https://github.com/PascalBru/ios-scriptable)

Android fork maintained by
[uuoxz](https://github.com/uuoxz).

Original copyright notices and third-party
licenses are preserved.

</details>

## License

[MIT License](LICENSE)

See [CHANGELOG.md](CHANGELOG.md),
[CONTRIBUTING.md](CONTRIBUTING.md)
and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
