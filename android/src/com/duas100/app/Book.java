package com.duas100.app;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One book, as read from its JSON file in assets.
 *
 * The reader does not change a single Arabic character. Every string is stored
 * exactly as the file holds it, including tashkeel, the ornate brackets around
 * an ayah, the spacing before a full stop, and the printed footnotes. The only
 * transformation anywhere in the app is the search key in Search, which is
 * computed beside the text and never shown.
 *
 * The shape is wider than any one book needs, because the library holds more
 * than one: an entry may carry a title (a name of Allah) with a qualifier, a
 * meaning, several supplications and a benefit; a book may have chapters or
 * none; and a book may carry pages of front and back matter (an introduction,
 * a method, benefits, etiquette, a closing) which are read generically from
 * whatever keys the file uses.
 *
 * No Android import here, so the desktop test reads the real asset files
 * through this exact code.
 */
public final class Book {

    /** A chapter: a title and the range of numbered items it holds. */
    public static final class Group {
        public final int order;
        public final String title;
        public final int first;
        public final int last;
        public final int count;

        Group(int order, String title, int first, int last, int count) {
            this.order = order;
            this.title = title;
            this.first = first;
            this.last = last;
            this.count = count;
        }
    }

    /** One entry: a dua, an appendix supplication, or a name with its duas. */
    public static final class Item {
        /** Stable key inside its book: the number, or a1..a7 for the appendix. */
        public final String key;
        /** 1..100 for numbered duas, 0 when the book prints no number. */
        public final int number;
        public final String group;
        /** A heading the entry carries itself (a name of Allah), or null. */
        public final String title;
        /** The printed qualifier beside the title ("(الاسم الأعظم)"), or null. */
        public final String qualifier;
        /** The meaning of the title, or null. */
        public final String meaning;
        /** The supplications of this entry, in printed order. Never empty. */
        public final List<String> texts;
        /** What the book says the dua brings, or null. */
        public final String benefit;
        /** The printed footnote, or null when the book prints none. */
        public final String notes;
        public final int page;
        /** 0 when the entry is printed on a single page. */
        public final int pageEnd;

        Item(String key, int number, String group, String title, String qualifier, String meaning,
             List<String> texts, String benefit, String notes, int page, int pageEnd) {
            this.key = key;
            this.number = number;
            this.group = group;
            this.title = title;
            this.qualifier = qualifier;
            this.meaning = meaning;
            this.texts = texts;
            this.benefit = benefit;
            this.notes = notes;
            this.page = page;
            this.pageEnd = pageEnd;
        }

        /** The first supplication: what a list preview shows and what copy copies. */
        public String first() {
            return texts.get(0);
        }
    }

    /** A block on a page of front or back matter. */
    public static final class Block {
        public static final int TEXT = 0;
        public static final int VERSE = 1;
        public static final int REF = 2;
        public static final int ITEM = 3;

        public final int kind;
        /** For an ITEM: its heading ("١. دعاء ثناء وعبادة"), else null. */
        public final String label;
        public final String text;
        /** Extra lines under an ITEM (the examples of a method). */
        public final List<String> lines;

        private Block(int kind, String label, String text, List<String> lines) {
            this.kind = kind;
            this.label = label;
            this.text = text;
            this.lines = lines;
        }

        static Block text(String t) { return new Block(TEXT, null, t, new ArrayList<String>()); }
        static Block verse(String t) { return new Block(VERSE, null, t, new ArrayList<String>()); }
        static Block ref(String t) { return new Block(REF, null, t, new ArrayList<String>()); }
        static Block item(String label, String text, List<String> lines) {
            return new Block(ITEM, label, text, lines);
        }
    }

    /** A page of front or back matter, with the blocks in printed order. */
    public static final class Extra {
        public final String key;
        public final String title;
        /** True when the book prints it before the entries. */
        public final boolean before;
        public final List<Block> blocks;

        Extra(String key, String title, boolean before, List<Block> blocks) {
            this.key = key;
            this.title = title;
            this.before = before;
            this.blocks = blocks;
        }
    }

