package com.duas100.app;

/** Arabic-Indic digits, the way the book prints its numbers. */
public final class Num {
    private static final char[] DIGITS = {'٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩'};

    private Num() { }

    public static String of(int value) {
        String plain = String.valueOf(value);
        StringBuilder sb = new StringBuilder(plain.length());
        for (int i = 0; i < plain.length(); i++) {
            char c = plain.charAt(i);
            sb.append(c >= '0' && c <= '9' ? DIGITS[c - '0'] : c);
        }
        return sb.toString();
    }

    /** Turns the ASCII digits inside any text into Arabic-Indic ones. */
    public static String digits(String text) {
        if (text == null) return "";
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            sb.append(c >= '0' && c <= '9' ? DIGITS[c - '0'] : c);
        }
        return sb.toString();
    }

    /** "١ دعاء", "٥ أدعية", "١٧ دعاء": one, a few, and the rest. */
    public static String noun(int count, String one, String few) {
        if (count >= 3 && count <= 10) return few;
        return one;
    }

    /** "٣–٥" for an item printed across pages, "٤" for one page. */
    public static String pages(int page, int pageEnd) {
        if (page <= 0) return "";
        if (pageEnd > page && pageEnd > 0) return of(page) + "–" + of(pageEnd);
        return of(page);
    }
}
