#!/usr/bin/env python3
"""Convert the first short segment of a local video or GIF into a looping AppWidget script."""
import argparse, base64, json, pathlib, subprocess, tempfile
p=argparse.ArgumentParser(description=__doc__)
p.add_argument('input',type=pathlib.Path);p.add_argument('output',type=pathlib.Path)
p.add_argument('--fps',type=int,choices=range(2,241),default=10)
p.add_argument('--frames',type=int,choices=range(2,121),default=24)
p.add_argument('--size',type=int,choices=range(48,7681),default=144)
a=p.parse_args()
if not a.input.is_file():p.error('Input does not exist')
with tempfile.TemporaryDirectory() as tmp:
    folder=pathlib.Path(tmp)
    subprocess.run(['ffmpeg','-nostdin','-v','error','-i',str(a.input.resolve()),'-an','-vf',f'fps={a.fps},scale={a.size}:{a.size}:force_original_aspect_ratio=decrease:force_divisible_by=2','-frames:v',str(a.frames),'-q:v','5',str(folder/'%03d.jpg')],check=True)
    frames=[base64.b64encode(f.read_bytes()).decode('ascii') for f in sorted(folder.glob('*.jpg'))]
    if len(frames)<2:p.error('Clip is too short; use longer input or higher FPS')
    if sum(len(f)+23 for f in frames)>950000:p.error('Too much data; reduce --size or --frames')
    code='// Offline pre-rendered media loop. Build 17+ required. No audio.\nconst frames = '+json.dumps(frames)+'\n  .map(s => new Image(Data.fromBase64String(s), "image/jpeg"));\nconst widget = new ListWidget();\nwidget.backgroundImage = frames[0];\nwidget.setAnimationFrames(frames, {fps: '+str(a.fps)+'});\nScript.setWidget(widget);\nScript.complete();\n'
    a.output.write_text(code,encoding='utf-8')
    print(f'{len(frames)} frames, {a.fps} FPS requested, {len(code)} script characters')
