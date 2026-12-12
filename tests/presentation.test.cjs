'use strict';
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const assets = path.resolve(__dirname, '../app/src/main/assets');

async function run(code, handler = () => null, extra = {}) {
  const messages = [], operations = []; let sandbox, finish;
  const ending = new Promise(resolve => { finish = resolve; });
  sandbox = {TextEncoder,TextDecoder,Uint8Array,setTimeout,clearTimeout,crypto:require('node:crypto').webcrypto,
    btoa:value=>Buffer.from(value,'binary').toString('base64'),atob:value=>Buffer.from(value,'base64').toString('binary'),
    postMessage(message) {
      message=structuredClone(message);messages.push(message);
      if(message.type==='host') { operations.push(message);Promise.resolve().then(()=>handler(message,event=>sandbox.onmessage({data:{type:'hostEvent',id:message.id,event}}))).then(result=>sandbox.onmessage({data:{type:'hostResult',id:message.id,ok:true,result}}),error=>sandbox.onmessage({data:{type:'hostResult',id:message.id,ok:false,error:error.message}})); }
      if(message.type==='error'||message.type==='done')finish(message);
    }};
  sandbox.self=sandbox;
  const context=vm.createContext(sandbox);
  sandbox.importScripts=(...names)=>{for(const name of names)if(['runtime-ui.js','runtime-wallpaper.js','runtime-livewidget.js'].includes(name))vm.runInContext(fs.readFileSync(path.join(assets,name),'utf8'),context,{filename:name});};
  vm.runInContext(fs.readFileSync(path.join(assets,'runtime.js'),'utf8'),context,{filename:'runtime.js'});
  sandbox.onmessage({data:{type:'run',code,context:{script:{id:'presentation-test',name:'展示测试'},device:{locale:'en-US'},...extra}}});
  const timer=setTimeout(()=>finish({type:'error',message:'Timed out'}),3000), end=await ending;clearTimeout(timer);return {end,messages,operations};
}

test('WebView loads isolated HTML and evaluates with completion semantics',async()=>{
  const result=await run(`const v=new WebView();await v.loadHTML('<h1>Hello</h1>','https://example.com/');console.log(await v.evaluateJavaScript('completion({value:42})',true));console.log(await v.getHTML());await v.present(true);await v.close();`,message=>{
    if(message.action==='webview.evaluate')return message.payload.useCallback?{value:42}:'<html>Hello</html>';
    return null;
  });
  assert.equal(result.end.type,'done');assert.deepEqual(result.operations.map(item=>item.action),['webview.load','webview.evaluate','webview.evaluate','webview.present','webview.close']);
  assert.equal(result.operations[0].payload.baseURL,'https://example.com/');assert.equal(result.operations[1].payload.useCallback,true);assert.equal(result.operations[3].payload.fullscreen,true);
  assert.deepEqual(result.messages.filter(item=>item.type==='log').map(item=>item.values),[[{value:42}],['<html>Hello</html>']]);
});

test('WebView static loaders close views after presentation failure',async()=>{
  const result=await run(`try{await WebView.loadURL('https://example.com',new Size(200,100),true)}catch(e){console.log(e.message)}`,message=>{if(message.action==='webview.present')throw new Error('closed by host');});
  assert.equal(result.end.type,'done');assert.deepEqual(result.operations.map(item=>item.action),['webview.load','webview.present','webview.close']);assert.equal(result.messages.find(item=>item.type==='log').values[0],'closed by host');
});

test('WebView loadRequest uses full HTTP transport with non-GET request',async()=>{
  const result=await run(`const r=new Request('https://example.com');r.method='PUT';r.body='value';const w=new WebView();await w.loadRequest(r);`,message=>message.action==='request'?{body:Buffer.from('<p>response</p>').toString('base64'),statusCode:200,mimeType:'text/html',url:'https://example.com/result'}:null);
  assert.equal(result.end.type,'done');assert.equal(result.operations[0].action,'request');assert.equal(result.operations[0].payload.method,'PUT');assert.equal(result.operations[1].payload.html,'<p>response</p>');assert.equal(result.operations[1].payload.baseURL,'https://example.com/result');
});

