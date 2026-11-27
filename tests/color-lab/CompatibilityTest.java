package dev.filmcraft.extension.neofilm;

import android.content.Context;

public class CompatibilityTest {
    public static class Update {
        private final Object info;
        Update(Object info) { this.info = info; }
        public Object getPlayUpdateInfo() { return info; }
    }

    public static void main(String[] args) {
        Context ctx = new Context();
        NeoFilmPrefs.init(ctx);
        NeoFilmPrefs.setExportTemplate(ctx, "{source}_{ts}_{seq}");
        assert ExportFilenameHook.galleryStem("Darkroom", 17).equals("DARKROOM_17_0001");
        assert ExportFilenameHook.rawStem("capture", 18).equals("RAW_18_0002");
        assert ExportFilenameHook.studioStem("frame", 19).equals("EXPORT_19_0003");
        assert !NeoFilmPrefs.remindOnce();
        Update optional = new Update(null);
        UpdateReminder.observe(optional);
        assert UpdateReminder.interval() == 86_400_000L;
        NeoFilmPrefs.setRemindOnce(ctx, true);
        NeoFilmPrefs.reloadCache(ctx);
        UpdateReminder.observe(optional);
        assert UpdateReminder.interval() == Long.MAX_VALUE;
        UpdateReminder.observe(new Update(new Object()));
        assert UpdateReminder.interval() == 86_400_000L;
        NeoFilmPrefs.resetFilmCraftSettings(ctx);
        assert !NeoFilmPrefs.remindOnce();
        assert FilmCraftConfig.Target.status("com.zerodev.neofilm","1.6.6",53).equals("Testing candidate");
        assert FilmCraftConfig.Target.status("com.zerodev.neofilm","1.6.6",52).equals("Unverified");
        System.out.println("Export, compatibility and reminder fixtures passed.");
    }
}
