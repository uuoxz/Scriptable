'use strict';
const test=require('node:test'),assert=require('node:assert/strict'),fs=require('node:fs'),path=require('node:path'),vm=require('node:vm');
const assets=path.resolve(__dirname,'../app/src/main/assets');
function run(code,config={},extra={}) {return new Promise((resolve,reject)=>{
  const messages=[];const box={setTimeout,clearTimeout,TextEncoder,TextDecoder,Uint8Array,URL,crypto:require('node:crypto').webcrypto,btoa:v=>Buffer.from(v,'binary').toString('base64'),atob:v=>Buffer.from(v,'base64').toString('binary')};box.self=box;vm.createContext(box);
  box.importScripts=(...names)=>names.forEach(name=>vm.runInContext(fs.readFileSync(path.join(assets,name),'utf8'),box,{filename:name}));
  const timeout=setTimeout(()=>reject(new Error('Worker timeout')),3000);
  box.postMessage=msg=>{messages.push(structuredClone(msg));if(msg.type==='host')queueMicrotask(()=>box.onmessage({data:{type:'hostResult',id:msg.id,ok:true,result:true}}));if(msg.type==='done'||msg.type==='error'){clearTimeout(timeout);resolve({end:msg,messages});}};
  vm.runInContext(fs.readFileSync(path.join(assets,'runtime.js'),'utf8'),box);box.onmessage({data:{type:'run',code,context:{script:{id:'home-test',name:'Home test'},config,...extra}}});
});}
const png='iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO7+XGkAAAAASUVORK5CYII=';
const operation=r=>r.messages.find(m=>m.type==='host'&&m.action==='widget.save');
test('standard widget serializes animation via widget.save, not overlay or wallpaper',async()=>{
 const r=await run('const w=new ListWidget();w.setAnimation("matrix",{fps:12,frames:24,color:"#00FF41"});Script.setWidget(w);Script.complete();',{runsInWidget:true,runsInApp:false,widgetId:42});assert.equal(r.end.type,'done');const op=operation(r);assert.equal(op.payload.tree.homeAnimation.mode,'matrix');assert.equal(op.payload.tree.homeAnimation.fps,12);assert.equal(op.payload.targetWidgetId,42);assert.ok(!r.messages.some(m=>/^(livewidget|wallpaper)\./.test(m.action||'')));
});
test('custom image frames survive serialization',async()=>{const r=await run(`const i=new Image(Data.fromBase64String('${png}'),'image/png');const w=new ListWidget();w.setAnimationFrames([i,i],{fps:8});Script.setWidget(w);`);assert.equal(r.end.type,'done');assert.equal(operation(r).payload.tree.homeAnimation.images.length,2);assert.match(operation(r).payload.tree.homeAnimation.images[0],/^data:image\/png;base64,/);});
test('bad options, frame count, color and preset are rejected',async()=>{const r=await run(`const w=new ListWidget();let count=0;for(const f of [()=>w.setAnimation('bad'),()=>w.setAnimation('matrix',{fps:-1}),()=>w.setAnimation('matrix',{color:'bad'}),()=>w.setAnimationFrames([]),()=>w.setAnimationFrames(['x','y'])]){try{f()}catch(e){count++}}console.log(count);`);assert.equal(r.end.type,'done');assert.equal(r.messages.find(m=>m.type==='log').values[0],5);});
test('clearAnimation restores ordinary widget, capabilities are truthful',async()=>{const r=await run('const w=new ListWidget();w.setAnimation("matrix");w.clearAnimation();Script.setWidget(w);console.log(HomeWidget.capabilities());');assert.equal(r.end.type,'done');assert.equal(operation(r).payload.tree.homeAnimation,undefined);const c=r.messages.find(m=>m.type==='log').values[0];assert.equal(c.standardWidget,true);assert.equal(c.overlay,false);assert.equal(c.wallpaper,false);assert.equal(c.liveHTML,false);});
test('shipped Matrix example runs in widget and app modes',async()=>{const code=fs.readFileSync(path.resolve(__dirname,'../ports/Matrix-Rain-HomeWidget.js'),'utf8');for(const config of [{runsInWidget:true,runsInApp:false},{runsInWidget:false,runsInApp:true}]){const r=await run(code,config);assert.equal(r.end.type,'done');assert.equal(operation(r).payload.tree.homeAnimation.mode,'matrix');}});