    public final String id;
    public final String title;
    /** A short label for the book switcher, from the index; falls back to the title. */
    public final String shortName;
    public final String author;
    public final String subtitle;
    public final String methodNote;
    /** The heading the book prints over its entries, or null. */
    public final String sectionHeading;
    public final List<Group> groups;
    public final List<Item> items;
    public final String appendixTitle;
    public final String appendixNote;
    public final List<Item> appendix;
    public final List<Extra> extras;

    /** The noun for one entry and for a few, e.g. "دعاء" / "أدعية". */
    public String nounOne = "دعاء";
    public String nounFew = "أدعية";

    private final Map<String, Item> byKey = new LinkedHashMap<String, Item>();

    private Book(String id, String title, String shortName, String author, String subtitle,
                 String methodNote, String sectionHeading, List<Group> groups, List<Item> items,
                 String appendixTitle, String appendixNote, List<Item> appendix, List<Extra> extras) {
        this.id = id;
        this.title = title;
        this.shortName = shortName == null || shortName.length() == 0 ? title : shortName;
        this.author = author;
        this.subtitle = subtitle;
        this.methodNote = methodNote;
        this.sectionHeading = sectionHeading;
        this.groups = groups;
        this.items = items;
        this.appendixTitle = appendixTitle;
        this.appendixNote = appendixNote;
        this.appendix = appendix;
        this.extras = extras;
        for (int i = 0; i < items.size(); i++) byKey.put(items.get(i).key, items.get(i));
        for (int i = 0; i < appendix.size(); i++) byKey.put(appendix.get(i).key, appendix.get(i));
    }

    public Book withNouns(String one, String few) {
        if (one != null && one.length() > 0) nounOne = one;
        if (few != null && few.length() > 0) nounFew = few;
        return this;
    }

    public Item item(String key) {
        return byKey.get(key);
    }

    public Item item(int number) {
        return byKey.get(String.valueOf(number));
    }

    public Group group(int order) {
        for (int i = 0; i < groups.size(); i++) if (groups.get(i).order == order) return groups.get(i);
        return null;
    }

    /** The group a numbered entry belongs to, or null. */
    public Group groupOf(int number) {
        for (int i = 0; i < groups.size(); i++) {
            Group g = groups.get(i);
            if (number >= g.first && number <= g.last) return g;
        }
        return null;
    }

    public List<Item> groupItems(Group g) {
        List<Item> out = new ArrayList<Item>();
        if (g == null) return out;
        for (int i = 0; i < items.size(); i++) {
            Item it = items.get(i);
            if (it.number >= g.first && it.number <= g.last) out.add(it);
        }
        return out;
    }

    public Extra extra(String key) {
        for (int i = 0; i < extras.size(); i++) if (extras.get(i).key.equals(key)) return extras.get(i);
        return null;
    }

    /** "١٠٠ دعاء · ١١ بابًا · ٧ في الملحق", built from what the file actually holds. */
    public String summary() {
        StringBuilder sb = new StringBuilder();
        sb.append(Num.of(items.size())).append(' ').append(Num.noun(items.size(), nounOne, nounFew));
        if (!groups.isEmpty()) sb.append(" · ").append(Num.of(groups.size())).append(" بابًا");
        if (!appendix.isEmpty()) sb.append(" · ").append(Num.of(appendix.size())).append(" في الملحق");
        return sb.toString();
    }

    public static Book parse(String id, String json) {
        return parse(id, json, null);
    }

