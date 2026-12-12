package com.duas100.app;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Search over every book in the library that ignores tashkeel and the shapes of
 * alef, hamza, yaa and taa marbuta.
 *
 * A reader types "اللهم اني اسالك الجنة" and expects to find
 * "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْجَنَّةَ". So the query and the text are both
 * reduced to a plain key first: every diacritic is dropped, أ إ آ ٱ become ا,
 * ى and ئ become ي, ؤ becomes و, ة becomes ه, tatweel and punctuation become a
 * space. The visible text is never touched - only this key is.
 *
 * All the words of the query must appear somewhere in the entry, in any order.
 * An entry's name and meaning are searchable too, so a reader can look for
 * "الرزاق" in the second book and land on its dua.
 */
public final class Search {

    /** One matching entry, with the book it came from. */
    public static final class Hit {
        public final Book book;
        public final Book.Item item;

        Hit(Book book, Book.Item item) {
            this.book = book;
            this.item = item;
        }
    }

    private Search() { }

    public static String normalize(String s) {
        if (s == null) return "";
        StringBuilder out = new StringBuilder(s.length());
        boolean pendingSpace = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (isDiacritic(c) || isZeroWidth(c)) continue;
            char mapped = mapLetter(c);
            if (mapped == 0) {
                // punctuation, ornate brackets, anything that is not a letter or digit
                pendingSpace = out.length() > 0;
                continue;
            }
            if (pendingSpace && out.length() > 0) out.append(' ');
            pendingSpace = false;
            out.append(mapped);
        }
        return out.toString().trim();
    }

    /** The words of a query, normalized, without duplicates. */
    public static String[] terms(String query) {
        String flat = normalize(query);
        if (flat.length() == 0) return new String[0];
        String[] parts = flat.split(" ");
        Set<String> unique = new LinkedHashSet<String>();
        for (int i = 0; i < parts.length; i++) if (parts[i].length() > 0) unique.add(parts[i]);
        return unique.toArray(new String[unique.size()]);
    }

    /** True when every term appears in the already-normalized text. */
    public static boolean hit(String normalizedText, String[] terms) {
        if (terms.length == 0) return false;
        for (int i = 0; i < terms.length; i++) if (normalizedText.indexOf(terms[i]) < 0) return false;
        return true;
    }

    /** Everything a reader can search in one entry: its text, name and meaning. */
    public static String key(Book.Item item) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < item.texts.size(); i++) sb.append(item.texts.get(i)).append(' ');
        if (item.title != null) sb.append(' ').append(item.title);
        if (item.meaning != null) sb.append(' ').append(item.meaning);
        if (item.benefit != null) sb.append(' ').append(item.benefit);
        return normalize(sb.toString());
    }

    /** Every numbered entry of one book that matches, in book order. */
    public static List<Book.Item> find(Book book, String query) {
        List<Book.Item> out = new ArrayList<Book.Item>();
        String[] terms = terms(query);
        if (terms.length == 0) return out;
        for (int i = 0; i < book.items.size(); i++) {
            Book.Item it = book.items.get(i);
            if (hit(key(it), terms)) out.add(it);
        }
        return out;
    }

    /** Every entry of every book that matches, book by book in library order. */
    public static List<Hit> findAll(List<Book> books, String query) {
        List<Hit> out = new ArrayList<Hit>();
        String[] terms = terms(query);
        if (terms.length == 0) return out;
        for (int b = 0; b < books.size(); b++) {
            Book book = books.get(b);
            for (int i = 0; i < book.items.size(); i++) {
                Book.Item it = book.items.get(i);
                if (hit(key(it), terms)) out.add(new Hit(book, it));
            }
            for (int i = 0; i < book.appendix.size(); i++) {
                Book.Item it = book.appendix.get(i);
                if (hit(key(it), terms)) out.add(new Hit(book, it));
            }
        }
        return out;
    }

    private static boolean isDiacritic(char c) {
        return (c >= 0x0610 && c <= 0x061A)   // Arabic signs
            || (c >= 0x064B && c <= 0x065F)   // fathatan .. wavy hamza below
            || c == 0x0670                    // superscript alef
            || (c >= 0x06D6 && c <= 0x06ED)   // Quranic annotation signs
            || c == 0x0640                    // tatweel
            || (c >= 0x08D3 && c <= 0x08FF);  // Arabic Extended-A marks
    }

    private static boolean isZeroWidth(char c) {
        return c == 0x200B || c == 0x200C || c == 0x200D || c == 0x200E || c == 0x200F
            || c == 0xFEFF || c == 0x00AD;
    }

    /** One plain letter for each shape of it, or 0 when the char is not part of a word. */
    private static char mapLetter(char c) {
        if (c >= 0x0660 && c <= 0x0669) return (char) ('0' + (c - 0x0660)); // Arabic-Indic digits
        if (c >= 0x06F0 && c <= 0x06F9) return (char) ('0' + (c - 0x06F0)); // Persian digits
        if (c == 0x0622 || c == 0x0623 || c == 0x0625 || c == 0x0671 || c == 0x0672 || c == 0x0673) return 0x0627;
        if (c == 0x0649 || c == 0x0626 || c == 0x06CC || c == 0x064A) return 0x064A;
        if (c == 0x0624) return 0x0648;
        if (c == 0x0629) return 0x0647;
        if (c == 0x06A9) return 0x0643;
        if (c == ' ' || c == '\t' || c == '\n' || c == '\r') return 0;
        if (Character.isLetterOrDigit(c)) return c;
        return 0;
    }
}
