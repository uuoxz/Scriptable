# Home widget rendering (0.2.28)

`speed` changes the duration of a complete Matrix loop; the number of prepared frames is adjusted to preserve the requested cadence where memory permits. Positive fractional values are supported. `fps: 1`, `quality: "original"`, `palette`, `rainbow` and `backgroundGradient` are supported. Colors use Android `#RRGGBB` or `#AARRGGBB` notation. RGB565 has no alpha channel. `original` bypasses the named quality ceiling; it does not bypass widget size or memory.

`HomeWidget.plan()` estimates output before rendering. `await HomeWidget.status()` reports the last submitted render plan and render error for configured widgets. The reported FPS is a scheduled interval, not a measurement of launcher playback.

Standard RemoteViews uses ViewFlipper and loops locally. A one-shot animation (`loop: false`) is rejected because the launcher has no supported completion callback to stop the sequence after one iteration. The app retains its launcher-dependent bitmap/heap/action-count safety limits (including a 256 prepared-view ceiling), and adapts frame dimensions/count. Other wallpaper/overlay presets still have their separate geometry, FPS and particle bounds. Large JS payloads can still exhaust VM memory; this is not unlimited memory.

Foreground runtime watchdog and bridge timeout default to zero (disabled); `executionTimeoutMs` can be supplied by a runner caller, and `widgetExecutionTimeoutMs` in settings enables the native background watchdog. Android may still stop background jobs. HTTP `Request.timeoutInterval` remains caller-controlled, with zero meaning no socket timeout.

New cloud queue entries store their snapshots on private disk rather than embedding Base64 in preferences. Old inline entries are still readable. File and script contents may still be materialized by APIs returning strings/data.

## Verification

The bug report provided from the phone was from a local repository that still contained older 1 MiB/120-frame/16 MiB restrictions. This version is based on the separately supplied 0.2.27 source archive, not that old checkout. No APK or remote repository was modified by this archive creation.

Run `npm run test:focused`, `npm run test:api`, `node --test tests/presentation.test.cjs`, and compile/run `tests/HomeAnimationSmoke.java` with `HomeAnimationModel.java`. Run a native build and test on a device before publishing.
