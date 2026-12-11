# Scriptable

![Material 3](https://img.shields.io/badge/Material_3-Expressive-D0BCFF?style=flat-square&logo=materialdesign&logoColor=black)
![Compose](https://img.shields.io/badge/Jetpack-Compose-A8C7FA?style=flat-square&logo=jetpackcompose)
![Monet](https://img.shields.io/badge/Monet-Dynamic_Color-B7E4C7?style=flat-square)
![Android](https://img.shields.io/badge/Android-8.0%2B-C4E7BA?style=flat-square&logo=android)
![License](https://img.shields.io/badge/License-MIT-E8DEF8?style=flat-square)

## English

Scriptable is an open-source JavaScript automation
environment for Android, inspired by Scriptable for iOS.

Create custom scripts, home-screen widgets,
interactive HTML applications and automation tools
using a native Jetpack Compose interface.

<details>
<summary><b>Material 3 Expressive</b></summary>

- Native Jetpack Compose interface
- Material 3 Expressive motion and components
- System dynamic colors (Monet)
- Custom color palettes
- Light, dark, system and AMOLED themes
- Material Rounded Icons
- Adaptive and themed launcher icon
- Animated onboarding and dialogs

</details>

<details>
<summary><b>Scripting and APIs</b></summary>

- JavaScript and HTML execution
- CSS, Canvas and SVG
- WebView and multimedia
- HTTP and HTTPS requests
- FileManager and Keychain
- Local storage and cloud folders
- Script editor
- Built-in API documentation
- Offline script examples

</details>

<details>
<summary><b>Widgets and animations</b></summary>

- Android home-screen widgets
- Frame-based animated widgets
- Custom animation effects
- Matrix Rain, particles, stars and waves
- GIF and video frame conversion
- Adjustable quality and frame rate
- Separate live wallpaper and overlay engines

Animation quality depends on Android memory
limits and launcher capabilities.

</details>

<details>
<summary><b>File management</b></summary>

- Internal file browser
- Import and export
- File and folder management
- JavaScript, HTML, CSS, JSON and SVG files
- User-authorized cloud folders
- Android Storage Access Framework integration

</details>

---

## Русский

Scriptable — приложение с открытым исходным кодом
для автоматизации Android на JavaScript,
создания собственных виджетов и HTML-приложений.

Интерфейс реализован на Jetpack Compose
с использованием Material 3 Expressive
и системных динамических цветов Monet.

<details>
<summary><b>Интерфейс и оформление</b></summary>

- Нативный Jetpack Compose
- Material 3 Expressive
- Пружинные анимации и морфинг
- Системная палитра Monet
- Пользовательские цветовые схемы
- Светлая, тёмная и AMOLED-темы
- Адаптивная иконка приложения
- Анимированное приветствие
- Настройки и диалоги Material 3

</details>

<details>
<summary><b>Скрипты и API</b></summary>

- Выполнение JavaScript и HTML
- CSS, Canvas и SVG
- WebView с поддержкой мультимедиа
- HTTP и HTTPS запросы
- FileManager и Keychain
- Редактор исходного кода
- Встроенная документация API
- Готовые примеры скриптов

</details>

<details>
<summary><b>Виджеты и анимации</b></summary>

- Виджеты рабочего стола Android
- Покадровые анимации
- Пользовательские визуальные эффекты
- Matrix Rain, снег, звёзды и частицы
- Преобразование GIF и видео в кадры
- Настраиваемое качество и FPS
- Отдельные движки обоев и оверлеев

Фактическая частота кадров и разрешение
зависят от ограничений Android и лаунчера.

</details>

<details>
<summary><b>Файловый менеджер</b></summary>

- Собственный каталог файлов
- Импорт и экспорт
- Создание и редактирование файлов
- Управление папками
- Подключение облачных папок
- Поддержка Android SAF

</details>

---

## Requirements / Требования

- Android 8.0+
- System Monet: Android 12+
- Root is not required

> [!NOTE]
> This is an unofficial Android implementation.
>
> Это неофициальная реализация Scriptable для Android.

> [!IMPORTANT]
> Compatibility with iOS APIs is partial.
> Cloud folders use Android SAF, not Apple iCloud.
>
> Совместимость с API iOS частичная.
> Облачные папки используют Android SAF, а не Apple iCloud.

<details>
<summary><b>Build from source / Сборка</b></summary>

Requirements:

- JDK 17 or 21
- Android SDK Platform 36
- Compatible Android Build Tools
- Gradle 8.11.1

```sh
./gradlew assembleDebug
```

Termux:

```sh
bash build-compose.sh --debug
```

Release builds require a private signing key.

</details>

<details>
<summary><b>Credits / Авторы</b></summary>

Based on:

- [EdenleeGitHub/scriptable-android](https://github.com/EdenleeGitHub/scriptable-android)
- [PascalBru/ios-scriptable](https://github.com/PascalBru/ios-scriptable)

Original licenses and third-party notices
are preserved in the repository.

</details>

## License

[MIT](LICENSE)