test('HD Matrix accepts 60 FPS and 48 frames with standard AppWidget serialization',async()=>{const r=await run('const w=new ListWidget();w.setAnimation("matrix",{fps:60,frames:48});Script.setWidget(w);');assert.equal(r.end.type,'done');assert.equal(operation(r).payload.tree.homeAnimation.fps,60);assert.equal(operation(r).payload.tree.homeAnimation.frames,48);});

test('4K/max FPS and quality mutation serialize',async()=>{const r=await run('const w=new ListWidget();w.setAnimation("matrix",{quality:"4k",fps:"max",frames:120});w.setAnimationQuality("8K");w.setAnimationFPS(144);Script.setWidget(w);console.log(w.animationInfo());');assert.equal(r.end.type,'done');const a=operation(r).payload.tree.homeAnimation;assert.equal(a.quality,'8k');assert.equal(a.fps,144);assert.equal(a.frames,120);});
test('plan respects memory and display limits',async()=>{const r=await run('console.log(HomeWidget.plan({width:3840,height:2160,quality:"4k",fps:"max",frames:120,displayHz:144,mode:"matrix"}));');assert.equal(r.end.type,'done');const a=r.messages.find(m=>m.type==='log').values[0];assert.ok(a.bitmapBytes<=6291456);assert.equal(a.intervalMs,7);assert.ok(a.downscaled);});
test('auto FPS and fit options are preserved',async()=>{const r=await run('const w=new ListWidget();w.setAnimation("stars",{fps:"auto",quality:"fhd",fit:"contain",format:"argb8888"});Script.setWidget(w);console.log(Device.displayInfo());');assert.equal(r.end.type,'done');const a=operation(r).payload.tree.homeAnimation;assert.equal(a.fps,0);assert.equal(a.fit,'contain');assert.equal(a.format,'argb8888');});

