const {test}=require('node:test');const assert=require('node:assert/strict');const fs=require('node:fs');
const root='app/src/main/java/dev/scriptable/android/';const read=n=>fs.readFileSync(root+n,'utf8');
// Source wiring regressions only: device playback is separately verified on Android.
test('Compose preview consumes the animation spec with shared native rendering',()=>{
 const ui=read('ComposeStudio.kt'),p=read('WidgetPreview.kt'),native=read('HomeWidgetAnimation.java');
 assert.match(ui,/WidgetPreview\(t,family,appActive/);assert.match(p,/optJSONObject\("homeAnimation"\)/);assert.match(native,/FrameRenderer renderer=new FrameRenderer\(spec\)/);assert.match(p,/HomeWidgetAnimation\.FrameRenderer\(spec\)/);assert.match(p,/renderer\.render\(w,h,i,count,interval\)/);assert.doesNotMatch(ui,/Static preview; animation in launcher/);
});
test('Preview playback is cancellable and media routes are wired',()=>{
 const p=read('WidgetPreview.kt'),media=read('MediaPreview.kt'),ui=read('ComposeStudio.kt');
 assert.match(p,/ensureActive\(\)/);assert.match(p,/Dispatchers\.Default/);assert.match(p,/cache\.evictAll\(\)/);assert.match(ui,/onPause\(\)\{appActive=false/);assert.match(media,/stopPlayback\(\)/);assert.match(media,/AnimatedImageDrawable/);assert.match(media,/view\.destroy\(\)/);assert.match(media,/settings\.allowFileAccess=false/);assert.match(media,/settings\.blockNetworkLoads=true/);assert.match(ui,/QuickLookPreview\(it,appActive\)/);
});
test('Settings version is package-derived and preview family is used for pinning',()=>{
 const ui=read('ComposeStudio.kt');assert.match(ui,/getPackageInfo\(activity\.packageName,0\)\.versionName/);assert.match(ui,/Scriptable · \$installedVersion/);assert.match(ui,/pin\(it\.optString\("id"\),family\)/);assert.match(ui,/LaunchedEffect\(keyboardVisible\)\{showConsole=!keyboardVisible\}/);assert.doesNotMatch(ui,/Scriptable · 0\.2\./);
});
