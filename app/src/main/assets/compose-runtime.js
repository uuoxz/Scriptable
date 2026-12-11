(() => {
  const emit = (type, data={}) => Android.composeEvent(JSON.stringify({type,...data}));
  window.composeRun = async script => {
    if(ScriptRunner.isRunning()) return;
    try { await ScriptRunner.run(script, {
      onState: (status,message) => emit('state',{status,message}),
      onLog: (level,values) => emit('log',{level,text:(Array.isArray(values)?values:[values]).map(v=>typeof v==='string'?v:JSON.stringify(v)).join(' ')}),
      onWidget: (tree,options) => emit('widget',{tree,family:options.family}),
      onPreview: (value,format,options) => emit('preview',{value,format,fullscreen:options.fullscreen})
    }); } catch(error) { emit('error',{message:String(error.message||error)}); }
  };
  window.composeCall = async (action,payload,token) => {
    try { emit('reply',{token,ok:true,value:await Host.call(action,payload)}); }
    catch(error){emit('reply',{token,ok:false,message:String(error.message||error)});}
  };
  Host.ready.then(()=>Host.call('ui.ready',{})).catch(e=>emit('error',{message:e.message}));
})();