    public static Book parse(String id, String json, String shortName) {
        Object root = Json.parse(json);
        Map<?, ?> m = obj(root, "the book");

        String title = null;
        String author = null;
        String subtitle = null;
        String method = null;
        String sectionHeading = null;
        List<Group> groups = new ArrayList<Group>();
        List<Item> items = new ArrayList<Item>();
        String appendixTitle = null;
        String appendixNote = null;
        List<Item> appendix = new ArrayList<Item>();
        List<Extra> extras = new ArrayList<Extra>();
        boolean seenEntries = false;

        for (Map.Entry<?, ?> entry : m.entrySet()) {
            String key = String.valueOf(entry.getKey());
            Object value = entry.getValue();

            if ("book_title".equals(key) || "title".equals(key)) { title = text(value, title); continue; }
            if ("author".equals(key)) { author = text(value, author); continue; }
            if ("subtitle".equals(key)) { subtitle = text(value, subtitle); continue; }
            if ("method_note".equals(key)) { method = text(value, method); continue; }
            if ("section_heading".equals(key)) { sectionHeading = text(value, sectionHeading); continue; }
            if ("sections".equals(key) || "groups".equals(key)) {
                if (value instanceof List) groups = groups((List<?>) value);
                continue;
            }
            if (isEntriesKey(key)) {
                if (value instanceof List) items = items((List<?>) value);
                seenEntries = true;
                continue;
            }
            if ("appendix".equals(key) && value instanceof Map) {
                Map<?, ?> a = (Map<?, ?>) value;
                appendixTitle = firstText(a, "title", "heading");
                appendixNote = firstText(a, "note");
                Object list = a.get("items");
                if (list instanceof List) appendix = appendix((List<?>) list);
                continue;
            }
            if (isMatterKey(key) && value instanceof Map) {
                extras.add(extra(key, (Map<?, ?>) value, !seenEntries));
            }
        }

        if (title == null) throw new IllegalArgumentException("the book has no title");
        if (items.isEmpty()) throw new IllegalArgumentException("the book file holds no entries");
        return new Book(id, title, shortName, author, subtitle, method, sectionHeading,
                groups, items, appendixTitle, appendixNote, appendix, extras);
    }

    private static boolean isEntriesKey(String key) {
        return "duas".equals(key) || "items".equals(key) || "entries".equals(key) || "names".equals(key);
    }

    private static boolean isMatterKey(String key) {
        return "intro".equals(key) || "introduction".equals(key) || "method".equals(key)
            || "benefits".equals(key) || "etiquette".equals(key) || "closing".equals(key)
            || "foreword".equals(key) || "afterword".equals(key) || "preface".equals(key);
    }

    private static String text(Object value, String fallback) {
        return value instanceof String ? (String) value : fallback;
    }

    private static List<Group> groups(List<?> raw) {
        List<Group> out = new ArrayList<Group>();
        for (Object o : raw) {
            Map<?, ?> s = obj(o, "a section");
            out.add(new Group(
                    integer(s, "order", out.size() + 1),
                    req(s, "title"),
                    integer(s, "first", 0),
                    integer(s, "last", 0),
                    integer(s, "count", 0)));
        }
        return out;
    }

    private static List<Item> items(List<?> raw) {
        List<Item> out = new ArrayList<Item>();
        for (Object o : raw) {
            Map<?, ?> d = obj(o, "an entry");
            int number = integer(d, "number", integer(d, "n", 0));
            List<String> texts = texts(d);
            if (texts.isEmpty()) throw new IllegalArgumentException("an entry has no text");
            String key = firstText(d, "key");
            if (key == null) key = number > 0 ? String.valueOf(number) : "i" + (out.size() + 1);
            out.add(new Item(key, number, firstText(d, "section"),
                    firstText(d, "title", "name"),
                    firstText(d, "qualifier"),
                    firstText(d, "meaning", "maana"),
                    texts,
                    firstText(d, "benefit", "fawaid", "virtue"),
                    firstText(d, "notes"),
                    integer(d, "page", 0),
                    integer(d, "page_end", 0)));
        }
        return out;
    }

