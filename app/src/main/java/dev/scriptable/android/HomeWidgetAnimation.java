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
import android.util.Base64;
import android.widget.RemoteViews;
import org.json.JSONArray;
import org.json.JSONObject;

/** Frames are sent once in a normal AppWidget update; the launcher's ViewFlipper loops locally. */
final class HomeWidgetAnimation {
    static RemoteViews build(Context context,JSONObject spec,int width,int height,PendingIntent tap) throws Exception {
        String mode=spec.getString("mode");
        JSONArray images=spec.optJSONArray("images");
        int count=spec.optInt("frames",24); double requested=spec.optDouble("fps",10);
        if(count<2||count>HomeAnimationModel.MAX_FRAMES)throw new IllegalArgumentException("Invalid frame count or FPS");
        if(mode.equals("frames")){
            if(images==null||images.length()!=count)throw new IllegalArgumentException("Missing frames");
            long chars=0;for(int i=0;i<count;i++)chars+=images.getString(i).length();
            if(chars>1048576)throw new IllegalArgumentException("Frame data too large");
        }else if(!WallpaperScenes.valid(mode)||mode.equals("clock"))throw new IllegalArgumentException("Unknown animation");
        android.util.DisplayMetrics dm=context.getResources().getDisplayMetrics();
        long budget=Math.min(HomeAnimationModel.MAX_BYTES,Math.max(4L*count, (long)dm.widthPixels*dm.heightPixels*4));
        boolean matrix=mode.equals("matrix");
        String format=spec.optString("format","auto"),fit=spec.optString("fit","cover");
        if(!format.equals("auto")&&!format.equals("rgb565")&&!format.equals("argb8888"))throw new IllegalArgumentException("Invalid format");
        if(!fit.equals("cover")&&!fit.equals("contain")&&!fit.equals("stretch"))throw new IllegalArgumentException("Invalid fit");
        int bpp=(format.equals("rgb565")||(matrix&&format.equals("auto")))?2:4;
        int side=HomeAnimationModel.qualitySide(spec.optString("quality","auto"));
        double hz=displayInfo(context).optDouble("refreshRate",60);
        int interval=HomeAnimationModel.interval(requested,hz);
        int[] size=HomeAnimationModel.size(Math.round(width*dm.density),Math.round(height*dm.density),count,budget,bpp,side);int w=size[0],h=size[1];
        android.util.Log.i("ScriptableWidget", "Animation plan: "+w+"x"+h+", "+count+" frames, interval="+interval+"ms, requested="+requested+", quality="+side);
        int color=Color.parseColor(spec.optString("color","#00FF41")),background=Color.parseColor(spec.optString("background","#000000"));
        float speed=(float)spec.optDouble("speed",1);if(!Float.isFinite(speed))speed=1;speed=Math.max(.5f,Math.min(2f,speed));
        int density=HomeAnimationModel.clamp(spec.optInt("density",100),20,180);
        RemoteViews root=new RemoteViews(context.getPackageName(),R.layout.widget_animated);
        root.removeAllViews(R.id.widget_flipper);
        root.setInt(R.id.widget_flipper,"setFlipInterval",interval);
        root.setOnClickPendingIntent(R.id.animated_widget_root,tap);
        WallpaperScenes scenes=new WallpaperScenes();scenes.configure(color,background,density,speed);
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG|Paint.SUBPIXEL_TEXT_FLAG|Paint.DITHER_FLAG);
        for(int i=0;i<count;i++){
            Bitmap bitmap=Bitmap.createBitmap(w,h,bpp==2?Bitmap.Config.RGB_565:Bitmap.Config.ARGB_8888);
            Canvas canvas=new Canvas(bitmap);canvas.drawColor(background);
            if(mode.equals("frames")){
                Bitmap decoded=decode(images.getString(i),w,h);
                paint.setAlpha(255);drawFrame(canvas,decoded,paint,w,h,fit);decoded.recycle();
            }else if(mode.equals("matrix"))matrix(canvas,paint,w,h,color,density,i,count,speed);
            else scenes.draw(canvas,mode,w,h,interval/1000f);
            RemoteViews frame=new RemoteViews(context.getPackageName(),R.layout.widget_animation_frame);
            frame.setImageViewBitmap(R.id.widget_animation_image,bitmap);
            frame.setOnClickPendingIntent(R.id.widget_animation_image,tap);
            root.addView(R.id.widget_flipper,frame);
        }
        return root;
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
    private static Bitmap decode(String uri,int w,int h){
        if(!uri.matches("(?is)data:image/(png|jpeg|webp);base64,[A-Za-z0-9+/=]+"))throw new IllegalArgumentException("Invalid image frame");
        byte[] bytes=Base64.decode(uri.substring(uri.indexOf(',')+1),Base64.DEFAULT);
        BitmapFactory.Options options=new BitmapFactory.Options();options.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(bytes,0,bytes.length,options);
        if(options.outWidth<1||options.outHeight<1||options.outWidth>7680||options.outHeight>7680||(long)options.outWidth*options.outHeight>34000000L)throw new IllegalArgumentException("Invalid or oversized image frame");
        options.inJustDecodeBounds=false;options.inSampleSize=1;
        while(Math.max(options.outWidth,options.outHeight)/options.inSampleSize>Math.max(w,h)*2)options.inSampleSize*=2;
        Bitmap result=BitmapFactory.decodeByteArray(bytes,0,bytes.length,options);if(result==null)throw new IllegalArgumentException("Cannot decode frame");return result;
    }
    private static void matrix(Canvas c,Paint p,int w,int h,int color,int density,int frame,int count,float speed){
        float cell=Math.max(7f,Math.min(w,h)/(10f+density/10f));
        int columns=Math.max(1,(int)Math.ceil(w/cell)),rows=Math.max(1,(int)Math.ceil(h/cell));
        p.setTypeface(Typeface.MONOSPACE);p.setTextSize(cell*.88f);p.setTextAlign(Paint.Align.CENTER);
        for(int x=0;x<columns;x++){
            int tail=Math.max(4,(int)(rows*(.42+.44*HomeAnimationModel.unit(x,47))));
            int span=rows+tail+3;
            double head=HomeAnimationModel.head(x,span,frame,count,speed)-1;
            for(int j=tail-1;j>=0;j--){
                double pos=head-j;
                if(pos< -1 || pos>rows+1)continue;
                float y=(float)((pos+.85)*cell),px=(x+.5f)*cell;
                float fade=1f-j/(float)tail;
                // Stable glyph identities travel with the stream, not the screen grid.
                char ch=MatrixRain.SYMBOLS.charAt(Math.floorMod(HomeAnimationModel.hash(x,j),MatrixRain.SYMBOLS.length()));
                String glyph=String.valueOf(ch);
                if(j<2){p.setColor(color);p.setAlpha(j==0?125:65);p.setShadowLayer(cell*.24f,0,0,color);c.drawText(glyph,px,y,p);p.clearShadowLayer();}
                p.setColor(j==0?0xffd5ffdd:color);p.setAlpha(j==0?255:Math.max(12,(int)(235*fade*fade)));
                c.drawText(glyph,px,y,p);
            }
        }
        p.setAlpha(255);p.clearShadowLayer();
    }
}