test('UITable selectable rows and tappable cells run callbacks and reload changed rows',async()=>{
  let tablePayload;
  const result=await run(`const table=new UITable();table.showSeparators=true;const row=new UITableRow();row.dismissOnSelect=false;row.addText('Title','Subtitle').widthWeight=3;row.onSelect=i=>{console.log('selected',i);row.cells[0].title='Changed';table.reload();};const button=row.addButton('Go');button.onTap=()=>console.log('button');table.addRow(row);await table.present(true);`,async(message,emit)=>{
    if(message.action==='table.present'){tablePayload=message.payload;const row=tablePayload.rows[0];emit({type:'select',tableId:tablePayload.tableId,rowId:row.rowId,index:0});await new Promise(resolve=>setTimeout(resolve,15));emit({type:'tap',tableId:tablePayload.tableId,rowId:row.rowId,cellId:row.cells[1].cellId,index:0});await new Promise(resolve=>setTimeout(resolve,15));}
  });
  assert.equal(result.end.type,'done');assert.equal(tablePayload.rows[0].selectable,true);assert.equal(tablePayload.rows[0].cells[1].tappable,true);assert.equal(tablePayload.showSeparators,true);
  assert.deepEqual(result.messages.filter(item=>item.type==='log').map(item=>item.values),[['selected',0],['button']]);assert.equal(result.operations.find(item=>item.action==='table.reload').payload.rows[0].cells[0].title,'Changed');
});

test('UITable asynchronous callbacks finish before runtime completion and failures surface',async()=>{
  const result=await run(`const t=new UITable(),r=new UITableRow();r.addButton('Fail').onTap=async()=>{await new Promise(resolve=>setTimeout(resolve,30));throw new Error('callback failed')};t.addRow(r);await t.present();`,async(message,emit)=>{
    if(message.action==='table.present'){const row=message.payload.rows[0];emit({type:'tap',tableId:message.payload.tableId,rowId:row.rowId,cellId:row.cells[0].cellId,index:0});await new Promise(resolve=>setTimeout(resolve,5));}
  });
  assert.equal(result.end.type,'error');assert.equal(result.end.message,'callback failed');
});

test('shouldAllowRequest can reject or permit navigation through event messages',async()=>{
  const result=await run(`const w=new WebView();w.shouldAllowRequest=r=>!r.url.includes('blocked');await w.loadHTML('<p>test</p>');await w.present();`,async(message,emit)=>{
    if(message.action==='webview.present'){emit({type:'navigation',webviewId:message.payload.webviewId,navigationId:'one',url:'https://example.com/blocked'});emit({type:'navigation',webviewId:message.payload.webviewId,navigationId:'two',url:'https://example.com/open'});await new Promise(resolve=>setTimeout(resolve,10));}
  });
  assert.equal(result.end.type,'done');assert.equal(result.operations[0].payload.interceptNavigation,true);assert.deepEqual(result.operations.filter(item=>item.action==='webview.navigate').map(item=>item.payload.allow),[false,true]);
});

