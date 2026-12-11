package dev.scriptable.android;

import android.content.Context;
import android.content.res.Resources;
import android.os.Build;
import org.json.JSONObject;
import java.util.Locale;

/** Read public Android 12+ dynamic tonal resources, without wallpaper access or permissions. */
final class SystemPalette {
    private static final String[] FAMILIES = {"accent1", "accent2", "accent3", "neutral1", "neutral2"};
    private static final int[] TONES = {0, 10, 50, 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000};
    private SystemPalette() {}
    static JSONObject read(Context context) {
        JSONObject result = new JSONObject();
        if (Build.VERSION.SDK_INT < 31) return result;
        Resources resources = context.getResources();
        for (String family : FAMILIES) {
            for (int tone : TONES) {
                String name = family + "_" + tone;
                try {
                    int id = resources.getIdentifier("system_" + name, "color", "android");
                    if (id != 0) result.put(name, String.format(Locale.ROOT, "#%06x", context.getColor(id) & 0xffffff));
                } catch (Exception ignored) { /* OEMs may omit a resource. UI safely falls back. */ }
            }
        }
        return result;
    }
}
