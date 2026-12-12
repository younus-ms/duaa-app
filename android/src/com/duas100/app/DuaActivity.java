package com.duas100.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * One entry, at the size the reader chose.
 *
 * The Arabic is shown exactly as the book file holds it: no stripping, no
 * rewriting, no "cleaning" of the tashkeel. An entry may carry more than one
 * supplication (a name of Allah has several); each is printed in its own card
 * and none is merged into another.
 */
public class DuaActivity extends Activity {

    public static final String EXTRA_BOOK = "book";
    public static final String EXTRA_KEY = "key";

    private Palette p;
    private Book book;
    private Book.Item item;
    private final List<TextView> bodies = new ArrayList<TextView>();
    private TextView benefit;
    private TextView notes;
    private TextView favButton;

    @Override protected void onCreate(Bundle saved) {
        p = Palette.of(Prefs.night(this));
        setTheme(p.night ? R.style.AppThemeDark : R.style.AppThemeLight);
        super.onCreate(saved);
        try {
            Ui.window(this, p);
            Library lib = Library.load(this);
            Intent i = getIntent();
            book = lib.book(i == null ? "" : i.getStringExtra(EXTRA_BOOK));
            item = book == null ? null : book.item(i == null ? "" : i.getStringExtra(EXTRA_KEY));
            if (item == null) {
                finish();
                return;
            }
            build();
        } catch (Throwable t) {
            Crash.show(this, t);
        }
    }

    @Override protected void onResume() {
        super.onResume();
        if (item == null) return;
        if (Prefs.night(this) != p.night) recreate();
        else if (!bodies.isEmpty()) applyFont();
    }

    private void build() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(p.bg);
        LinearLayout page = Ui.column(this);
        page.setPadding(Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 30));
        scroll.addView(page);
        setContentView(scroll);

        String where = item.group == null ? book.shortName : item.group;
        page.addView(Ui.topBar(this, p, where, "رجوع"));
        page.addView(Ui.spacer(this, 16));

        if (item.title != null) {
            TextView title = Ui.bold(this, item.title, 23, p.text);
            title.setLineSpacing(Ui.dp(this, 4), 1f);
            page.addView(title);
            if (item.qualifier != null) {
                TextView q = Ui.text(this, item.qualifier, 13, p.dim);
                q.setPadding(0, Ui.dp(this, 4), 0, 0);
                page.addView(q);
            }
            page.addView(Ui.spacer(this, 6));
        }
        if (item.meaning != null) {
            TextView meaning = Ui.text(this, item.meaning, 15, p.dim);
            meaning.setLineSpacing(Ui.dp(this, 4), 1f);
            page.addView(meaning);
            page.addView(Ui.spacer(this, 10));
        }

        LinearLayout meta = Ui.row(this);
        if (item.number > 0) {
            meta.addView(Ui.badge(this, p, (book.groups.isEmpty() ? "" : "الدعاء ") + Num.of(item.number)));
        } else {
            meta.addView(Ui.badge(this, p, "من الملحق"));
        }
        String pages = Num.pages(item.page, item.pageEnd);
        if (pages.length() > 0) {
            TextView pg = Ui.text(this, "صفحة " + pages, 11, p.dim);
            pg.setPadding(Ui.dp(this, 10), 0, 0, 0);
            meta.addView(pg);
        }
        page.addView(meta);
        page.addView(Ui.spacer(this, 14));

        for (int i = 0; i < item.texts.size(); i++) {
            LinearLayout card = Ui.column(this);
            card.setBackground(Ui.box(this, p.surface, 18, p.border, 1));
            Ui.pad(card, this, 16, 18, 16, 20);
            TextView body = Ui.text(this, item.texts.get(i), 21, p.text);
            body.setLineSpacing(Ui.dp(this, 12), 1f);
            body.setGravity(Gravity.START);
            card.addView(body);
            bodies.add(body);
            LinearLayout.LayoutParams lp = Ui.wide();
            lp.bottomMargin = Ui.dp(this, 12);
            card.setLayoutParams(lp);
            page.addView(card);
        }

        if (item.benefit != null) {
            LinearLayout card = Ui.column(this);
            card.setBackground(Ui.box(this, p.accentSoft, 18));
            Ui.pad(card, this, 16, 14, 16, 16);
            card.addView(Ui.bold(this, "الفائدة", 12, p.accent));
            benefit = Ui.text(this, item.benefit, 15, p.text);
            benefit.setLineSpacing(Ui.dp(this, 6), 1f);
            benefit.setPadding(0, Ui.dp(this, 6), 0, 0);
            card.addView(benefit);
            LinearLayout.LayoutParams lp = Ui.wide();
            lp.bottomMargin = Ui.dp(this, 12);
            card.setLayoutParams(lp);
            page.addView(card);
        }

        if (item.notes != null && item.notes.trim().length() > 0) {
            LinearLayout card = Ui.column(this);
            card.setBackground(Ui.box(this, p.chip, 18));
            Ui.pad(card, this, 16, 12, 16, 14);
            card.addView(Ui.bold(this, "حاشية", 12, p.dim));
            notes = Ui.text(this, item.notes, 13, p.dim);
            notes.setLineSpacing(Ui.dp(this, 5), 1f);
            notes.setPadding(0, Ui.dp(this, 5), 0, 0);
            card.addView(notes);
            page.addView(card);
        }

        page.addView(Ui.spacer(this, 18));
        page.addView(actions());
        applyFont();
    }

    private LinearLayout actions() {
        LinearLayout bar = Ui.row(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);

        favButton = Ui.button(this, p, "", 13);
        paintFavourite();
        favButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Prefs.toggleFav(DuaActivity.this, book.id, item.key);
                paintFavourite();
            }
        });
        bar.addView(favButton);

        TextView copy = Ui.button(this, p, "انسخ", 13);
        copy.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { copyText(); }
        });
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.leftMargin = Ui.dp(DuaActivity.this, 8);
        copy.setLayoutParams(clp);
        bar.addView(copy);

        View gap = new View(this);
        gap.setLayoutParams(Ui.weighted());
        bar.addView(gap);

        TextView minus = Ui.button(this, p, "أ−", 15);
        minus.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Prefs.stepFont(DuaActivity.this, -1);
                applyFont();
            }
        });
        bar.addView(minus);

        TextView plus = Ui.button(this, p, "أ+", 15);
        plus.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Prefs.stepFont(DuaActivity.this, 1);
                applyFont();
            }
        });
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        plp.leftMargin = Ui.dp(this, 8);
        plus.setLayoutParams(plp);
        bar.addView(plus);
        return bar;
    }

    private void paintFavourite() {
        boolean on = Prefs.isFav(this, book.id, item.key);
        favButton.setText(on ? "في المفضلة ★" : "أضف للمفضلة ☆");
        favButton.setTextColor(on ? p.gold : p.accent);
        favButton.setBackground(Ui.box(this, on ? p.accentSoft : p.chip, 12, p.border, 1));
    }

    private void applyFont() {
        float scale = Prefs.fontScale(this);
        for (int i = 0; i < bodies.size(); i++) {
            bodies.get(i).setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 21 * scale);
        }
        if (benefit != null) benefit.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 15 * scale);
        if (notes != null) notes.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13 * scale);
    }

    private void copyText() {
        try {
            StringBuilder sb = new StringBuilder();
            if (item.title != null) sb.append(item.title).append('\n');
            for (int i = 0; i < item.texts.size(); i++) {
                if (i > 0) sb.append("\n\n");
                sb.append(item.texts.get(i));
            }
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText(book.title, sb.toString()));
            Toast.makeText(this, "اتنسخ", Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) { }
    }
}