test('CallbackURL encodes queries before fragments and waits for app callback results',async()=>{
  const result=await run(`const c=new CallbackURL('another://x-callback-url/action?existing=1#fragment');c.addParameter('汉字','a & b');console.log(c.getURL());console.log(await c.open());console.log(URLScheme.forRunningScript(),URLScheme.allParameters());`,message=>message.action==='callback.open'?{answer:'done'}:null,{args:{queryParameters:{value:'42'}}});
  assert.equal(result.end.type,'done');const logs=result.messages.filter(item=>item.type==='log');assert.match(logs[0].values[0],/existing=1&%E6%B1%89%E5%AD%97=a%20%26%20b#fragment$/);assert.deepEqual(logs[1].values,[{answer:'done'}]);assert.match(logs[2].values[0],/^scriptable-android:\/\/run\?id=presentation-test/);assert.deepEqual(logs[2].values[1],{value:'42'});
});

test('WidgetDate styles, gradients and per-widget identity are persisted',async()=>{
  const result=await run(`const widget=new ListWidget(),gradient=new LinearGradient();gradient.colors=[Color.blue(),Color.purple()];gradient.locations=[0,1];widget.backgroundGradient=gradient;widget.refreshAfterDate=new Date('2030-01-01T00:00:00Z');const row=widget.addStack();row.addDate(new Date('2026-01-01T12:00:00Z')).applyTimerStyle();Script.setWidget(widget);await widget.presentAccessoryCircular();`,()=>null,{args:{widgetParameter:'city'},config:{runsInWidget:true,widgetId:12,widgetFamily:'small'}});
  assert.equal(result.end.type,'done');const saved=result.operations.find(item=>item.action==='widget.save').payload;assert.equal(saved.targetWidgetId,12);assert.equal(saved.parameter,'city');assert.equal(saved.family,'small');assert.equal(saved.tree.children[0].children[0].type,'date');assert.equal(saved.tree.children[0].children[0].dateStyle,'timer');assert.deepEqual(saved.tree.backgroundGradient.locations,[0,1]);assert.equal(saved.tree.refreshAfterDate,'2030-01-01T00:00:00.000Z');assert.equal(result.messages.at(-2).type,'host');
});

test('Invalid gradient locations and invalid UI types fail explicitly',async()=>{
  const gradient=await run(`const w=new ListWidget(),g=new LinearGradient();g.colors=[Color.red(),Color.blue()];g.locations=[1,0];w.backgroundGradient=g;Script.setWidget(w);`);
  assert.equal(gradient.end.type,'error');assert.match(gradient.end.message,/Gradient locations/);
  const invalid=await run(`new UITable().addRow({});`);assert.equal(invalid.end.type,'error');assert.match(invalid.end.message,/UITableRow/);
});

test('WebView media options are escaped and autoplay is explicit', async()=>{
  const r=await run(`const w=new WebView();await w.loadMedia('https://example.com/a.mp4?x=1&y=2',{title:'<img onerror="x">',autoplay:true,loop:true,muted:true});await w.loadMedia('https://example.com/a.gif');`);
  assert.equal(r.end.type,'done');const [video,gif]=r.operations.map(x=>x.payload);
  assert.equal(video.autoplay,true);assert.match(video.html,/<video[^>]+ controls autoplay loop muted playsinline/);assert.match(video.html,/x=1&amp;y=2/);assert.match(video.html,/&lt;img onerror=&quot;x&quot;&gt;/);assert.equal(gif.autoplay,false);assert.match(gif.html,/<img src="https:\/\/example.com\/a.gif"/);
});
test('Private media path is encoded, restricted and does not expose other file roots',async()=>{
  const r=await run(`const w=new WebView();await w.loadMedia('/documents/мое видео.mp4',{title:'Локально'});try{await w.loadMedia('/documents/../library/private.mp4')}catch(e){console.log(e.message)};try{await w.loadMedia('file:///sdcard/test.mp4')}catch(e){console.log(e.message)};`);
  assert.equal(r.end.type,'done');assert.equal(r.operations.length,1);const p=r.operations[0].payload;assert.equal(p.mode,'media');assert.equal(p.path,'/documents/мое видео.mp4');assert.match(p.html,/https:\/\/scriptable-files.invalid\/documents\/%D0/);assert.match(p.html,/default-src 'none'/);assert.equal(r.messages.filter(m=>m.type==='log').length,2);
});
test('Data media requires MIME type, and media requests retain binary response',async()=>{
  const r=await run(`const w=new WebView();await w.loadMedia(Data.fromString('abc'),{mimeType:'audio/wav'});await w.loadRequest(new Request('https://example.com/vid'));`,m=>m.action==='request'?{body:'YWJj',statusCode:200,mimeType:'video/mp4; charset=binary',url:'https://example.com/vid'}:null);
  assert.equal(r.end.type,'done');assert.match(r.operations[0].payload.html,/data:audio\/wav;base64,YWJj/);assert.match(r.operations[2].payload.html,/data:video\/mp4;base64,YWJj/);
});
test('setCSS and async JS safely pass text and return result',async()=>{
  const r=await run(`const w=new WebView();w.mediaAutoplay=true;await w.loadHTML('<h1>test</h1>');await w.setCSS('body{color:red}');console.log(await w.evaluateAsyncJavaScript('return 42;'));`,m=>m.action==='webview.evaluate'&&m.payload.useCallback?{ok:true,value:42}:true);
  assert.equal(r.end.type,'done');assert.equal(r.operations[0].payload.autoplay,true);assert.match(r.operations[1].payload.javaScript,/textContent="body\{color:red\}"/);assert.equal(r.operations[2].payload.useCallback,true);assert.deepEqual(r.messages.find(x=>x.type==='log').values,[42]);
});

test('Studio loadPage separates CSS and JS, DOM methods and animation are serialized',async()=>{
 const r=await run(`const w=new WebView();await w.loadPage({html:'<h1 id="a">hi</h1>',css:'h1{color:red}',javascript:'document.title="new"',title:'<tag>',autoplay:true});await w.setText('#a','<b>text</b>');await w.setHTML('#a','<b>html</b>');await w.setAttribute('#a','title','a"b');await w.animate('#a',[{opacity:0},{opacity:1}],{duration:120});await w.querySelector('#a');await w.removeCSS();`);
 assert.equal(r.end.type,'done');const p=r.operations.map(x=>x.payload);assert.equal(p[0].autoplay,true);assert.match(p[0].html,/&lt;tag&gt;/);assert.match(p[1].javaScript,/textContent="h1\{color:red\}"/);assert.equal(p[2].javaScript,'document.title="new"');assert.match(p[3].javaScript,/textContent="<b>text<\/b>"/);assert.match(p[4].javaScript,/innerHTML="<b>html<\/b>"/);assert.match(p[5].javaScript,/setAttribute/);assert.match(p[6].javaScript,/\.animate\(/);assert.match(p[7].javaScript,/querySelector/);assert.match(p[8].javaScript,/\.remove\(/);
});
test('Studio media controls await playback and reject unsupported actions before calling host',async()=>{
 const r=await run(`const w=new WebView();console.log(await w.mediaControl('video','play'));try{await w.mediaControl('video','invalid')}catch(e){console.log(e.message)}try{await w.mediaControl('video','seek',Infinity)}catch(e){console.log(e.message)}`,m=>({ok:true,value:{paused:false,currentTime:0}}));
 assert.equal(r.end.type,'done');assert.equal(r.operations.length,1);assert.equal(r.operations[0].payload.useCallback,true);assert.match(r.operations[0].payload.javaScript,/await e.play/);assert.equal(r.messages.filter(x=>x.type==='log').length,3);
});

test('WebView presentFullScreen opens the same loaded view fullscreen and preserves ordinary present',async()=>{
 const r=await run(`const v=new WebView();await v.loadHTML('<h1>Full screen</h1>');await v.presentFullScreen();await v.present();await v.present(true);await v.close();`);
 assert.equal(r.end.type,'done');assert.deepEqual(r.operations.map(x=>x.action),['webview.load','webview.present','webview.present','webview.present','webview.close']);
 assert.deepEqual(r.operations.slice(1,4).map(x=>x.payload.fullscreen),[true,false,true]);
 assert.ok(r.operations.every(x=>x.payload.webviewId===r.operations[0].payload.webviewId));
});
test('presentFullScreen propagates host failure and supports cleanup',async()=>{
 const r=await run(`const v=new WebView();await v.loadHTML('<p>test</p>');try{await v.presentFullScreen()}catch(e){console.log(e.message)}finally{await v.close()}`,m=>{if(m.action==='webview.present')throw new Error('presentation failed');});
 assert.equal(r.end.type,'done');assert.equal(r.operations[1].payload.fullscreen,true);assert.equal(r.operations[2].action,'webview.close');assert.equal(r.messages.find(x=>x.type==='log').values[0],'presentation failed');
});


test('LiveWallpaper preset parameters and confirmation return value',async()=>{
 const r=await run(`console.log(LiveWallpaper.presets().length);console.log(await LiveWallpaper.previewPreset('aurora',{fps:60,speed:2,density:180,color:'#123456',touch:false}));`,()=>false);
 assert.equal(r.end.type,'done');assert.equal(r.operations.length,1);const p=r.operations[0].payload;assert.equal(p.mode,'aurora');assert.equal(p.fps,60);assert.equal(p.speed,2);assert.equal(p.density,180);assert.equal(p.touch,false);assert.equal(p.network,false);assert.equal(p.color,'#123456');assert.deepEqual(r.messages.filter(x=>x.type==='log').map(x=>x.values),[[10],[false]]);
});
test('LiveWallpaper HTML validation and blocked widget requests',async()=>{
 const a=await run(`await LiveWallpaper.previewHTML('<p>ok</p>',{network:true});`);assert.equal(a.end.type,'done');assert.equal(a.operations[0].payload.html,'<p>ok</p>');assert.equal(a.operations[0].payload.network,true);
 for(const code of ["await LiveWallpaper.previewPreset('unknown')","await LiveWallpaper.previewPreset('stars',{fps:17})","await LiveWallpaper.previewHTML('')","await LiveWallpaper.previewPreset('rain',{color:'red'})"]){const r=await run(code);assert.equal(r.end.type,'error');assert.equal(r.operations.length,0);}
 const b=await run(`await LiveWallpaper.previewPreset('snow');`,()=>true,{config:{runsInWidget:true,runsInApp:false}});assert.equal(b.end.type,'error');assert.equal(b.operations.length,0);
});
test('WebView.presentWallpaper sends HTML snapshot through confirmed preview',async()=>{const r=await run(`const v=new WebView();await v.loadHTML('<p>hello</p>');await v.presentWallpaper({fps:20});`,m=>m.action==='webview.evaluate'?'<html><p>hello</p></html>':true);assert.equal(r.end.type,'done');assert.deepEqual(r.operations.map(x=>x.action),['webview.load','webview.evaluate','wallpaper.preview']);assert.equal(r.operations[2].payload.html,'<html><p>hello</p></html>');});

test('LiveWidget validates preset, bounds, and launch payload; not wallpaper',async()=>{const r=await run(`await LiveWidget.showPreset('matrix',{width:240,height:300,fps:60,density:200,color:'#00FF41'});`,()=>true);assert.equal(r.end.type,'done');assert.equal(r.operations.length,1);assert.equal(r.operations[0].action,'livewidget.show');assert.equal(r.operations[0].payload.mode,'matrix');assert.equal(r.operations[0].payload.width,240);assert.equal(r.operations[0].payload.density,180);assert.equal(r.operations[0].payload.fps,60);});
test('LiveWidget prevents launch from standard home widget',async()=>{const r=await run(`await LiveWidget.showPreset('matrix');`,()=>true,{config:{runsInWidget:true,runsInApp:false}});assert.equal(r.end.type,'error');assert.match(r.end.message,/foreground Scriptable/);assert.equal(r.operations.length,0);});
test('LiveWidget permission, status, move, resize, pause, resume and close',async()=>{const r=await run(`await LiveWidget.requestPermission();await LiveWidget.status();await LiveWidget.move(12,34);await LiveWidget.resize(50,300);await LiveWidget.pause();await LiveWidget.resume();await LiveWidget.close();`,()=>true);assert.equal(r.end.type,'done');assert.deepEqual(r.operations.map(x=>x.action),['livewidget.permission','livewidget.status','livewidget.move','livewidget.resize','livewidget.pause','livewidget.resume','livewidget.close']);assert.equal(r.operations[3].payload.width,168);});
test('LiveWidget rejects invalid FPS, unsafe URL, bad color and empty HTML',async()=>{const r=await run(`for(const f of [()=>LiveWidget.showPreset('bad'),()=>LiveWidget.showPreset('matrix',{fps:90}),()=>LiveWidget.showMedia('file:///private/a.gif'),()=>LiveWidget.showPreset('matrix',{color:'bad'}),()=>LiveWidget.showHTML('')]){try{await f();throw Error('unexpected success')}catch(e){if(e.message==='unexpected success')throw e;}}`,()=>true);assert.equal(r.end.type,'done');assert.equal(r.operations.length,0);});
test('LiveWidget renders embedded GIF and video via HTML, not external URLs',async()=>{const r=await run(`await LiveWidget.showMedia('data:image/gif;base64,R0lGODlh');await LiveWidget.showMedia(Data.fromString('media'),{mimeType:'video/mp4'});`,()=>true);assert.equal(r.end.type,'done');assert.match(r.operations[0].payload.html,/<img src="data:image\/gif/);assert.match(r.operations[1].payload.html,/<video src="data:video\/mp4/);assert.match(r.operations[1].payload.html,/autoplay loop muted/);});
test('WebView.presentLiveWidget passes HTML snapshot without native bridge',async()=>{const r=await run(`const v=new WebView();await v.loadHTML('<b>test</b>');await v.presentLiveWidget({width:200});`,m=>m.action==='webview.evaluate'?'<html><b>test</b></html>':true);assert.equal(r.end.type,'done');assert.deepEqual(r.operations.map(x=>x.action),['webview.load','webview.evaluate','livewidget.show']);assert.equal(r.operations[2].payload.html,'<html><b>test</b></html>');});
test('LiveWidget host errors and cancellation surface correctly',async()=>{const fail=await run(`await LiveWidget.showPreset('matrix');`,()=>{throw Error('permission required')});assert.equal(fail.end.type,'error');assert.match(fail.end.message,/permission required/);const cancel=await run(`console.log(await LiveWidget.showPreset('matrix'));`,()=>false);assert.equal(cancel.end.type,'done');assert.equal(cancel.messages.find(x=>x.type==='log').values[0],false);});

test('LiveWidget accepts HTML larger than the old 1 MiB quota',async()=>{const r=await run(`await LiveWidget.showHTML('<p>'+ 'a'.repeat(1048577)+'</p>');`,()=>true);assert.equal(r.end.type,'done');assert.ok(r.operations[0].payload.html.length>1048576);});
