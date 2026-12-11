/* Android-only floating widget API. No background script may launch it. */
(() => {
  'use strict';
  const R=self.__runtime, names=['matrix','stars','snow','rain','particles','waves','aurora','orbit','clock','fireflies'];
  const clamp=(n,lo,hi)=>{n=Number(n);if(!Number.isFinite(n))throw new TypeError('Expected finite number');return Math.round(Math.max(lo,Math.min(hi,n)));};
  const call=(action,payload={})=>{if(!self.config.runsInApp||self.config.runsInWidget)throw new Error('LiveWidget requires foreground Scriptable');return R.host('livewidget.'+action,payload);};
  const track=fn=>(...a)=>R.observe(Promise.resolve().then(()=>fn(...a)));
  function opts(o={}){if(!o||typeof o!=='object')throw new TypeError('Expected options');const fps=Number(o.fps??30), speed=Number(o.speed??1);if(![15,20,30,60].includes(fps)||!Number.isFinite(speed))throw new TypeError('Invalid FPS or speed');const r={width:clamp(o.width??240,168,1600),height:clamp(o.height??240,136,1600),x:clamp(o.x??16,0,1600),y:clamp(o.y??100,0,1600),fps,speed:Math.max(.25,Math.min(3,speed)),density:clamp(o.density??100,10,180),touch:o.touch!==false,title:String(o.title??'Live Widget').slice(0,40)};for(const k of ['color','background']){r[k]=o[k]??(k==='color'?'#00ff41':'#000000');if(typeof r[k]!=='string'||!/^#[0-9a-f]{6}$/i.test(r[k]))throw new TypeError('Expected #RRGGBB');}return r;}
  function htmlPage(html,o={}){if(typeof html!=='string'||!html.trim()||new TextEncoder().encode(html).length>1048576)throw new TypeError('HTML must be nonempty and at most 1 MiB');return call('show',{...opts(o),mode:'html',html});}
  function mediaPage(source,o={}){if(source instanceof self.Data){if(!/^(image|video|audio)\/[a-z0-9.+-]+$/i.test(o.mimeType||''))throw new TypeError('Set mimeType for Data');source=`data:${o.mimeType};base64,${source.toBase64String()}`;}if(typeof source!=='string'||!/^data:(image|video|audio)\/[a-z0-9.+-]+;base64,[a-z0-9+/=\s]+$/i.test(source))throw new TypeError('Use a media data URI or Data; network and local file URLs are disabled');const kind=source.split(':')[1].split('/')[0].toLowerCase(),src=source.replace(/\s/g,'');const tag=kind==='image'?`<img src="${src}">`:`<${kind} src="${src}" autoplay loop muted playsinline controls></${kind}>`;return htmlPage(`<meta name="viewport" content="width=device-width,initial-scale=1"><style>html,body{margin:0;background:#000;width:100%;height:100%;display:grid;place-items:center}img,video{width:100%;height:100%;object-fit:contain}audio{width:100%}</style>${tag}`,o);}
  self.LiveWidget=Object.freeze({
    presets:()=>names.slice(),capabilities:()=>({overlay:true,standardWidget:false,homeOnly:false,network:false,maxHtmlBytes:1048576,fps:[15,20,30,60],instances:1,requiresConfirmation:true}),
    requestPermission:track(()=>call('permission')),status:track(()=>call('status')),
    showPreset:track((name,o={})=>{if(!names.includes(name))throw new TypeError('Unknown preset');return call('show',{...opts(o),mode:name});}),
    showHTML:track(htmlPage),showFile:track((path,o={})=>htmlPage(self.FileManager.local().readString(path),o)),
    showMedia:track(mediaPage),close:track(()=>call('close')),pause:track(()=>call('pause')),resume:track(()=>call('resume')),
    resize:track((width,height)=>call('resize',{width:clamp(width,168,1600),height:clamp(height,136,1600)})),
    move:track((x,y)=>call('move',{x:clamp(x,0,1600),y:clamp(y,0,1600)}))
  });
  if(self.WebView)self.WebView.prototype.presentLiveWidget=function(o={}){return R.observe((async()=>self.LiveWidget.showHTML(await this.getHTML(),o))());};
})();
