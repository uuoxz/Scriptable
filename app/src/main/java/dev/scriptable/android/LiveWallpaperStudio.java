package dev.scriptable.android;

import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;

final class LiveWallpaperStudio {
    static SharedPreferences prefs(Context c){return c.getSharedPreferences("live_wallpaper_v1",Context.MODE_PRIVATE);}
    static void preview(Context c, JSONObject data) throws Exception {
        String mode=data.optString("mode","matrix");
        SharedPreferences.Editor edit=prefs(c).edit().putString("mode",mode);
        int fps=data.optInt("fps",30); edit.putInt("fps",fps==15||fps==20||fps==60?fps:30);
        String accent=data.optString("color", "matrix".equals(mode)?"#00ff41":"#80cbc4"), bg=data.optString("background","#071018");
        if(!accent.matches("#[0-9a-fA-F]{6}")||!bg.matches("#[0-9a-fA-F]{6}"))throw new Exception("Expected #RRGGBB colors");
        edit.putInt("color",android.graphics.Color.parseColor(accent)).putInt("background",android.graphics.Color.parseColor(bg));
        edit.putFloat("speed",(float)Math.max(.25,Math.min(3,data.optDouble("speed",1)))).putInt("density",Math.max(10,Math.min(180,data.optInt("density",100)))).putBoolean("touch",data.optBoolean("touch",true));
        switch(mode){
            case "matrix": edit.putString("html","").putString("video","");break;
            case "html":
                String html=data.getString("html");
                if(html.trim().isEmpty()||html.getBytes(StandardCharsets.UTF_8).length>1024*1024)throw new Exception("HTML: 1 МБ максимум / maximum");
                edit.putString("html",html).putString("video","").putBoolean("network",data.optBoolean("network",false));break;
            case "gif":
            case "video":
                Uri uri=Uri.parse(data.getString("uri"));if(!"content".equals(uri.getScheme()))throw new Exception("Invalid video URI");
                edit.putString("video",uri.toString()).putString("html","");break;
            default: if(!WallpaperScenes.valid(mode))throw new Exception("Unknown wallpaper mode");edit.putString("html","").putString("video","");break;
        }
        Intent intent=new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,new ComponentName(c,StudioWallpaperService.class));
        if(!WallpaperManager.getInstance(c).isWallpaperSupported())throw new Exception("Live wallpapers are not supported");
        // System confirmation is still required. Existing instances of this wallpaper share this configuration.
        edit.putLong("revision",System.nanoTime()).apply();
        c.startActivity(intent);
    }
}
