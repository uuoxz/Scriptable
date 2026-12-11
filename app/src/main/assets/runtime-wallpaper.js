/* UUOXZ Android extensions, not original iOS Scriptable APIs. */
(() => {
  'use strict';
  const R=self.__runtime;
  const presets=['matrix','stars','snow','rain','particles','waves','aurora','orbit','clock','fireflies'];
  const clamp=(n,min,max,name)=>{n=Number(n);if(!Number.isFinite(n))throw new TypeError(name+' must be finite');return Math.min(max,Math.max(min,n));};
  function options(o={}){
    if(!o||typeof o!=='object')throw new TypeError('Expected options');
    const result={fps:Number(o.fps??30),speed:clamp(o.speed??1,.25,3,'speed'),density:Math.round(clamp(o.density??100,10,180,'density')),touch:o.touch!==false,network:o.network===true};
    if(![15,20,30,60].includes(result.fps))throw new TypeError('fps must be 15, 20, 30 or 60');
    for(const key of ['color','background'])if(o[key]!=null){if(typeof o[key]!=='string'||!/^#[a-f0-9]{6}$/i.test(o[key]))throw new TypeError(key+' must be #RRGGBB');result[key]=o[key];}
    return result;
  }
  function present(payload){if(!self.config.runsInApp||self.config.runsInWidget)throw new Error('Wallpaper preview requires foreground Scriptable');return R.host('wallpaper.preview',payload);}
  function checkHTML(html){if(typeof html!=='string'||!html.trim()||new TextEncoder().encode(html).length>1048576)throw new TypeError('HTML must be nonempty and at most 1 MiB');return html;}
  const tracked=fn=>(...args)=>R.observe(Promise.resolve().then(()=>fn(...args)));
  self.LiveWallpaper=Object.freeze({
    presets:()=>presets.slice(),
    previewPreset:tracked((name,o={})=>{if(!presets.includes(name))throw new TypeError('Unknown wallpaper preset');return present({...options(o),mode:name});}),
    previewHTML:tracked((html,o={})=>present({...options(o),mode:'html',html:checkHTML(html)})),
    previewFile:tracked((path,o={})=>present({...options(o),mode:'html',html:checkHTML(self.FileManager.local().readString(path))})),
    capabilities:()=>({presets:presets.slice(),fps:[15,20,30,60],htmlExperimental:true,videoPicker:true,gifPicker:true,requiresConfirmation:true,animatedWidgets:false})
  });
  if(self.WebView)self.WebView.prototype.presentWallpaper=function(o={}){return R.observe((async()=>self.LiveWallpaper.previewHTML(await this.getHTML(),o))());};
})();
