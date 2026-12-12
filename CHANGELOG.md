# Changelog

## 0.2.30

- Correct the malformed upper-left corner of the terminal icon in Android launcher, adaptive and themed icons, in-app artwork, and website SVG/PNG assets.
- Preserve the existing icon palette and layout.

## 0.2.29

- Animate widget previews in-app using the same frame renderer as the launcher.
- Add preview pause/restart, size selection and target resolution/FPS information.
- Add local MP4/video, GIF/image, offline HTML/SVG preview and animated QuickLook images (Android 9+).
- Fix the hardcoded app version and collapse the console while the keyboard is open.
- Add Material 3 Expressive spring motion to cards, navigation icons, console and run controls.
- Cancel preview rendering on dismissal/background; retain launcher memory and IPC safeguards.

## 0.2.28

- Fix Matrix Rain loop timing, custom colors and alpha. Add RGB palettes, rainbow and background gradients.
- Accept 1 FPS, positive fractional speed, original quality and larger requested density.
- Reinflate the launcher animation when frames change; expose render diagnostics through `HomeWidget.status()`.
- Remove fixed foreground execution timeouts and make the widget watchdog optional; Android can still stop jobs.
- Store new cloud synchronization snapshots on disk and stream their upload.
- Remove obsolete limits from documentation and test the revised API.


## 0.2.27

- Remove fixed byte quotas for scripts, script library, private files, frame data, widget snapshots, WebView/HTML, native transfers, HTTP bodies and responses.
- Read private file contents on demand, stream file-picker imports and exports, and stream provider-folder imports.
- Preserve original custom frame encodings; accept requested frame counts above 120 and adapt the actual render plan to the launcher budget.
- Remove the media converter's 1 MiB output target. Keep runtime memory, Android IPC, permission and recursion safeguards.

## 0.2.26

- Remove the 1 MiB aggregate animation-frame rejection in JavaScript and Android.
- Automatically compact large custom frame sequences before widget transport.
- Derive bitmap planning budget from display dimensions; retain Android and transport safety limits.
- Media converter automatically adjusts embedded script encoding to fit the existing editor budget.


## 0.2.25 — fork snapshot

- Native Kotlin/Compose interface with Material 3 Expressive, dynamic colors and onboarding.
- Script editor, HTML studio, file picker, local/cloud folders and widget configuration.
- WebView media extensions, live wallpaper and overlay tools, standard home-screen widget frame animations.
- Adaptive launcher icon and the display name Scriptable.
- Repository cleanup: remove superseded build reports, obsolete preview assets and one-off development probes; document build and test limitations.

## Upstream history

## 0.2.1

- 修复默认 Alert 文本框颜色为 JSON `null` 时触发 `Unknown color`，影响问候与随手记等示例。
- 修复通知默认空链接被当成字符串 `"null"`，以及无取消动作时出现异常按钮。
- 修复组件空图片 tint、空链接和表格默认颜色的原生解析。
- 新增全部 20 个内置示例的执行检查及保存、取消、失败路径测试。
- 新增 10 项 Robolectric 安卓框架回归，并纳入 Android 打包流程。

## 0.2.0

- 增加图形、图片、表格、隔离网页和安卓系统服务桥接。
- 增加独立桌面组件配置、后台刷新及持久通知。
- 扩展为 20 个示例、60 组离线 API 说明。
- 改进品牌图标、代码高亮、补全、移动布局、主题和系统栏安全区。

## 0.1.0

- 初始安卓实现：脚本库、Worker 运行器、编辑器、网络、本地存储与基础组件。
