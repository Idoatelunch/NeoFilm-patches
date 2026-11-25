package dev.filmcraft.extension.neofilm;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Isolated SharedPreferences and lightweight runtime context holder for FilmCraft patches.
 * Kept strictly separate from NeoFilm's own DataStore preferences, recipes, and frame storage.
 */
@SuppressWarnings("unused")
public final class NeoFilmPrefs {
    public static final String PREFS_NAME = "filmcraft_neofilm_prefs";

    private static final String KEY_EXPORT_SEQ = "export_sequence_number";
    private static final String KEY_LAST_PRESET = "last_active_preset";
    private static final String KEY_REMEMBERED_ZOOM = "remembered_zoom_ratio";
    private static final String KEY_HAS_REMEMBERED_ZOOM = "has_remembered_zoom_ratio";
    private static final String KEY_REMEMBERED_FLASH = "remembered_flash_enabled";
    private static final String KEY_HAS_REMEMBERED_FLASH = "has_remembered_flash_enabled";

    private static volatile Context appContext;
    private static volatile String cachedPresetName;

    private NeoFilmPrefs() {
    }

    public static void init(Context context) {
        if (context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
    }

    public static Context getAppContext() {
        return appContext;
    }

    public static SharedPreferences get(Context context) {
        Context target = context != null ? context.getApplicationContext() : appContext;
        if (target == null && context != null) {
            target = context;
        }
        if (target == null) {
            return null;
        }
        if (appContext == null) {
            appContext = target;
        }
        return target.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized int nextExportSequence(Context context) {
        SharedPreferences prefs = get(context);
        if (prefs == null) {
            return 1;
        }
        int next = prefs.getInt(KEY_EXPORT_SEQ, 0) + 1;
        if (next > 999999) {
            next = 1;
        }
        prefs.edit().putInt(KEY_EXPORT_SEQ, next).apply();
        return next;
    }

    public static void recordActivePreset(String presetNameOrId) {
        if (presetNameOrId == null) {
            return;
        }
        String trimmed = presetNameOrId.trim();
        if (trimmed.isEmpty() || "NONE".equalsIgnoreCase(trimmed)) {
            return;
        }
        cachedPresetName = trimmed;
        SharedPreferences prefs = get(null);
        if (prefs != null) {
            prefs.edit().putString(KEY_LAST_PRESET, trimmed).apply();
        }
    }

    public static String getActivePreset(Context context) {
        String inMemory = cachedPresetName;
        if (inMemory != null && !inMemory.isEmpty()) {
            return inMemory;
        }
        SharedPreferences prefs = get(context);
        if (prefs == null) {
            return "";
        }
        String persisted = prefs.getString(KEY_LAST_PRESET, "");
        return persisted != null ? persisted : "";
    }

    public static void saveZoomRatio(float ratio) {
        if (Float.isNaN(ratio) || Float.isInfinite(ratio) || ratio < 0.2f || ratio > 30.0f) {
            return;
        }
        SharedPreferences prefs = get(null);
        if (prefs != null) {
            prefs.edit()
                .putFloat(KEY_REMEMBERED_ZOOM, ratio)
                .putBoolean(KEY_HAS_REMEMBERED_ZOOM, true)
                .apply();
        }
    }

    public static float loadZoomRatio(float fallback) {
        SharedPreferences prefs = get(null);
        if (prefs == null || !prefs.getBoolean(KEY_HAS_REMEMBERED_ZOOM, false)) {
            return fallback;
        }
        float saved = prefs.getFloat(KEY_REMEMBERED_ZOOM, fallback);
        if (Float.isNaN(saved) || Float.isInfinite(saved) || saved < 0.2f || saved > 30.0f) {
            return fallback;
        }
        return saved;
    }

    public static void saveFlashEnabled(boolean enabled) {
        SharedPreferences prefs = get(null);
        if (prefs != null) {
            prefs.edit()
                .putBoolean(KEY_REMEMBERED_FLASH, enabled)
                .putBoolean(KEY_HAS_REMEMBERED_FLASH, true)
                .apply();
        }
    }

    public static boolean loadFlashEnabled(boolean fallback) {
        SharedPreferences prefs = get(null);
        if (prefs == null || !prefs.getBoolean(KEY_HAS_REMEMBERED_FLASH, false)) {
            return fallback;
        }
        return prefs.getBoolean(KEY_REMEMBERED_FLASH, fallback);
    }

    public static void clearRememberedCameraState() {
        SharedPreferences prefs = get(null);
        if (prefs != null) {
            prefs.edit()
                .remove(KEY_REMEMBERED_ZOOM)
                .remove(KEY_HAS_REMEMBERED_ZOOM)
                .remove(KEY_REMEMBERED_FLASH)
                .remove(KEY_HAS_REMEMBERED_FLASH)
                .apply();
        }
    }
}
