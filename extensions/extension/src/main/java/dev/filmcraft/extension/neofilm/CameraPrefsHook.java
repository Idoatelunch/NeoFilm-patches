package dev.filmcraft.extension.neofilm;

/**
 * Runtime hooks for remembering camera controls (zoom ratio and flash toggle)
 * that NeoFilm does not persist in DataStore between sessions.
 */
@SuppressWarnings("unused")
public final class CameraPrefsHook {
    private CameraPrefsHook() {
    }

    public static void onZoomChanged(float zoomRatio) {
        NeoFilmPrefs.saveZoomRatio(zoomRatio);
    }

    public static float getInitialZoom(float defaultZoom) {
        return NeoFilmPrefs.loadZoomRatio(defaultZoom);
    }

    public static void onFlashChanged(boolean enabled) {
        NeoFilmPrefs.saveFlashEnabled(enabled);
    }

    public static boolean getInitialFlash(boolean defaultFlash) {
        return NeoFilmPrefs.loadFlashEnabled(defaultFlash);
    }

    public static void onResetAllSettings() {
        NeoFilmPrefs.clearRememberedCameraState();
    }
}
