/* Android AppWidget: adaptive, bounded, pre-rendered loops. No overlay or wallpaper. */
(() => {
  'use strict';
  const names = Object.freeze(['matrix','stars','snow','rain','particles','waves','aurora','orbit','fireflies']);
  const profiles = Object.freeze({auto:7680,low:144,sd:480,hd:720,fhd:1080,qhd:1440,'2k':2048,'4k':3840,'8k':7680});
  const MAX_FRAMES=120, MAX_BYTES=6*1024*1024, MAX_DATA=1048576;
  const integer = (n,min,max,label) => {if(!Number.isInteger(n)||n<min||n>max)throw new RangeError(`${label}: ${min}–${max}`);return n;};
  function quality(v='auto') {if(typeof v!=='string'||!Object.prototype.hasOwnProperty.call(profiles,v.toLowerCase()))throw new TypeError('Unknown quality profile');return v.toLowerCase();}
  function rate(v=30){if(v==='auto'||v==='max'||v===0)return 0;if(!Number.isSafeInteger(v)||v<2)throw new RangeError('FPS must be auto, max, 0 or an integer >= 2');return v;}
  function options(o={}) {
    if (!o||typeof o!=='object')throw new TypeError('Expected animation options');
    const speed=Number(o.speed??1);if(!Number.isFinite(speed)||speed<.5||speed>2)throw new RangeError('Speed: 0.5–2');
    const color=o.color??'#00FF41',background=o.background??'#000000';
    for(const c of [color,background])if(typeof c!=='string'||!/^#[0-9a-f]{6}$/i.test(c))throw new TypeError('Expected #RRGGBB color');
    const format=o.format??'auto';if(!['auto','rgb565','argb8888'].includes(format))throw new TypeError('Unknown bitmap format');
    const fit=o.fit??'cover';if(!['cover','contain','stretch'].includes(fit))throw new TypeError('Unknown frame fit');
    return {fps:rate(o.fps),frames:integer(o.frames??48,2,MAX_FRAMES,'Frames'),speed,color,background,density:integer(o.density??100,20,180,'Density'),quality:quality(o.quality),format,fit};
  }
  function plan(o={}) {
    const p=options(o),width=integer(o.width??320,1,7680,'Width'),height=integer(o.height??320,1,7680,'Height');
    const hz=Number(o.displayHz??60);if(!Number.isFinite(hz)||hz<2||hz>1000)throw new RangeError('Invalid display refresh rate');
    const budget=integer(o.budgetBytes??MAX_BYTES,4*p.frames,MAX_BYTES,'Budget');
    const bpp=p.format==='rgb565'||(p.format==='auto'&&o.mode==='matrix')?2:4;
    const target=Math.min(p.fps||hz,hz);const intervalMs=Math.max(1,Math.ceil(1000/target));
    const scale=Math.min(1,profiles[p.quality]/Math.max(width,height),Math.sqrt(budget/(bpp*p.frames*width*height)));
    let w=Math.max(1,Math.floor(width*scale)),h=Math.max(1,Math.floor(height*scale));
    const bytes=()=>Math.ceil(w*bpp/4)*4*h*p.frames;
    while(bytes()>budget){if(w>=h&&w>1)w--;else if(h>1)h--;else break;}
    return {requestedQuality:p.quality,requestedFps:p.fps||'auto',displayHz:hz,intervalMs,scheduledFps:1000/intervalMs,width:w,height:h,frames:p.frames,bitmapBytes:bytes(),budgetBytes:budget,loopSeconds:p.frames*intervalMs/1000,downscaled:w<width||h<height,estimated:true};
  }
  self.ListWidget.prototype.setAnimation=function(name,o={}) {
    if(!names.includes(name))throw new TypeError('Unknown home widget animation');
    this.homeAnimation={...options(name==='matrix'?o:{fps:10,frames:24,...o}),mode:name};
  };
  self.ListWidget.prototype.setAnimationFrames=function(images,o={}) {
    if(!Array.isArray(images))throw new TypeError('Expected array of Images');integer(images.length,2,MAX_FRAMES,'Frames');
    const frames=images.map(image=>{if(!(image instanceof self.Image))throw new TypeError('Each frame must be an Image');const s=image.toJSON();if(!/^data:image\/(png|jpeg|webp);base64,[A-Za-z0-9+/=]+$/i.test(s))throw new TypeError('Use PNG, JPEG or WebP frames');return s;});
    if(frames.reduce((n,s)=>n+s.length,0)>MAX_DATA)throw new RangeError('Frame data exceeds 1 MiB; downsample the images');
    this.homeAnimation={...options({...o,frames:images.length}),mode:'frames',images:frames};
  };
  self.ListWidget.prototype.clearAnimation=function(){delete this.homeAnimation;};
  self.ListWidget.prototype.animationInfo=function(){if(!this.homeAnimation)return null;const {images,...info}=this.homeAnimation;return {...info};};
  self.ListWidget.prototype.setAnimationQuality=function(v){if(!this.homeAnimation)throw new Error('Set an animation first');this.homeAnimation.quality=quality(v);};
  self.ListWidget.prototype.setAnimationFPS=function(v){if(!this.homeAnimation)throw new Error('Set an animation first');this.homeAnimation.fps=rate(v);};
  self.Device.displayInfo=()=>JSON.parse(JSON.stringify(self.__runtime.context.device?.displayInfo??{refreshRate:null,modes:[]}));
  self.HomeWidget=Object.freeze({presets:()=>names.slice(),qualityProfiles:()=>({...profiles}),plan,
    capabilities:()=>({standardWidget:true,overlay:false,wallpaper:false,requiresRoot:false,engine:'ViewFlipper',minFps:2,maxFps:null,automaticFps:true,maxFrames:MAX_FRAMES,maxRequestedSide:7680,maxBitmapBytes:MAX_BYTES,maxFrameData:MAX_DATA,liveHTML:false,videoPlayback:false,animatedImageFrames:true,launcherDependent:true,qualityAdaptive:true})});
})();
