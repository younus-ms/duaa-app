package com.duas100.app;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

/**
 * Everything the app remembers between launches, and nothing else: the font
 * size, night mode, the open book, and the favourites. No account, no id, no
 * counters, no timestamps - the file holds only what the reader chose.
 */
public final class Prefs {

    private static final String FILE = "duas_prefs";
    private static final String FONT = "font_scale";
    private static final String NIGHT = "night";
    private static final String BOOK = "book";
    private static final String FAVS = "favourites";

    /** The sizes the two font buttons walk through. */
    private static final float[] STEPS = {0.85f, 1.0f, 1.15f, 1.3f, 1.45f, 1.6f, 1.8f, 2.0f};

    private Prefs() { }

    private static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static float fontScale(Context c) {
        float v = sp(c).getFloat(FONT, 1.0f);
        return v < 0.85f || v > 2.0f ? 1.0f : v;
    }

    /** Moves one step up or down and returns the new scale. */
    public static float stepFont(Context c, int direction) {
        float now = fontScale(c);
        int nearest = 0;
        for (int i = 0; i < STEPS.length; i++) if (Math.abs(STEPS[i] - now) < Math.abs(STEPS[nearest] - now)) nearest = i;
        int next = nearest + (direction > 0 ? 1 : -1);
        if (next < 0) next = 0;
        if (next >= STEPS.length) next = STEPS.length - 1;
        sp(c).edit().putFloat(FONT, STEPS[next]).apply();
        return STEPS[next];
    }

    public static String fontPercent(Context c) {
        return Num.of(Math.round(fontScale(c) * 100)) + "٪";
    }

    public static boolean night(Context c) {
        return sp(c).getBoolean(NIGHT, false);
    }

    public static void setNight(Context c, boolean night) {
        sp(c).edit().putBoolean(NIGHT, night).apply();
    }

    public static String book(Context c) {
        return sp(c).getString(BOOK, "");
    }

    public static void setBook(Context c, String id) {
        sp(c).edit().putString(BOOK, id).apply();
    }

    private static String favKey(String bookId, String key) {
        return bookId + "/" + key;
    }

    public static Set<String> favourites(Context c) {
        return new HashSet<String>(sp(c).getStringSet(FAVS, new HashSet<String>()));
    }

    public static boolean isFav(Context c, String bookId, String key) {
        return sp(c).getStringSet(FAVS, new HashSet<String>()).contains(favKey(bookId, key));
    }

    /** Adds or removes one favourite and returns true when it is now a favourite. */
    public static boolean toggleFav(Context c, String bookId, String key) {
        Set<String> now = favourites(c);
        String k = favKey(bookId, key);
        boolean added;
        if (now.contains(k)) { now.remove(k); added = false; }
        else { now.add(k); added = true; }
        sp(c).edit().putStringSet(FAVS, now).apply();
        return added;
    }

    public static int favCount(Context c) {
        return favourites(c).size();
    }
}
