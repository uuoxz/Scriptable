package dev.scriptable.android;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.util.Base64;
import java.io.ByteArrayOutputStream;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import static org.junit.Assert.*;

/** Device-independent Android graphics checks; requires Robolectric native graphics. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=28)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class WidgetPreviewRendererTest {
    private static String image(int color) {
        Bitmap bitmap=Bitmap.createBitmap(16,16,Bitmap.Config.ARGB_8888);
        bitmap.eraseColor(color);
        ByteArrayOutputStream out=new ByteArrayOutputStream();bitmap.compress(Bitmap.CompressFormat.PNG,100,out);bitmap.recycle();
        return "data:image/png;base64,"+Base64.encodeToString(out.toByteArray(),Base64.NO_WRAP);
    }
    @Test public void customFramesAreRenderedInOrder() throws Exception {
        JSONObject spec=new JSONObject().put("mode","frames").put("frames",2).put("format","argb8888").put("fit","stretch")
            .put("images",new JSONArray().put(image(Color.RED)).put(image(Color.BLUE)));
        HomeWidgetAnimation.FrameRenderer renderer=new HomeWidgetAnimation.FrameRenderer(spec);
        Bitmap first=renderer.render(32,32,0,2,50),second=renderer.render(32,32,1,2,50);
        try{assertEquals(Color.RED,first.getPixel(16,16));assertEquals(Color.BLUE,second.getPixel(16,16));}finally{first.recycle();second.recycle();}
    }
    @Test public void matrixUsesWhiteBackgroundAndBlackGlyphs() throws Exception {
        JSONObject spec=new JSONObject().put("mode","matrix").put("color","#000000").put("background","#FFFFFF").put("frames",48).put("format","argb8888");
        HomeWidgetAnimation.FrameRenderer renderer=new HomeWidgetAnimation.FrameRenderer(spec);
        Bitmap first=renderer.render(320,160,0,48,50),second=renderer.render(320,160,12,48,50);
        try{
            boolean dark=false,white=false,changed=false;
            for(int y=0;y<160;y++)for(int x=0;x<320;x++){
                int c=first.getPixel(x,y);assertEquals(Color.red(c),Color.green(c));assertEquals(Color.green(c),Color.blue(c));
                dark|=Color.red(c)<128;white|=c==Color.WHITE;changed|=c!=second.getPixel(x,y);
            }
            assertTrue(dark);assertTrue(white);assertTrue(changed);
        }finally{first.recycle();second.recycle();}
    }
}
