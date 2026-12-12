# Build 29 preview verification

The in-app preview is separate from the Android launcher. It shares the native frame renderer with RemoteViews but renders frames incrementally without launcher IPC. The preview uses a heap-aware bitmap plan and bounded custom-frame cache; it does not promise the same resolution or FPS as a launcher. Preset frames and converted video/GIF frame sequences play locally. The media picker also previews device-supported video codecs, static images, animated GIF/WebP (Android 9+) and self-contained offline HTML/SVG. Android 8 falls back to a static image for animated image files. HTML previews do not expose a native bridge or network/file/content access. Full HTML Studio/WebView operation is unchanged.

## Automated checks performed

- Focused Node suite: 31 passing, including 3 source-wiring regression checks for the preview. These are not device UI tests.
- API inventory: 731/731.
- Pure Java HomeAnimationSmoke: 598,798 assertions passed.
- Kotlin PSI parser: 3 changed Kotlin files, no syntax errors. Java parser: 3 changed/new Java files, no syntax errors. This is not Android type checking or compilation.
- Full Node suite: 117 passed, 56 failed (demo suite and unavailable Canvas dependency; same counts as Build 28).
- Android SDK 36 and Gradle dependency cache are unavailable in the build environment. The new Robolectric graphics tests, Android compilation, lint, APK signing and device playback are not verified.

## Device smoke test

1. Install a signed 0.2.29 build over the existing app using the same signing key. In Settings confirm version 0.2.29; the label is read from installed package metadata.
2. Create a widget with `setAnimation("matrix", {color:"#000000", background:"#FFFFFF", fps:20, frames:48, speed:0.8, density:90, quality:"4k", format:"rgb565"})` and run. Preview should show black rain on white, changing frames. Pause, restart, switch Small/Medium/Large, close, reopen. Use an actual launcher widget to verify independently.
3. Convert a short MP4 to image frames using the existing media tool and run the resulting script. Verify consecutive frames in the preview.
4. From editor menu open media preview, choose an MP4, a GIF, an image and an offline HTML/SVG. Verify playback, close and background/foreground behavior, and error message for unsupported codecs. HTML editor also offers a direct offline HTML preview.
5. Open keyboard, confirm console collapses, then close keyboard, run and preview. Toggle Expressive animations off and verify spring transitions no longer run.
6. Run `./gradlew testDebugUnitTest lintDebug assembleDebug` in a configured Android SDK environment. `WidgetPreviewRendererTest` checks custom image order and black/white Matrix rendering under Robolectric native graphics.
