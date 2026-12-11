package dev.scriptable.android;

import android.app.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import org.json.JSONObject;
import java.util.Random;

/** One explicitly launched floating widget. No boot restart, no WebView native bridge. */
public final class LiveWidgetService extends Service {
    static final String STOP="dev.scriptable.android.LIVE_WIDGET_STOP";
    static JSONObject staged;
    static LiveWidgetService active;
    private WindowManager wm;
    private LinearLayout root;
    private WindowManager.LayoutParams lp;
    private WebView web;
    private Scene scene;
    private boolean paused, registered;
    private int accent=0xffd0bcff, surface=0xff292630;
    private final BroadcastReceiver screen=new BroadcastReceiver(){@Override public void onReceive(Context c,Intent i){stopSelf();}};
    static boolean launch(Activity a, JSONObject data) throws Exception {
        if(!Settings.canDrawOverlays(a))throw new Exception("Разрешите отображение поверх приложений и повторите запуск / Grant overlay permission and retry");
        validate(data); staged=new JSONObject(data.toString());
        try {a.startForegroundService(new Intent(a,LiveWidgetService.class));}catch(Exception e){staged=null;throw e;}return true;
    }
    static void validate(JSONObject d) throws Exception {
        String mode=d.getString("mode");
        if(!WallpaperScenes.valid(mode)&&!"html".equals(mode))throw new Exception("Unknown widget preset");
        if("html".equals(mode)){String html=d.getString("html");if(html.trim().isEmpty()||html.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>1024*1024)throw new Exception("HTML must be 1 MiB or less");}
        for(String k:new String[]{"color","background"})if(!d.optString(k,k.equals("color")?"#00ff41":"#000000").matches("#[0-9a-fA-F]{6}"))throw new Exception("Invalid color");
    }
    static JSONObject status(Context c)throws Exception{return new JSONObject().put("permission",Settings.canDrawOverlays(c)).put("running",active!=null&&active.root!=null).put("paused",active!=null&&active.paused);}
    @Override public IBinder onBind(Intent i){return null;}
    @Override public void onCreate(){super.onCreate();active=this;wm=(WindowManager)getSystemService(WINDOW_SERVICE);IntentFilter f=new IntentFilter(Intent.ACTION_SCREEN_OFF);if(Build.VERSION.SDK_INT>=33)registerReceiver(screen,f,Context.RECEIVER_NOT_EXPORTED);else registerReceiver(screen,f);registered=true;}
    @Override public int onStartCommand(Intent i,int flags,int id){
        if(i!=null&&STOP.equals(i.getAction())){stopSelf();return START_NOT_STICKY;}
        try{
            NotificationManager n=getSystemService(NotificationManager.class);n.createNotificationChannel(new NotificationChannel("live_widget","Live Widget Studio",NotificationManager.IMPORTANCE_LOW));
            PendingIntent stop=PendingIntent.getService(this,0,new Intent(this,LiveWidgetService.class).setAction(STOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
            PendingIntent open=PendingIntent.getActivity(this,1,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
            Notification notification=new Notification.Builder(this,"live_widget").setSmallIcon(android.R.drawable.ic_menu_view).setContentTitle("Scriptable · Live Widget").setContentText("Плавающий виджет / Floating widget").setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(null,"Закрыть / Close",stop).build()).build();
            if(Build.VERSION.SDK_INT>=34)startForeground(1414,notification,android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);else startForeground(1414,notification);
            JSONObject d=staged;staged=null;if(d==null||!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;} show(d);
        }catch(Exception e){android.util.Log.e("LiveWidget","Could not display widget",e);Toast.makeText(this,"Live Widget: "+e.getMessage(),Toast.LENGTH_LONG).show();stopSelf();}
        return START_NOT_STICKY;
    }
    private int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private int bound(int n,int lo,int hi){return Math.max(lo,Math.min(hi,n));}
    private Rect screenBounds(){if(Build.VERSION.SDK_INT>=30){WindowMetrics m=wm.getCurrentWindowMetrics();Rect r=new Rect(m.getBounds());android.graphics.Insets in=m.getWindowInsets().getInsetsIgnoringVisibility(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());r.inset(in.left,in.top,in.right,in.bottom);return r;}android.util.DisplayMetrics dm=new android.util.DisplayMetrics();wm.getDefaultDisplay().getMetrics(dm);return new Rect(0,0,dm.widthPixels,dm.heightPixels);}
    private GradientDrawable shape(int color,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));return g;}
    private TextView control(String label,String desc){TextView t=new TextView(this);t.setText(label);t.setContentDescription(desc);t.setTextColor(accent);t.setTextSize(18);t.setGravity(Gravity.CENTER);t.setBackground(shape(surface,12));t.setPadding(dp(4),0,dp(4),0);return t;}
    private void show(JSONObject d)throws Exception{
        validate(d);remove();paused=false;
        if(Build.VERSION.SDK_INT>=31){accent=getColor(android.R.color.system_accent1_200);surface=getColor(android.R.color.system_neutral1_800);}
        root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackground(shape(surface,22));root.setClipToOutline(true);root.setPadding(dp(2),dp(2),dp(2),dp(2));
        LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(8),0,dp(2),0);
        TextView grip=control("⠿  "+d.optString("title","Live Widget").substring(0,Math.min(40,d.optString("title","Live Widget").length())),"Переместить / Move");grip.setTextSize(13);grip.setGravity(Gravity.CENTER_VERTICAL);grip.setSingleLine(true);bar.addView(grip,new LinearLayout.LayoutParams(0,dp(40),1));
        TextView pause=control("Ⅱ","Пауза / Pause");bar.addView(pause,new LinearLayout.LayoutParams(dp(40),dp(40)));pause.setOnClickListener(v->{setPaused(!paused);pause.setText(paused?"▶":"Ⅱ");});
        TextView close=control("×","Закрыть / Close");bar.addView(close,new LinearLayout.LayoutParams(dp(40),dp(40)));close.setOnClickListener(v->stopSelf());root.addView(bar);
        if("html".equals(d.getString("mode"))){
            web=new WebView(this);web.setBackgroundColor(Color.BLACK);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setAllowFileAccessFromFileURLs(false);s.setAllowUniversalAccessFromFileURLs(false);s.setBlockNetworkLoads(true);s.setDomStorageEnabled(false);s.setMediaPlaybackRequiresUserGesture(false);s.setSupportMultipleWindows(false);
            web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}@Override public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail detail){stopSelf();return true;}});
            root.addView(web,new LinearLayout.LayoutParams(-1,0,1));String html=d.getString("html");String policy="<meta http-equiv=\"Content-Security-Policy\" content=\"default-src 'none'; script-src 'unsafe-inline' 'unsafe-eval' blob:; style-src 'unsafe-inline'; img-src data: blob:; media-src data: blob:; font-src data:; connect-src 'none'; object-src 'none'; frame-src 'none'; base-uri 'none'; form-action 'none'\">";
            java.util.regex.Matcher head=java.util.regex.Pattern.compile("(?i)<head(?:\\s[^>]*)?>").matcher(html);if(head.find())html=html.substring(0,head.end())+policy+html.substring(head.end());else html=policy+html;
            web.loadDataWithBaseURL(null,html,"text/html","UTF-8",null);
        }else{scene=new Scene(d);root.addView(scene,new LinearLayout.LayoutParams(-1,0,1));}
        TextView resize=control("↘","Изменить размер / Resize");resize.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);root.addView(resize,new LinearLayout.LayoutParams(-1,dp(30)));
        lp=new WindowManager.LayoutParams(dp(d.optInt("width",240)),dp(d.optInt("height",240)),WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);lp.gravity=Gravity.TOP|Gravity.LEFT;lp.x=dp(d.optInt("x",16));lp.y=dp(d.optInt("y",100));clamp();wm.addView(root,lp);
        drag(grip,false);drag(resize,true);
    }
    private void clamp(){Rect r=screenBounds();lp.width=bound(lp.width,dp(168),Math.max(dp(168),r.width()));lp.height=bound(lp.height,dp(136),Math.max(dp(136),r.height()));lp.x=bound(lp.x,0,Math.max(0,r.width()-lp.width));lp.y=bound(lp.y,0,Math.max(0,r.height()-lp.height));}
    private void update(){if(root!=null&&lp!=null){clamp();try{wm.updateViewLayout(root,lp);}catch(Exception e){stopSelf();}}}
    private void drag(View v,boolean resize){v.setOnTouchListener(new View.OnTouchListener(){float x,y;int a,b;public boolean onTouch(View view,android.view.MotionEvent e){switch(e.getActionMasked()){case MotionEvent.ACTION_DOWN:x=e.getRawX();y=e.getRawY();a=resize?lp.width:lp.x;b=resize?lp.height:lp.y;return true;case MotionEvent.ACTION_MOVE:if(resize){lp.width=a+(int)(e.getRawX()-x);lp.height=b+(int)(e.getRawY()-y);}else{lp.x=a+(int)(e.getRawX()-x);lp.y=b+(int)(e.getRawY()-y);}update();return true;case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:return true;default:return false;}}});}
    void setPaused(boolean value){paused=value;if(scene!=null)scene.invalidate();if(web!=null){if(value){web.onPause();web.evaluateJavascript("document.querySelectorAll('video,audio').forEach(v=>v.pause());document.documentElement.style.visibility='hidden'",null);}else{web.onResume();web.evaluateJavascript("document.documentElement.style.visibility='visible'",null);}}}
    // Pause on HTML hides content and pauses media; arbitrary JS may still execute.
    void geometry(JSONObject d,boolean resize){if(lp==null)return;if(resize){lp.width=dp(d.optInt("width",240));lp.height=dp(d.optInt("height",240));}else{lp.x=dp(d.optInt("x",16));lp.y=dp(d.optInt("y",100));}update();}
    @Override public void onConfigurationChanged(Configuration c){super.onConfigurationChanged(c);update();}
    private void remove(){if(root!=null){try{wm.removeView(root);}catch(Exception ignored){}root=null;}if(web!=null){web.stopLoading();web.destroy();web=null;}scene=null;lp=null;}
    @Override public void onDestroy(){remove();staged=null;if(registered)unregisterReceiver(screen);if(active==this)active=null;stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
    private final class Scene extends View {
        final String mode;final int color,bg,fps,density;final float speed;final boolean touch;final WallpaperScenes scenes=new WallpaperScenes();final MatrixRain rain=new MatrixRain(new Random());final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);long last;int cell;
        Scene(JSONObject d)throws Exception{super(LiveWidgetService.this);mode=d.getString("mode");color=Color.parseColor(d.optString("color","#00ff41"));bg=Color.parseColor(d.optString("background","#000000"));fps=bound(d.optInt("fps",30),15,60);density=bound(d.optInt("density",100),10,180);speed=(float)Math.max(.25,Math.min(3,d.optDouble("speed",1)));touch=d.optBoolean("touch",true);scenes.configure(color,bg,density,speed);p.setTypeface(Typeface.MONOSPACE);}
        @Override protected void onSizeChanged(int w,int h,int ow,int oh){cell=Math.max(dp(9),Math.round(dp(15)*100f/density));rain.resize(Math.max(1,w/cell),Math.max(1,h/cell));p.setTextSize(cell);}
        @Override protected void onDraw(Canvas c){super.onDraw(c);long now=SystemClock.uptimeMillis();float dt=last==0?0:Math.min(.1f,(now-last)/1000f);last=now;if("matrix".equals(mode)){if(!paused)rain.step(dt*speed);c.drawColor(bg);for(int x=0;x<rain.heads.length;x++)for(int j=0;j<rain.lengths[x];j++){p.setColor(j==0?0xffd5ffdd:color);p.setAlpha(j==0?255:Math.max(14,255-j*255/rain.lengths[x]));c.drawText(rain.glyphs[x],j,1,x*cell,(rain.heads[x]-j)*cell,p);}}else scenes.draw(c,mode,getWidth(),getHeight(),paused?0:dt);if(!paused&&isShown())postInvalidateDelayed(1000/fps);}
        @Override public boolean onTouchEvent(MotionEvent e){if(!touch)return false;scenes.touch(e.getX()/Math.max(1,getWidth()),e.getY()/Math.max(1,getHeight()));return true;}
    }
}
