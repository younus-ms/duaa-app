package com.duas100.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * A list of entries: one chapter of a book, the appendix, or the favourites.
 *
 * One screen serves all three because the rows are the same row. The favourites
 * mode reads the saved set and walks every book in the library, so a favourite
 * from the second book sits beside one from the first.
 */
public class SectionActivity extends Activity {

    public static final String EXTRA_BOOK = "book";
    public static final String EXTRA_MODE = "mode";
    public static final String EXTRA_GROUP = "group";
    public static final String EXTRA_TITLE = "title";

    private Palette p;
    private Library lib;
    private Book book;
    private String mode = "group";
    private int groupOrder;
    private String screenTitle = "";
    private float builtScale = 1f;

    @Override protected void onCreate(Bundle saved) {
        p = Palette.of(Prefs.night(this));
        setTheme(p.night ? R.style.AppThemeDark : R.style.AppThemeLight);
        super.onCreate(saved);
        try {
            Ui.window(this, p);
            lib = Library.load(this);
            Intent i = getIntent();
            String bookId = i == null ? "" : i.getStringExtra(EXTRA_BOOK);
            mode = i == null ? "group" : String.valueOf(i.getStringExtra(EXTRA_MODE));
            groupOrder = i == null ? 0 : i.getIntExtra(EXTRA_GROUP, 0);
            screenTitle = i == null ? "" : String.valueOf(i.getStringExtra(EXTRA_TITLE));
            book = lib.book(bookId);
            builtScale = Prefs.fontScale(this);
            build();
        } catch (Throwable t) {
            Crash.show(this, t);
        }
    }

    @Override protected void onResume() {
        super.onResume();
        if (book == null) return;
        if (Math.abs(Prefs.fontScale(this) - builtScale) > 0.001f || Prefs.night(this) != p.night) recreate();
    }

    private void build() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(p.bg);
        LinearLayout page = Ui.column(this);
        page.setPadding(Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 30));
        scroll.addView(page);
        setContentView(scroll);

        page.addView(Ui.topBar(this, p, screenTitle, "رجوع"));
        page.addView(Ui.spacer(this, 14));

        if (book == null) {
            page.addView(Ui.text(this, "مفيش كتاب.", 15, p.dim));
            return;
        }

        List<Book.Item> items;
        String note = null;
        boolean showBook = false;

        if ("favs".equals(mode)) {
            items = new ArrayList<Book.Item>();
            List<Book> owners = new ArrayList<Book>();
            for (int b = 0; b < lib.books.size(); b++) {
                Book bk = lib.books.get(b);
                for (int i = 0; i < bk.items.size(); i++) {
                    if (Prefs.isFav(this, bk.id, bk.items.get(i).key)) {
                        items.add(bk.items.get(i));
                        owners.add(bk);
                    }
                }
                for (int i = 0; i < bk.appendix.size(); i++) {
                    if (Prefs.isFav(this, bk.id, bk.appendix.get(i).key)) {
                        items.add(bk.appendix.get(i));
                        owners.add(bk);
                    }
                }
            }
            showBook = lib.books.size() > 1;
            buildFavourites(page, items, owners, showBook);
            return;
        }

        if ("all".equals(mode)) {
            items = book.items;
        } else if ("appendix".equals(mode)) {
            items = book.appendix;
            note = book.appendixNote;
        } else {
            Book.Group g = book.group(groupOrder);
            items = book.groupItems(g);
            if (g != null) screenTitle = g.title;
        }

        TextView count = Ui.text(this, Num.of(items.size()) + " " + Num.noun(items.size(), book.nounOne, book.nounFew), 12, p.dim);
        page.addView(count);
        if (note != null) {
            TextView n = Ui.text(this, note, 12, p.dim);
            n.setLineSpacing(Ui.dp(this, 3), 1f);
            n.setPadding(0, Ui.dp(this, 6), 0, 0);
            page.addView(n);
        }
        page.addView(Ui.spacer(this, 12));

        if (items.isEmpty()) {
            page.addView(Ui.text(this, "مفيش حاجة هنا.", 15, p.dim));
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            page.addView(itemRow(book, items.get(i), false));
        }
    }

    private void buildFavourites(LinearLayout page, List<Book.Item> items, List<Book> owners, boolean showBook) {
        TextView count = Ui.text(this, items.isEmpty() ? "لسه مفيش مفضلة" : Num.of(items.size()) + " في المفضلة", 12, p.dim);
        page.addView(count);
        page.addView(Ui.spacer(this, 12));
        if (items.isEmpty()) {
            TextView empty = Ui.text(this, "افتح أي دعاء واضغط «أضف للمفضلة» وهتلاقيه هنا.", 15, p.dim);
            empty.setLineSpacing(Ui.dp(this, 4), 1f);
            page.addView(empty);
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            page.addView(itemRow(owners.get(i), items.get(i), showBook));
        }
    }

    private LinearLayout itemRow(final Book owner, final Book.Item item, boolean showBook) {
        LinearLayout card = Ui.row(this);
        card.setBackground(Ui.box(this, p.surface, 16, p.border, 1));
        Ui.pad(card, this, 12, 12, 12, 12);
        card.setClickable(true);
        card.setFocusable(true);
        card.setGravity(Gravity.TOP);
        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { open(owner, item); }
        });

        if (item.number > 0) {
            TextView badge = Ui.bold(this, Num.of(item.number), 13, p.accent);
            badge.setGravity(Gravity.CENTER);
            badge.setBackground(Ui.box(this, p.accentSoft, 10));
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(Ui.dp(this, 38), Ui.dp(this, 28));
            blp.leftMargin = Ui.dp(this, 8);
            badge.setLayoutParams(blp);
            card.addView(badge);
        }

        LinearLayout body = Ui.column(this);
        body.setLayoutParams(Ui.weighted());

        if (item.title != null) {
            TextView t = Ui.bold(this, item.title, 16, p.text);
            body.addView(t);
        }
        TextView preview = Ui.text(this, item.first(), 16 * Prefs.fontScale(this), p.text);
        preview.setMaxLines(item.number > 0 ? 2 : 3);
        preview.setEllipsize(TextUtils.TruncateAt.END);
        preview.setLineSpacing(Ui.dp(this, 5), 1f);
        body.addView(preview);

        if (showBook) {
            TextView from = Ui.text(this, owner.shortName, 11, p.dim);
            from.setPadding(0, Ui.dp(this, 5), 0, 0);
            body.addView(from);
        }
        card.addView(body);

        if (Prefs.isFav(this, owner.id, item.key)) {
            TextView star = Ui.text(this, "★", 15, p.gold);
            star.setPadding(Ui.dp(this, 8), 0, 0, 0);
            card.addView(star);
        }

        LinearLayout.LayoutParams lp = Ui.wide();
        lp.bottomMargin = Ui.dp(this, 8);
        card.setLayoutParams(lp);
        return card;
    }

    private void open(Book owner, Book.Item item) {
        Intent i = new Intent(this, DuaActivity.class);
        i.putExtra(DuaActivity.EXTRA_BOOK, owner.id);
        i.putExtra(DuaActivity.EXTRA_KEY, item.key);
        startActivity(i);
    }
}
