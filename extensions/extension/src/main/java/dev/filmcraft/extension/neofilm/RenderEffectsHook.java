package dev.filmcraft.extension.neofilm;

import android.graphics.Bitmap;

public final class RenderEffectsHook {
    private RenderEffectsHook() {
    }

    public static void apply(Bitmap bitmap, Long timestamp, int grainSeed) {
        if (FilmCraftConfig.isColorLabPatchInstalled() && NeoFilmPrefs.isColorLabEnabled()) {
            ColorLab.apply(bitmap, NeoFilmPrefs.getColorLab());
        }
        if (FilmCraftConfig.isAnalogPatchInstalled()) {
            AnalogImperfectionsEngine.apply(bitmap, timestamp, grainSeed);
        }
    }
}
