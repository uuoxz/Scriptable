#!/usr/bin/env python3
"""Convert the first short segment of a local video or GIF into a looping AppWidget script."""
import argparse, base64, json, pathlib, subprocess, tempfile
p=argparse.ArgumentParser(description=__doc__)
p.add_argument('input',type=pathlib.Path);p.add_argument('output',type=pathlib.Path)
p.add_argument('--fps',type=int,default=10)
p.add_argument('--frames',type=int,default=24)
p.add_argument('--size',type=int,default=144)
a=p.parse_args()
if a.fps<2 or a.frames<2 or a.size<2:p.error('FPS, frame count and size must be at least 2')
if not a.input.is_file():p.error('Input does not exist')
# Preserve requested encoding; the Android widget renderer adapts to its memory budget.
with tempfile.TemporaryDirectory() as tmp:
    folder=pathlib.Path(tmp)
    side=a.size
    quality=5
    while True:
        for f in folder.glob('*.jpg'): f.unlink()
        subprocess.run(['ffmpeg','-nostdin','-v','error','-i',str(a.input.resolve()),'-an','-vf',f'fps={a.fps},scale={side}:{side}:force_original_aspect_ratio=decrease:force_divisible_by=2','-frames:v',str(a.frames),'-q:v',str(quality),str(folder/'%03d.jpg')],check=True)
        frames=[base64.b64encode(f.read_bytes()).decode('ascii') for f in sorted(folder.glob('*.jpg'))]
        if len(frames)<2:p.error('Clip is too short; use longer input or higher FPS')
        code='// Offline pre-rendered media loop. No audio.\nconst frames = '+json.dumps(frames)+'\n  .map(s => new Image(Data.fromBase64String(s), "image/jpeg"));\nconst widget = new ListWidget();\nwidget.setAnimationFrames(frames, {fps: '+str(a.fps)+'});\nScript.setWidget(widget);\nScript.complete();\n'
        break
    a.output.write_text(code,encoding='utf-8')
    print(f'{len(frames)} frames, {a.fps} FPS requested, {side}px encoding side, {len(code.encode("utf-8"))} script bytes')
