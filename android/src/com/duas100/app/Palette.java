package com.duas100.app;

/**
 * The colours of one screen, chosen once when the screen is built.
 *
 * The app carries its own two palettes instead of leaning on a system theme so
 * that the reading surface looks the same on every phone: warm paper for day,
 * a dark warm grey for night. Every screen takes its colours from here, so a
 * night screen has no white flash and no black-on-black text.
 */
public final class Palette {

    public final boolean night;
    public final int bg;
    public final int surface;
    public final int text;
    public final int dim;
    public final int accent;
    public final int accentSoft;
    public final int border;
    public final int chip;
    public final int gold;

    private Palette(boolean night, int bg, int surface, int text, int dim,
                    int accent, int accentSoft, int border, int chip, int gold) {
        this.night = night;
        this.bg = bg;
        this.surface = surface;
        this.text = text;
        this.dim = dim;
        this.accent = accent;
        this.accentSoft = accentSoft;
        this.border = border;
        this.chip = chip;
        this.gold = gold;
    }

    public static Palette of(boolean night) {
        if (night) {
            return new Palette(true,
                    0xFF12100D,  // bg: near-black warm
                    0xFF1C1915,  // surface
                    0xFFF2EBDD,  // text
                    0xFFA99D8A,  // dim
                    0xFF7FD9BC,  // accent
                    0xFF1E3A33,  // accentSoft
                    0xFF332C24,  // border
                    0xFF262019,  // chip
                    0xFFD9B45E); // gold
        }
        return new Palette(false,
                0xFFF7F2E8,  // bg: warm paper
                0xFFFFFDF8,  // surface
                0xFF201B14,  // text
                0xFF6E6355,  // dim
                0xFF0F5C4A,  // accent: deep green
                0xFFE4EFE9,  // accentSoft
                0xFFE7DCCB,  // border
                0xFFF0E8D8,  // chip
                0xFF9A7B2F); // gold
    }
}
