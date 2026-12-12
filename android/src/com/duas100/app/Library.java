package com.duas100.app;

import android.content.Context;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Every book in assets/books, in the order assets/books/index.json lists them.
 *
 * The index is the only place a book is declared: adding the second book is one
 * entry plus its JSON file, no code change. A book that fails to parse is
 * skipped and remembered as a warning, so one broken file cannot stop the rest
 * of the library from opening.
 */
public final class Library {

    public final List<Book> books = new ArrayList<Book>();
    public final List<String> warnings = new ArrayList<String>();

    public static Library load(Context context) {
        Library lib = new Library();
        String index;
        try {
            index = read(context, "books/index.json");
        } catch (IOException bad) {
            lib.warnings.add("مفيش فهرس كتب: " + bad.getMessage());
            return lib;
        }
        Object root;
        try {
            root = Json.parse(index);
        } catch (RuntimeException bad) {
            lib.warnings.add("فهرس الكتب مش مقروء: " + bad.getMessage());
            return lib;
        }
        if (!(root instanceof Map)) {
            lib.warnings.add("فهرس الكتب مش كائن JSON");
            return lib;
        }
        Object list = ((Map<?, ?>) root).get("books");
        if (!(list instanceof List)) {
            lib.warnings.add("فهرس الكتب مفيهوش قائمة كتب");
            return lib;
        }
        for (Object entry : (List<?>) list) {
            if (!(entry instanceof Map)) continue;
            Map<?, ?> e = (Map<?, ?>) entry;
            String id = String.valueOf(e.get("id"));
            String asset = e.get("asset") == null ? "books/" + id + ".json" : String.valueOf(e.get("asset"));
            String shortName = e.get("short") == null ? null : String.valueOf(e.get("short"));
            String noun = e.get("noun") == null ? null : String.valueOf(e.get("noun"));
            String nounFew = e.get("noun_few") == null ? null : String.valueOf(e.get("noun_few"));
            try {
                lib.books.add(Book.parse(id, read(context, asset), shortName).withNouns(noun, nounFew));
            } catch (Exception bad) {
                lib.warnings.add("الكتاب " + id + " مش مقروء: " + bad.getMessage());
            }
        }
        if (lib.books.isEmpty()) lib.warnings.add("مفيش ولا كتاب اتقرأ من الأصول");
        return lib;
    }

    public Book book(String id) {
        for (int i = 0; i < books.size(); i++) if (books.get(i).id.equals(id)) return books.get(i);
        return books.isEmpty() ? null : books.get(0);
    }

    public static String read(Context context, String asset) throws IOException {
        InputStream in = context.getAssets().open(asset);
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream(Math.max(1024, in.available()));
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return new String(out.toByteArray(), "UTF-8");
        } finally {
            try { in.close(); } catch (IOException ignored) { }
        }
    }
}
