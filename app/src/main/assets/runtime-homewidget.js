/* Android AppWidget: adaptive, bounded, pre-rendered loops. No overlay or wallpaper. */
(() => {
  'use strict';
  const names = Object.freeze(['matrix','stars','snow','rain','particles','waves','aurora','orbit','fireflies']);
  const profiles = Object.freeze({auto:7680,original:2147483647,low:144,sd:480,hd:720,fhd:1080,qhd:1440,'2k':2048,'4k':3840,'8k':7680});
  const FALLBACK_BUDGET=6*1024*1024;
  // Leave space in Android Binder for the RemoteViews hierarchy.
  const frameCount=(requested,budget)=>Math.min(requested,Math.max(2,Math.floor(budget/32768)),256); // RemoteViews action overhead safety ceiling, not an input quota.
  const integer = (n,min,max,label) => {if(!Number.isInteger(n)||n<min||n>max)throw new RangeError(`${label}: ${min}–${max}`);return n;};
  function quality(v='auto') {if(typeof v!=='string'||!Object.prototype.hasOwnProperty.call(profiles,v.toLowerCase()))throw new TypeError('Unknown quality profile');return v.toLowerCase();}
  function rate(v=30){if(v==='auto'||v==='max'||v===0)return 0;if(!Number.isSafeInteger(v)||v<1)throw new RangeError('FPS must be auto, max, 0 or an integer >= 1');return v;}
  function options(o={}) {
    if (!o||typeof o!=='object')throw new TypeError('Expected animation options');
    const speed=Number(o.speed??1);if(!Number.isFinite(speed)||speed<=0)throw new RangeError('Speed must be positive and finite');
    if(o.loop!==undefined&&typeof o.loop!=='boolean')throw new TypeError('loop must be boolean');
    if(o.loop===false)throw new RangeError('One-shot playback is not supported by standard Android widgets');
    const color=o.color??'#00FF41',background=o.background??'#000000';
    const validColor=c=>typeof c==='string'&&/^#(?:[0-9a-f]{6}|[0-9a-f]{8})$/i.test(c);
    if(!validColor(color)||!validColor(background))throw new TypeError('Expected #RRGGBB or #AARRGGBB color');
    const palette=o.palette??null, backgroundGradient=o.backgroundGradient??null;
    for(const colors of [palette,backgroundGradient])if(colors!==null&&(!Array.isArray(colors)||colors.length<2||!colors.every(validColor)))throw new TypeError('Expected an array of at least two colors');
    if(o.rainbow!==undefined&&typeof o.rainbow!=='boolean')throw new TypeError('rainbow must be boolean');
    const format=o.format??'auto';if(!['auto','rgb565','argb8888'].includes(format))throw new TypeError('Unknown bitmap format');
    const fit=o.fit??'cover';if(!['cover','contain','stretch'].includes(fit))throw new TypeError('Unknown frame fit');
    return {fps:rate(o.fps),frames:integer(o.frames??48,2,2147483647,'Frames'),speed,color,background,density:integer(o.density??100,1,2147483647,'Density'),quality:quality(o.quality),format,fit,loop:true,palette,backgroundGradient,rainbow:o.rainbow===true};
  }
  function deviceBudget() {
    const d=self.__runtime.context.device||{}, scale=d.screenScale||1;
    const pixels=(d.screenSize?.width||0)*(d.screenSize?.height||0)*scale*scale;
    return Number.isFinite(pixels)&&pixels>0?Math.max(480,Math.floor(pixels*4)):FALLBACK_BUDGET;
  }
  function hasAlpha(p){return [p.color,p.background,...(p.palette||[]),...(p.backgroundGradient||[])].some(c=>c.length===9&&c.slice(1,3).toLowerCase()!=='ff');}
  function plan(o={}) {
    const p=options(o),width=integer(o.width??320,1,2147483647,'Width'),height=integer(o.height??320,1,2147483647,'Height');
    const hz=Number(o.displayHz??60);if(!Number.isFinite(hz)||hz<2||hz>1000)throw new RangeError('Invalid display refresh rate');
    const available=deviceBudget();
    const budget=o.budgetBytes==null||o.budgetBytes===0?available:Math.min(available,integer(o.budgetBytes,8,Number.MAX_SAFE_INTEGER,'Budget'));
    const requestedFrames=p.frames;
    const bpp=p.format==='rgb565'||(p.format==='auto'&&o.mode==='matrix'&&!hasAlpha(p))?2:4;
    const target=Math.min(p.fps||hz,hz), baseInterval=Math.max(1,Math.ceil(1000/target));
    const timed=o.mode==='matrix'||o.mode==='frames';
    const scaled=Math.max(2,Math.min(2147483647,Math.round(requestedFrames/p.speed)));
    const desired=o.mode==='matrix'?scaled:o.mode==='frames'?Math.min(requestedFrames,scaled):requestedFrames;
    p.frames=frameCount(desired,budget);
    const duration=baseInterval*requestedFrames/(timed?p.speed:1);
    const intervalMs=Math.min(2147483647,Math.max(Math.ceil(1000/hz),Math.ceil(duration/p.frames)));
    const scale=Math.min(1,profiles[p.quality]/Math.max(width,height),Math.sqrt(budget/(bpp*p.frames*width*height)));
    let w=Math.max(1,Math.floor(width*scale)),h=Math.max(1,Math.floor(height*scale));
    const bytes=()=>Math.ceil(w*bpp/4)*4*h*p.frames;
    while(bytes()>budget){if(w>=h&&w>1)w--;else if(h>1)h--;else break;}
    return {requestedQuality:p.quality,requestedFps:p.fps||'auto',displayHz:hz,intervalMs,scheduledFps:1000/intervalMs,width:w,height:h,frames:p.frames,requestedFrames,bitmapBytes:bytes(),budgetBytes:budget,loopSeconds:p.frames*intervalMs/1000,downscaled:w<width||h<height||p.frames<desired,desiredFrames:desired,requestedSpeed:p.speed,scheduledSpeed:timed?baseInterval*requestedFrames/(p.frames*intervalMs):null,estimated:true};
  }
  self.ListWidget.prototype.setAnimation=function(name,o={}) {
    if(!names.includes(name))throw new TypeError('Unknown home widget animation');
    const p=options(name==='matrix'?o:{fps:10,frames:24,...o});
    if(name!=='matrix'&&(p.palette||p.rainbow||p.backgroundGradient))throw new TypeError('Custom palettes and gradients are supported by Matrix Rain');
    this.homeAnimation={...p,mode:name};
  };
  self.ListWidget.prototype.setAnimationFrames=function(images,o={}) {
    if(!Array.isArray(images))throw new TypeError('Expected array of Images');integer(images.length,2,2147483647,'Frames');
    const p=options({...o,frames:images.length});
    if(p.palette||p.rainbow)throw new TypeError('Color palettes are supported by Matrix Rain');
    const frames=images.map(image=>{if(!(image instanceof self.Image))throw new TypeError('Each frame must be an Image');const s=image.toJSON();if(!/^data:image\/(png|jpeg|webp);base64,[A-Za-z0-9+/=]+$/i.test(s))throw new TypeError('Use PNG, JPEG or WebP frames');return s;});
    // Preserve original encoded frames. The native renderer samples and scales
    // them for the Android launcher; no application encoded-byte quota.
    this.homeAnimation={...p,mode:'frames',images:frames};
  };
  self.ListWidget.prototype.clearAnimation=function(){delete this.homeAnimation;};
  self.ListWidget.prototype.animationInfo=function(){if(!this.homeAnimation)return null;const {images,...info}=this.homeAnimation;return {...info};};
  self.ListWidget.prototype.setAnimationQuality=function(v){if(!this.homeAnimation)throw new Error('Set an animation first');this.homeAnimation.quality=quality(v);};
  self.ListWidget.prototype.setAnimationFPS=function(v){if(!this.homeAnimation)throw new Error('Set an animation first');this.homeAnimation.fps=rate(v);};
  self.Device.displayInfo=()=>JSON.parse(JSON.stringify(self.__runtime.context.device?.displayInfo??{refreshRate:null,modes:[]}));
  self.HomeWidget=Object.freeze({presets:()=>names.slice(),qualityProfiles:()=>({...profiles}),plan,
    status:()=>self.__runtime.observe(self.__runtime.host('widget.status',{})),
    capabilities:()=>({standardWidget:true,overlay:false,wallpaper:false,requiresRoot:false,engine:'ViewFlipper',minFps:1,maxFps:null,automaticFps:true,maxFrames:null,maxRequestedSide:null,oneShot:false,renderActionSafetyCeiling:256,maxBitmapBytes:deviceBudget(),maxFrameData:null,frameTransportTarget:null,adaptiveFrameEncoding:false,adaptiveFrameCount:true,liveHTML:false,videoPlayback:false,animatedImageFrames:true,launcherDependent:true,qualityAdaptive:true})});
})();
