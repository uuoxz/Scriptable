package dev.scriptable.android;

import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Movie;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.service.wallpaper.WallpaperService;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.View;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.ByteArrayInputStream;
import java.util.Random;

/** Native Matrix and video renderers; experimental software-rendered HTML wallpaper. */
public final class StudioWallpaperService extends WallpaperService {
    @Override public Engine onCreateEngine(){return new StudioEngine();}
    private final class StudioEngine extends Engine implements SharedPreferences.OnSharedPreferenceChangeListener {
        private final Handler handler=new Handler(Looper.getMainLooper());
        private final MatrixRain rain=new MatrixRain(new Random());
        private final WallpaperScenes scenes=new WallpaperScenes();
        private int accent=0xff00ff41,background=0xff000000;private float speed=1;
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Runnable frame=this::drawFrame;
        private SharedPreferences prefs;
        private boolean visible, surfaceReady, dead, videoReady;
        private int width,height,fps=30,webWidth,webHeight;
        private float glyphSize;
        private long lastFrame;
        private String mode="matrix";
        private WebView web;
        private MediaPlayer player;
        private Movie gif;
        private long gifStarted;
        private int generation;
        @Override public void onCreate(SurfaceHolder holder){
            super.onCreate(holder);prefs=LiveWallpaperStudio.prefs(StudioWallpaperService.this);prefs.registerOnSharedPreferenceChangeListener(this);
            setTouchEventsEnabled(true);setOffsetNotificationsEnabled(true);
            paint.setTypeface(Typeface.MONOSPACE);
        }
        @Override public void onSurfaceChanged(SurfaceHolder h,int format,int w,int he){
            super.onSurfaceChanged(h,format,w,he);width=w;height=he;surfaceReady=w>0&&he>0;reload();
        }
        @Override public void onVisibilityChanged(boolean value){
            visible=value;handler.removeCallbacks(frame);lastFrame=0;
            if(!value){if(web!=null)release();if(player!=null&&videoReady)try{player.pause();}catch(IllegalStateException ignored){}return;}
            if(!surfaceReady||dead)return;
            if("html".equals(mode)&&web==null){reload();return;}
            if(web!=null)web.onResume();
            if(player!=null){if(videoReady)try{player.start();}catch(IllegalStateException ignored){}return;}
            handler.post(frame);
        }
        @Override public void onSurfaceDestroyed(SurfaceHolder holder){surfaceReady=false;release();super.onSurfaceDestroyed(holder);}
        @Override public void onDestroy(){dead=true;release();if(prefs!=null)prefs.unregisterOnSharedPreferenceChangeListener(this);super.onDestroy();}
        @Override public void onSharedPreferenceChanged(SharedPreferences p,String key){if("revision".equals(key))handler.post(()->{if(surfaceReady&&!dead)reload();});}
        private void release(){handler.removeCallbacks(frame);lastFrame=0;videoReady=false;generation++;gif=null;gifStarted=0;
            if(player!=null){MediaPlayer old=player;player=null;old.release();}
            if(web!=null){web.stopLoading();web.destroy();web=null;}
        }
        private void reload(){
            release();if(!surfaceReady||dead)return;
            mode=prefs.getString("mode","matrix");fps=prefs.getInt("fps",30);if(fps!=15&&fps!=20&&fps!=30&&fps!=60)fps=30;
            accent=prefs.getInt("color",0xff00ff41);background=prefs.getInt("background",0xff000000);speed=prefs.getFloat("speed",1);setTouchEventsEnabled(prefs.getBoolean("touch",true));
            scenes.configure(accent,prefs.getInt("background",0xff071018),prefs.getInt("density",100),speed);
            glyphSize=Math.max(16f,width/52f);paint.setTextSize(glyphSize);rain.resize((int)Math.ceil(width/glyphSize),(int)Math.ceil(height/glyphSize));
            try{if("html".equals(mode)){if(visible)initWeb();}else if("video".equals(mode)){initVideo();return;}else if("gif".equals(mode)){initGif();}}
            catch(Exception failure){release();mode="matrix";}
            if(visible)handler.post(frame);
        }
        private void initWeb(){
            boolean network=prefs.getBoolean("network",false);
            web=new WebView(StudioWallpaperService.this);web.setBackgroundColor(Color.BLACK);
            android.webkit.CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
            web.setLayerType(View.LAYER_TYPE_SOFTWARE,null);
            WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(false);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setAllowFileAccessFromFileURLs(false);s.setAllowUniversalAccessFromFileURLs(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setBlockNetworkLoads(!network);s.setMediaPlaybackRequiresUserGesture(true);s.setSupportMultipleWindows(false);
            web.setWebViewClient(new WebViewClient(){
                @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}
                @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){String scheme=r.getUrl().getScheme();if("data".equals(scheme)||"blob".equals(scheme)||(network&&"https".equals(scheme)))return null;return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));}
                @Override public boolean onRenderProcessGone(WebView v,android.webkit.RenderProcessGoneDetail detail){if(web==v){release();mode="matrix";if(visible&&surfaceReady)handler.post(frame);}return true;}
            });
            // No native JS interface, permission grants, file access, or navigation to external apps.
            float scale=Math.min(1f,Math.min(1080f/width,1920f/height));webWidth=Math.max(1,Math.round(width*scale));webHeight=Math.max(1,Math.round(height*scale));
            web.measure(View.MeasureSpec.makeMeasureSpec(webWidth,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(webHeight,View.MeasureSpec.EXACTLY));web.layout(0,0,webWidth,webHeight);
            web.loadDataWithBaseURL(null,prefs.getString("html",""),"text/html","UTF-8",null);if(!visible)web.onPause();
        }
        private void initGif(){
            int token=generation;Uri uri=Uri.parse(prefs.getString("video",""));
            new Thread(()->{
                Movie decoded=null;
                try(java.io.InputStream in=getContentResolver().openInputStream(uri)){
                    if(in!=null){byte[] bytes=ScriptRepository.readStream(in,16*1024*1024);
                        if(bytes.length>=10&&bytes[0]=='G'&&bytes[1]=='I'&&bytes[2]=='F'){
                            int w=(bytes[6]&255)|((bytes[7]&255)<<8),h=(bytes[8]&255)|((bytes[9]&255)<<8);
                            if(w>0&&h>0&&(long)w*h<=8_000_000)decoded=Movie.decodeByteArray(bytes,0,bytes.length);
                        }}
                }catch(Exception ignored){}
                final Movie result=decoded;
                handler.post(()->{if(dead||token!=generation||!surfaceReady)return;if(result==null){fallback();return;}gif=result;gifStarted=SystemClock.uptimeMillis();});
            },"wallpaper-gif-decode").start();
        }
        private void drawGif(Canvas c,long now){
            int duration=Math.max(1,gif.duration());gif.setTime((int)((now-gifStarted)%duration));
            float scale=Math.max(width/(float)gif.width(),height/(float)gif.height());int save=c.save();c.translate((width-gif.width()*scale)/2,(height-gif.height()*scale)/2);c.scale(scale,scale);gif.draw(c,0,0);c.restoreToCount(save);
        }
        private void initVideo() throws Exception {
            MediaPlayer p=new MediaPlayer();player=p;p.setDataSource(StudioWallpaperService.this,Uri.parse(prefs.getString("video","")));p.setSurface(getSurfaceHolder().getSurface());p.setLooping(true);p.setVolume(0,0);
            p.setOnPreparedListener(m->{if(player!=m||dead||!surfaceReady)return;videoReady=true;try{m.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING);if(visible)m.start();}catch(IllegalStateException e){fallback();}});
            p.setOnErrorListener((m,what,extra)->{if(player==m)fallback();return true;});p.prepareAsync();
        }
        private void fallback(){release();mode="matrix";if(visible&&surfaceReady&&!dead)handler.post(frame);}
        private void drawFrame(){
            if(!visible||!surfaceReady||dead||player!=null)return;long now=SystemClock.uptimeMillis();float dt=lastFrame==0?1f/fps:(now-lastFrame)/1000f;lastFrame=now;
            SurfaceHolder h=getSurfaceHolder();Canvas c=null;boolean failed=false;
            try{c=h.lockCanvas();if(c!=null){c.drawColor(background);if(web!=null){int save=c.save();c.scale(width/(float)webWidth,height/(float)webHeight);web.draw(c);c.restoreToCount(save);}else if(gif!=null){drawGif(c,now);}else if(WallpaperScenes.valid(mode)&&!"matrix".equals(mode)){scenes.draw(c,mode,width,height,dt);}else{rain.step(dt*speed);drawRain(c);}}}
            catch(RuntimeException failure){failed=web!=null||gif!=null;}
            finally{if(c!=null)try{h.unlockCanvasAndPost(c);}catch(RuntimeException ignored){}}
            if(failed){fallback();return;}
            if(visible&&surfaceReady&&!dead)handler.postDelayed(frame,Math.max(1,1000/fps-(SystemClock.uptimeMillis()-now)));
        }
        private void drawRain(Canvas c){
            for(int i=0;i<rain.heads.length;i++){
                int row=(int)Math.floor(rain.heads[i]);int len=rain.lengths[i];
                for(int k=len-1;k>=0;k--){int y=row-k;if(y<0||y>=rain.rows)continue;float fade=1f-k/(float)len;
                    paint.setColor(k==0?0xffd6ffe0:Color.rgb((int)(Color.red(accent)*fade*fade),(int)(Color.green(accent)*fade*fade),(int)(Color.blue(accent)*fade*fade)));
                    c.drawText(rain.glyphs[i],k,1,i*glyphSize,(y+1)*glyphSize,paint);
                }
            }
        }
        @Override public void onOffsetsChanged(float x,float y,float xs,float ys,int xp,int yp){scenes.offset(x);}
        @Override public void onTouchEvent(MotionEvent event){
            if(visible&&width>0&&height>0&&(event.getActionMasked()==MotionEvent.ACTION_DOWN||event.getActionMasked()==MotionEvent.ACTION_MOVE))scenes.touch(event.getX()/width,event.getY()/height);
            if(web!=null&&visible&&width>0&&height>0){MotionEvent copy=MotionEvent.obtain(event);android.graphics.Matrix transform=new android.graphics.Matrix();transform.setScale(webWidth/(float)width,webHeight/(float)height);copy.transform(transform);web.dispatchTouchEvent(copy);copy.recycle();}super.onTouchEvent(event);
        }
    }
}
