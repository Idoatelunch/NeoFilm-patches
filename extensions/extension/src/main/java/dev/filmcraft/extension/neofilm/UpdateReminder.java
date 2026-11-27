package dev.filmcraft.extension.neofilm;

/** Changes only the stock snooze timeout, after NeoFilm compares its own dismissal key. */
public final class UpdateReminder {
    private static final ThreadLocal<Boolean> optional = new ThreadLocal<>();
    private UpdateReminder() {}
    public static void clear() { optional.remove(); }
    public static void observe(Object update) {
        clear();
        if (!NeoFilmPrefs.remindOnce() || update == null) return;
        try {
            Object play = update.getClass().getMethod("getPlayUpdateInfo").invoke(update);
            if (play == null) optional.set(true);
        } catch (ReflectiveOperationException ignored) {
            // Unknown update metadata keeps NeoFilm's normal reminder.
        }
    }
    public static long interval() {
        boolean dismissed = Boolean.TRUE.equals(optional.get());
        clear();
        return dismissed ? Long.MAX_VALUE : 86_400_000L;
    }
}