// Synthetic base64 buffers exercise the transport, not image decoding.
test('custom animation above the old 1 MiB threshold survives widget.save',async()=>{
 const r=await run(`const i=new Image(Data.fromBase64String(btoa('x'.repeat(450000))),'image/png');const w=new ListWidget();w.setAnimationFrames([i,i],{fps:30});Script.setWidget(w);`);
 assert.equal(r.end.type,'done');const frames=operation(r).payload.tree.homeAnimation.images;assert.ok(frames.reduce((n,s)=>n+s.length,0)>1048576);assert.equal(frames.length,2);
});
test('large native frame sequences retain original encoded data',async()=>{
 const r=await run(`self.__runtime.syncHost=()=>{throw Error('Unexpected compression');};const i=new Image(Data.fromBase64String(btoa('x'.repeat(900000))),'image/png');const w=new ListWidget();w.setAnimationFrames(Array(16).fill(i),{fps:30});Script.setWidget(w);`,{}, {nativeRuntime:true});
 assert.equal(r.end.type,'done');const frames=operation(r).payload.tree.homeAnimation.images;assert.equal(frames.length,16);assert.ok(frames.reduce((n,s)=>n+s.length,0)>16*1024*1024);assert.ok(frames.every(s=>s.length>1000000));
});
test('requested frame count beyond 120 is accepted and planned for launcher budget',async()=>{
 const r=await run('const w=new ListWidget();w.setAnimation("matrix",{frames:500,fps:30});Script.setWidget(w);console.log(HomeWidget.plan({frames:500,fps:30}));');
 assert.equal(r.end.type,'done');assert.equal(operation(r).payload.tree.homeAnimation.frames,500);const plan=r.messages.find(m=>m.type==='log').values[0];assert.equal(plan.requestedFrames,500);assert.ok(plan.frames>120&&plan.frames<500);assert.ok(plan.bitmapBytes<=6291456);assert.ok(plan.downscaled);
});
test('lazy native storage reads only requested file and preserves copy semantics',async()=>{
 const r=await run(`let calls=0;self.__runtime.syncHost=(action,p)=>{if(action!=='file.read'||p.path!=='/documents/big.txt')throw Error('Unexpected file request');calls++;return {base64:btoa('abc')};};const fm=FileManager.local();const path='/documents/big.txt';console.log(fm.fileSize(path),calls);fm.copy(path,'/documents/copy.txt');console.log(fm.readString('/documents/copy.txt'),fm.readString(path),calls);`,{}, {nativeRuntime:true,files:{'/documents':{type:'directory'},'/documents/big.txt':{type:'file',nativeFile:true,size:3},'/documents/unread.bin':{type:'file',nativeFile:true,size:99999999}}});
 assert.equal(r.end.type,'done');const logs=r.messages.filter(m=>m.type==='log');assert.deepEqual(logs[0].values,[3/1024,0]);assert.deepEqual(logs[1].values,['abc','abc',1]);
});
test('HTML over 1 MiB is accepted by live widget API',async()=>{
 const r=await run(`await LiveWidget.showHTML('<p>'+ 'x'.repeat(1100000)+'</p>');`,{runsInApp:true,runsInWidget:false});assert.equal(r.end.type,'done');assert.ok(r.messages.some(m=>m.action==='livewidget.show'&&m.payload.html.length>1048576));
});
test('zero selects automatic display-dependent memory budget',async()=>{
 const r=await run('console.log(HomeWidget.plan({width:1000,height:1000,frames:4,budgetBytes:0}));',{}, {device:{screenSize:{width:500,height:1000},screenScale:3}});
 assert.equal(r.end.type,'done');assert.equal(r.messages.find(m=>m.type==='log').values[0].budgetBytes,18000000);
});

test('Matrix speed, original profile, alpha, palettes and low FPS are preserved',async()=>{
 const r=await run(`const w=new ListWidget();w.setAnimation('matrix',{fps:1,speed:0.1,density:300,quality:'original',color:'#80FF0000',background:'#000000',palette:['#FF0000','#0000FF'],backgroundGradient:['#111111','#222222']});Script.setWidget(w);`);
 assert.equal(r.end.type,'done');const a=operation(r).payload.tree.homeAnimation;assert.equal(a.speed,.1);assert.equal(a.fps,1);assert.equal(a.density,300);assert.equal(a.quality,'original');assert.equal(a.color,'#80FF0000');assert.equal(a.palette.length,2);
});
test('Matrix playback speed scales the period rather than rounding revolutions',async()=>{
 const r=await run(`const p=speed=>HomeWidget.plan({mode:'matrix',frames:48,fps:30,speed,quality:'original'});console.log([p(.5),p(1),p(2)]);`);
 assert.equal(r.end.type,'done');const [slow,normal,fast]=r.messages.find(m=>m.type==='log').values[0];assert.equal(slow.loopSeconds,normal.loopSeconds*2);assert.equal(fast.loopSeconds,normal.loopSeconds/2);assert.equal(slow.scheduledFps,normal.scheduledFps);
});
test('one-shot playback is explicitly rejected rather than silently looping',async()=>{
 const r=await run(`const w=new ListWidget();try{w.setAnimation('matrix',{loop:false});throw Error('unexpected')}catch(e){console.log(e.message);}`);assert.equal(r.end.type,'done');assert.match(r.messages.find(m=>m.type==='log').values[0],/One-shot/);
});
