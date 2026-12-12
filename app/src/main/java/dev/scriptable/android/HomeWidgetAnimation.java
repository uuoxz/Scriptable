package dev.scriptable.android;

import android.app.PendingIntent;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.util.Base64;
import android.widget.RemoteViews;
import org.json.JSONArray;
import org.json.JSONObject;

/** Frames are sent once in a normal AppWidget update; the launcher's ViewFlipper loops locally. */
final class HomeWidgetAnimation {
    static RemoteViews build(Context context,JSONObject spec,int width,int height,PendingIntent tap, boolean alternate, JSONObject diagnostics) throws Exception {
        FrameRenderer renderer=new FrameRenderer(spec);
        String mode=renderer.mode;
        int count=renderer.requestedCount;double requested=renderer.requestedFps;
        android.util.DisplayMetrics dm=context.getResources().getDisplayMetrics();
        // Use a conservative one-screen bitmap budget, below Android's 1.5-screen cap.
        long screenBudget=Math.max(8L,(long)dm.widthPixels*dm.heightPixels*4);
        Runtime vm=Runtime.getRuntime();
        long freeHeap=vm.maxMemory()-(vm.totalMemory()-vm.freeMemory());
        long budget=Math.min(screenBudget,freeHeap/4);
        if(budget<8)throw new IllegalStateException("Insufficient Android heap for widget frames");
        boolean matrix=mode.equals("matrix");
        double speed=renderer.speed;
        int requestedCount=count;
        int desired=HomeAnimationModel.desiredFrames(count,speed,matrix||mode.equals("frames"));
        if(mode.equals("frames"))desired=Math.min(requestedCount,desired);
        count=HomeAnimationModel.renderFrameCount(desired,budget);
        int bpp=renderer.bpp,side=renderer.side;
        double hz=displayInfo(context).optDouble("refreshRate",60);
        int interval=HomeAnimationModel.interval(requested,hz);
        interval=HomeAnimationModel.playbackInterval(interval,requestedCount,count,(matrix||mode.equals("frames"))?speed:1,hz);
        int[] size=HomeAnimationModel.size(Math.round(width*dm.density),Math.round(height*dm.density),count,budget,bpp,side);int w=size[0],h=size[1];
        diagnostics.put("width",w).put("height",h).put("frames",count).put("requestedFrames",requestedCount).put("desiredFrames",desired)
            .put("intervalMs",interval).put("scheduledFps",1000.0/interval).put("loopSeconds",count*(double)interval/1000)
            .put("requestedQuality",spec.optString("quality","auto")).put("requestedFps",requested).put("requestedSpeed",speed)
            .put("bitmapBytes",((w*(long)bpp+3)/4*4)*h*count).put("budgetBytes",budget)
            .put("downscaled",w<Math.round(width*dm.density)||h<Math.round(height*dm.density)||count<desired).put("launcherMeasured",false);
        android.util.Log.i("ScriptableWidget", "Animation plan: "+w+"x"+h+", "+count+" frames, interval="+interval+"ms, requested="+requested+", quality="+side);
        RemoteViews root=new RemoteViews(context.getPackageName(),alternate?R.layout.widget_animated_alt:R.layout.widget_animated);
        root.removeAllViews(R.id.widget_flipper);
        root.setInt(R.id.widget_flipper,"setFlipInterval",interval);
        root.setOnClickPendingIntent(R.id.animated_widget_root,tap);
        for(int i=0;i<count;i++){
            Bitmap bitmap=renderer.render(w,h,i,count,interval);
            RemoteViews frame=new RemoteViews(context.getPackageName(),R.layout.widget_animation_frame);
            frame.setImageViewBitmap(R.id.widget_animation_image,bitmap);
            frame.setOnClickPendingIntent(R.id.widget_animation_image,tap);
            root.addView(R.id.widget_flipper,frame);
        }
        root.setDisplayedChild(R.id.widget_flipper,0);
        return root;
    }
    /** Shared by launcher and local preview; owns only one scene, never a frame array. */
    static final class FrameRenderer {
        final String mode,fit;
        final int requestedCount,color,background,density,bpp,side;
        final int[] palette,gradient;
        final boolean rainbow;
        final double speed,requestedFps;
        final JSONArray images;
        final WallpaperScenes scenes=new WallpaperScenes();
        final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG|Paint.SUBPIXEL_TEXT_FLAG|Paint.DITHER_FLAG);
        FrameRenderer(JSONObject spec) throws Exception {
            mode=spec.getString("mode"); images=spec.optJSONArray("images"); requestedCount=spec.optInt("frames",24);
            requestedFps=spec.optDouble("fps",10);speed=spec.optDouble("speed",1);
            if(requestedCount<2||!Double.isFinite(speed)||speed<=0)throw new IllegalArgumentException("Invalid frame count or speed");
            if(!spec.optBoolean("loop",true))throw new IllegalArgumentException("One-shot playback is not supported by standard Android widgets");
            if(mode.equals("frames")){if(images==null||images.length()!=requestedCount)throw new IllegalArgumentException("Missing frames");}
            else if(!WallpaperScenes.valid(mode)||mode.equals("clock"))throw new IllegalArgumentException("Unknown animation");
            fit=spec.optString("fit","cover");String format=spec.optString("format","auto");
            if(!fit.equals("cover")&&!fit.equals("contain")&&!fit.equals("stretch"))throw new IllegalArgumentException("Invalid fit");
            if(!format.equals("auto")&&!format.equals("rgb565")&&!format.equals("argb8888"))throw new IllegalArgumentException("Invalid format");
            color=Color.parseColor(spec.optString("color","#00FF41"));background=Color.parseColor(spec.optString("background","#000000"));
            palette=colors(spec.optJSONArray("palette"));gradient=colors(spec.optJSONArray("backgroundGradient"));rainbow=spec.optBoolean("rainbow",false);
            if(!mode.equals("matrix")&&(palette!=null||rainbow)||(!mode.equals("matrix")&&!mode.equals("frames")&&gradient!=null))throw new IllegalArgumentException("Unsupported palette or gradient for this effect");
            boolean alpha=Color.alpha(color)<255||Color.alpha(background)<255||hasAlpha(palette)||hasAlpha(gradient);
            bpp=(format.equals("rgb565")||(mode.equals("matrix")&&format.equals("auto")&&!alpha))?2:4;
            side=HomeAnimationModel.qualitySide(spec.optString("quality","auto"));density=spec.optInt("density",100);
            if(density<1)throw new IllegalArgumentException("Density must be positive");
            reset();
        }
        void reset(){scenes.seed(0x534352495054L);scenes.configure(color,background,density,(float)Math.min(Float.MAX_VALUE,speed));}
        Bitmap render(int w,int h,int index,int count,int interval) throws Exception {
            Bitmap bitmap=Bitmap.createBitmap(w,h,bpp==2?Bitmap.Config.RGB_565:Bitmap.Config.ARGB_8888);
            try {
                Canvas canvas=new Canvas(bitmap);drawBackground(canvas,background,gradient,w,h);
                if(mode.equals("frames")){
                    Bitmap decoded=decode(images.getString((int)((long)index*requestedCount/count)),w,h,fit);
                    try{paint.setAlpha(255);drawFrame(canvas,decoded,paint,w,h,fit);}finally{decoded.recycle();}
                }else if(mode.equals("matrix"))matrix(canvas,paint,w,h,color,density,index,count,palette,rainbow);
                else {if(index==0)reset();scenes.draw(canvas,mode,w,h,interval/1000f);}
                return bitmap;
            }catch(Exception|OutOfMemoryError e){bitmap.recycle();throw e;}
        }
    }
    static JSONObject displayInfo(Context context) throws Exception {
        android.hardware.display.DisplayManager dm=(android.hardware.display.DisplayManager)context.getSystemService(Context.DISPLAY_SERVICE);
        android.view.Display display=dm==null?null:dm.getDisplay(android.view.Display.DEFAULT_DISPLAY);
        JSONArray modes=new JSONArray();
        if(display!=null)for(android.view.Display.Mode mode:display.getSupportedModes())modes.put(new JSONObject().put("width",mode.getPhysicalWidth()).put("height",mode.getPhysicalHeight()).put("refreshRate",mode.getRefreshRate()));
        return new JSONObject().put("refreshRate",display==null?60:display.getRefreshRate()).put("modes",modes);
    }
    private static void drawFrame(Canvas c,Bitmap b,Paint p,int w,int h,String fit){
        if(fit.equals("stretch")){c.drawBitmap(b,null,new Rect(0,0,w,h),p);return;}
        float sx=w/(float)b.getWidth(),sy=h/(float)b.getHeight(),scale=fit.equals("contain")?Math.min(sx,sy):Math.max(sx,sy);
        float dw=b.getWidth()*scale,dh=b.getHeight()*scale;
        c.drawBitmap(b,null,new android.graphics.RectF((w-dw)/2,(h-dh)/2,(w+dw)/2,(h+dh)/2),p);
    }
    private static Bitmap decode(String uri,int w,int h,String fit){
        if(!uri.matches("(?is)data:image/(png|jpeg|webp);base64,[A-Za-z0-9+/=]+"))throw new IllegalArgumentException("Invalid image frame");
        byte[] bytes=Base64.decode(uri.substring(uri.indexOf(',')+1),Base64.DEFAULT);
        BitmapFactory.Options options=new BitmapFactory.Options();options.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(bytes,0,bytes.length,options);
        if(options.outWidth<1||options.outHeight<1)throw new IllegalArgumentException("Invalid image frame");
        options.inJustDecodeBounds=false;options.inSampleSize=1;
        double ratioW=options.outWidth/(double)w,ratioH=options.outHeight/(double)h;
        double ratio=fit.equals("contain")?Math.max(ratioW,ratioH):Math.min(ratioW,ratioH);
        Runtime vm=Runtime.getRuntime();long free=vm.maxMemory()-(vm.totalMemory()-vm.freeMemory());
        while(options.inSampleSize<(1<<29)&&(ratio/options.inSampleSize>2 || 4.0*Math.ceil(options.outWidth/(double)options.inSampleSize)*Math.ceil(options.outHeight/(double)options.inSampleSize)>free/4.0))options.inSampleSize*=2;
        Bitmap result=BitmapFactory.decodeByteArray(bytes,0,bytes.length,options);if(result==null)throw new IllegalArgumentException("Cannot decode frame");return result;
    }
    private static int[] colors(JSONArray source) throws Exception {
        if(source==null)return null;
        if(source.length()<2)throw new IllegalArgumentException("Expected two or more colors");
        int[] result=new int[source.length()];for(int i=0;i<result.length;i++)result[i]=Color.parseColor(source.getString(i));return result;
    }
    private static boolean hasAlpha(int[] colors){if(colors!=null)for(int color:colors)if(Color.alpha(color)<255)return true;return false;}
    private static void drawBackground(Canvas c,int background,int[] colors,int w,int h){
        c.drawColor(background,android.graphics.PorterDuff.Mode.SRC);
        if(colors!=null){Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setShader(new LinearGradient(0,0,w,h,colors,null,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);}
    }
    private static void matrix(Canvas c,Paint p,int w,int h,int color,int density,int frame,int count,int[] palette,boolean rainbow){
        float cell=Math.max(4f,Math.min(w,h)/(10f+density/10f));
        int columns=Math.max(1,(int)Math.ceil(w/cell)),rows=Math.max(1,(int)Math.ceil(h/cell));
        p.setTypeface(Typeface.MONOSPACE);p.setTextSize(cell*.88f);p.setTextAlign(Paint.Align.CENTER);
        for(int x=0;x<columns;x++){
            int tail=Math.max(4,(int)(rows*(.42+.44*HomeAnimationModel.unit(x,47))));
            int span=rows+tail+3;
            double head=HomeAnimationModel.head(x,span,frame,count,1)-1;
            for(int j=tail-1;j>=0;j--){
                double pos=head-j;
                if(pos< -1 || pos>rows+1)continue;
                float y=(float)((pos+.85)*cell),px=(x+.5f)*cell;
                float fade=1f-j/(float)tail;
                // Stable glyph identities travel with the stream, not the screen grid.
                char ch=MatrixRain.SYMBOLS.charAt(Math.floorMod(HomeAnimationModel.hash(x,j),MatrixRain.SYMBOLS.length()));
                String glyph=String.valueOf(ch);
                int tint=color;
                if(palette!=null)tint=palette[Math.floorMod(x,palette.length)];
                else if(rainbow)tint=Color.HSVToColor(Color.alpha(color),new float[]{(x*37f+360f*frame/count)%360f,1f,1f});
                p.clearShadowLayer();p.setColor(tint);
                p.setAlpha(Math.round(Color.alpha(tint)*(j==0?1f:Math.max(.18f,fade))));
                c.drawText(glyph,px,y,p);
            }
        }
        p.setAlpha(255);p.clearShadowLayer();
    }
}
