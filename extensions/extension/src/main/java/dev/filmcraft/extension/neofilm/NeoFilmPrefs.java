package dev.filmcraft.extension.neofilm;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Isolated SharedPreferences namespace for FilmCraft customization patches.
 * Kept strictly separate from NeoFilm's own preferences and recipe storage to
 * avoid any risk of corrupting user photos, recipes, or application data.
 */
@SuppressWarnings("unused")
public final class NeoFilmPrefs {
    public static final String PREFS_NAME = "filmcraft_neofilm_prefs";

    private NeoFilmPrefs() {
    }

    public static SharedPreferences get(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