    private static List<Item> appendix(List<?> raw) {
        List<Item> out = new ArrayList<Item>();
        for (Object o : raw) {
            Map<?, ?> d = obj(o, "an appendix item");
            List<String> texts = texts(d);
            if (texts.isEmpty()) throw new IllegalArgumentException("an appendix item has no text");
            String key = firstText(d, "key");
            if (key == null) key = "a" + (out.size() + 1);
            out.add(new Item(key, 0, firstText(d, "section"),
                    firstText(d, "title", "name"),
                    firstText(d, "qualifier"),
                    firstText(d, "meaning", "maana"),
                    texts,
                    firstText(d, "benefit", "fawaid", "virtue"),
                    firstText(d, "notes"),
                    integer(d, "page", 0),
                    integer(d, "page_end", 0)));
        }
        return out;
    }

    /** "duas": ["..",".."] or "text": ".." - whichever the file uses. */
    private static List<String> texts(Map<?, ?> d) {
        List<String> out = new ArrayList<String>();
        Object list = d.get("duas");
        if (list instanceof List) {
            for (Object o : (List<?>) list) if (o instanceof String && ((String) o).length() > 0) out.add((String) o);
        }
        if (!out.isEmpty()) return out;
        String single = firstText(d, "text", "dua", "supplication");
        if (single != null) out.add(single);
        return out;
    }

    /**
     * A page of front or back matter, read without knowing its exact keys: every
     * string becomes a paragraph (a verse keeps its own style), every list of
     * objects becomes items with their headings, and verse_ref becomes a small
     * reference line right after the verse it belongs to.
     */
    private static Extra extra(String key, Map<?, ?> m, boolean before) {
        String title = firstText(m, "heading", "title");
        List<Block> blocks = new ArrayList<Block>();
        for (Map.Entry<?, ?> e : m.entrySet()) {
            String k = String.valueOf(e.getKey());
            Object v = e.getValue();
            if ("heading".equals(k) || "title".equals(k) || "updated".equals(k)) continue;
            if ("verse_ref".equals(k)) {
                if (v instanceof String) blocks.add(Block.ref((String) v));
                continue;
            }
            if (v instanceof String) {
                if (((String) v).length() == 0) continue;
                blocks.add("verse".equals(k) ? Block.verse((String) v) : Block.text((String) v));
                continue;
            }
            if (v instanceof List) {
                for (Object o : (List<?>) v) {
                    if (o instanceof String) {
                        blocks.add(Block.text((String) o));
                        continue;
                    }
                    if (!(o instanceof Map)) continue;
                    Map<?, ?> im = (Map<?, ?>) o;
                    String label = firstText(im, "title", "name");
                    int n = integer(im, "n", 0);
                    if (label != null && n > 0) label = Num.of(n) + ". " + label;
                    List<String> lines = new ArrayList<String>();
                    Object examples = im.get("examples");
                    if (examples instanceof List) {
                        for (Object s : (List<?>) examples) if (s instanceof String) lines.add((String) s);
                    }
                    String body = firstText(im, "text", "dua", "meaning");
                    if (label == null && body == null && lines.isEmpty()) continue;
                    blocks.add(Block.item(label, body, lines));
                }
            }
        }
        return new Extra(key, title == null ? key : title, before, blocks);
    }

    // ---- reading helpers: each one names what it expected, so a bad file
    // ---- fails with a sentence instead of a ClassCastException ----

    private static String firstText(Map<?, ?> m, String... keys) {
        for (int i = 0; i < keys.length; i++) {
            Object o = m.get(keys[i]);
            if (o instanceof String && ((String) o).length() > 0) return (String) o;
        }
        return null;
    }

    private static Map<?, ?> obj(Object o, String what) {
        if (!(o instanceof Map)) throw new IllegalArgumentException(what + " is not an object");
        return (Map<?, ?>) o;
    }

    private static String req(Map<?, ?> m, String key) {
        String s = firstText(m, key);
        if (s == null) throw new IllegalArgumentException("\"" + key + "\" is missing");
        return s;
    }

    private static int integer(Map<?, ?> m, String key, int fallback) {
        Object o = m.get(key);
        if (o == null) return fallback;
        if (!(o instanceof Double)) throw new IllegalArgumentException("\"" + key + "\" is not a number");
        return (int) Math.round(((Double) o).doubleValue());
    }
}
