package com.duas100.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * A page of front or back matter: the introduction, the method, the benefits,
 * the etiquette, the closing.
 *
 * The blocks come from the book file in the order it prints them; this screen
 * only decides how each kind looks. Nothing is reordered and no sentence is
 * added.
 */
public class ReadingActivity extends Activity {

    public static final String EXTRA_BOOK = "book";
    public static final String EXTRA_EXTRA = "extra";

    private Palette p;
    private Book book;
    private Book.Extra page;
    private final java.util.List<TextView> scaled = new java.util.ArrayList<TextView>();
    private final java.util.List<Float> sizes = new java.util.ArrayList<Float>();

    @Override protected void onCreate(Bundle saved) {
        p = Palette.of(Prefs.night(this));
        setTheme(p.night ? R.style.AppThemeDark : R.style.AppThemeLight);
        super.onCreate(saved);
        try {
            Ui.window(this, p);
            Library lib = Library.load(this);
            Intent i = getIntent();
            book = lib.book(i == null ? "" : i.getStringExtra(EXTRA_BOOK));
            page = book == null ? null : book.extra(i == null ? "" : i.getStringExtra(EXTRA_EXTRA));
            if (page == null) { finish(); return; }
            build();
        } catch (Throwable t) {
            Crash.show(this, t);
        }
    }

    @Override protected void onResume() {
        super.onResume();
        if (page == null) return;
        if (Prefs.night(this) != p.night) { recreate(); return; }
        float scale = Prefs.fontScale(this);
        for (int i = 0; i < scaled.size(); i++) {
            scaled.get(i).setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, sizes.get(i) * scale);
        }
    }

    private void build() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(p.bg);
        LinearLayout root = Ui.column(this);
        root.setPadding(Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 30));
        scroll.addView(root);
        setContentView(scroll);

        root.addView(Ui.topBar(this, p, book.shortName, "رجوع"));
        root.addView(Ui.spacer(this, 16));

        TextView title = Ui.bold(this, page.title, 23, p.text);
        title.setLineSpacing(Ui.dp(this, 4), 1f);
        root.addView(title);
        root.addView(Ui.spacer(this, 12));

        float scale = Prefs.fontScale(this);
        for (int i = 0; i < page.blocks.size(); i++) {
            Book.Block b = page.blocks.get(i);
            if (b.kind == Book.Block.REF) {
                TextView ref = Ui.text(this, b.text, 11, p.dim);
                ref.setPadding(0, Ui.dp(this, 2), 0, Ui.dp(this, 10));
                root.addView(ref);
                continue;
            }
            if (b.kind == Book.Block.VERSE) {
                LinearLayout card = Ui.column(this);
                card.setBackground(Ui.box(this, p.accentSoft, 16));
                Ui.pad(card, this, 14, 14, 14, 14);
                TextView v = Ui.text(this, b.text, 18, p.text);
                v.setLineSpacing(Ui.dp(this, 8), 1f);
                card.addView(v);
                scaled.add(v); sizes.add(18f);
                LinearLayout.LayoutParams lp = Ui.wide();
                lp.bottomMargin = Ui.dp(this, 8);
                card.setLayoutParams(lp);
                root.addView(card);
                continue;
            }
            if (b.kind == Book.Block.ITEM) {
                LinearLayout card = Ui.column(this);
                card.setBackground(Ui.box(this, p.surface, 16, p.border, 1));
                Ui.pad(card, this, 14, 13, 14, 14);
                if (b.label != null) card.addView(Ui.bold(this, b.label, 15, p.accent));
                if (b.text != null) {
                    TextView t = Ui.text(this, b.text, 16, p.text);
                    t.setLineSpacing(Ui.dp(this, 6), 1f);
                    t.setPadding(0, Ui.dp(this, 6), 0, 0);
                    card.addView(t);
                    scaled.add(t); sizes.add(16f);
                }
                for (int k = 0; k < b.lines.size(); k++) {
                    TextView line = Ui.text(this, "• " + b.lines.get(k), 15, p.dim);
                    line.setLineSpacing(Ui.dp(this, 4), 1f);
                    line.setPadding(0, Ui.dp(this, 6), 0, 0);
                    card.addView(line);
                    scaled.add(line); sizes.add(15f);
                }
                LinearLayout.LayoutParams lp = Ui.wide();
                lp.bottomMargin = Ui.dp(this, 8);
                card.setLayoutParams(lp);
                root.addView(card);
                continue;
            }
            TextView t = Ui.text(this, b.text, 16, p.text);
            t.setLineSpacing(Ui.dp(this, 7), 1f);
            t.setGravity(Gravity.START);
            t.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 10));
            root.addView(t);
            scaled.add(t); sizes.add(16f);
        }
        onResume();
    }
}
