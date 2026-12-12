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
 * The home screen: the library, the book's chapters, search and favourites.
 *
 * It is also the launcher, so this is the screen that proves the app opens. If
 * the books cannot be read, the screen says so in Arabic and shows the reason
 * instead of closing.
 */
public class MainActivity extends Activity {

    private Palette p;
    private Library lib;
    private Book book;
    private TextView favCountView;
    private float builtScale = 1f;

    @Override protected void onCreate(Bundle saved) {
        p = Palette.of(Prefs.night(this));
        setTheme(p.night ? R.style.AppThemeDark : R.style.AppThemeLight);
        super.onCreate(saved);
        try {
            Ui.window(this, p);
            lib = Library.load(this);
            book = lib.book(Prefs.book(this));
            if (book != null && !book.id.equals(Prefs.book(this))) Prefs.setBook(this, book.id);
            builtScale = Prefs.fontScale(this);
            build();
        } catch (Throwable t) {
            Crash.show(this, t);
        }
    }

    @Override protected void onResume() {
        super.onResume();
        if (book == null) return;
        boolean scaleChanged = Math.abs(Prefs.fontScale(this) - builtScale) > 0.001f;
        boolean nightChanged = Prefs.night(this) != p.night;
        if (scaleChanged || nightChanged) {
            recreate();
            return;
        }
        if (favCountView != null) favCountView.setText(Num.of(Prefs.favCount(this)));
    }

    private void build() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(p.bg);
        scroll.setFillViewport(true);
        LinearLayout page = Ui.column(this);
        page.setPadding(Ui.dp(this, 18), Ui.dp(this, 20), Ui.dp(this, 18), Ui.dp(this, 30));
        scroll.addView(page);
        setContentView(scroll);

        if (book == null) {
            page.addView(Ui.bold(this, "مفيش كتاب", 22, p.text));
            page.addView(Ui.spacer(this, 10));
            page.addView(Ui.text(this, "التطبيق ملقاش ملف الكتاب في الأصول.", 15, p.dim));
            addWarnings(page);
            return;
        }

        if (lib.books.size() > 1) {
            page.addView(switcher());
            page.addView(Ui.spacer(this, 16));
        }

        TextView title = Ui.bold(this, book.title, 25, p.text);
        title.setLineSpacing(Ui.dp(this, 4), 1f);
        page.addView(title);

        if (book.author != null) {
            TextView author = Ui.text(this, book.author, 13, p.dim);
            author.setPadding(0, Ui.dp(this, 6), 0, 0);
            page.addView(author);
        }
        if (book.subtitle != null) {
            TextView sub = Ui.text(this, book.subtitle, 13, p.dim);
            sub.setLineSpacing(Ui.dp(this, 3), 1f);
            sub.setPadding(0, Ui.dp(this, 6), 0, 0);
            page.addView(sub);
        }
        TextView summary = Ui.text(this, book.summary(), 12, p.dim);
        summary.setPadding(0, Ui.dp(this, 4), 0, 0);
        page.addView(summary);

        page.addView(Ui.spacer(this, 16));
        page.addView(searchBar());
        page.addView(Ui.spacer(this, 10));

        LinearLayout favs = linkRow("المفضلة", Num.of(Prefs.favCount(this)), new View.OnClickListener() {
            @Override public void onClick(View v) { openList("favs", 0, "المفضلة"); }
        });
        favCountView = (TextView) favs.getChildAt(1);
        page.addView(favs);

        page.addView(Ui.spacer(this, 20));

        // Front matter the book prints before its entries: the introduction.
        for (int i = 0; i < book.extras.size(); i++) {
            final Book.Extra ex = book.extras.get(i);
            if (!ex.before) continue;
            page.addView(linkRow(ex.title, null, new View.OnClickListener() {
                @Override public void onClick(View v) { openExtra(ex); }
            }));
        }

        if (book.groups.isEmpty()) {
            // A book of names has no chapters: one row opens the whole list.
            String label = book.sectionHeading == null ? "كل الكتاب" : book.sectionHeading;
            page.addView(linkRow(label, Num.of(book.items.size()), new View.OnClickListener() {
                @Override public void onClick(View v) { openList("all", 0, label); }
            }));
        } else {
            TextView chapters = Ui.bold(this, "الأبواب", 12, p.dim);
            chapters.setLetterSpacing(0.08f);
            page.addView(chapters);
            page.addView(Ui.spacer(this, 8));

            for (int i = 0; i < book.groups.size(); i++) {
                final Book.Group g = book.groups.get(i);
                page.addView(linkRow(g.title, Num.of(book.groupItems(g).size()), new View.OnClickListener() {
                    @Override public void onClick(View v) { openList("group", g.order, g.title); }
                }));
            }

            if (!book.appendix.isEmpty()) {
                String label = book.appendixTitle == null ? "الملحق" : book.appendixTitle;
                page.addView(linkRow(label, Num.of(book.appendix.size()), new View.OnClickListener() {
                    @Override public void onClick(View v) { openList("appendix", 0, "الملحق"); }
                }));
            }
        }

        // Back matter: method, benefits, etiquette, closing.
        boolean anyAfter = false;
        for (int i = 0; i < book.extras.size(); i++) if (!book.extras.get(i).before) anyAfter = true;
        if (anyAfter) {
            page.addView(Ui.spacer(this, 20));
            TextView more = Ui.bold(this, "من الكتاب", 12, p.dim);
            more.setLetterSpacing(0.08f);
            page.addView(more);
            page.addView(Ui.spacer(this, 8));
            for (int i = 0; i < book.extras.size(); i++) {
                final Book.Extra ex = book.extras.get(i);
                if (ex.before) continue;
                page.addView(linkRow(ex.title, null, new View.OnClickListener() {
                    @Override public void onClick(View v) { openExtra(ex); }
                }));
            }
        }

        page.addView(Ui.spacer(this, 18));
        page.addView(fontCard());
        page.addView(Ui.spacer(this, 8));
        page.addView(nightCard());
        page.addView(Ui.spacer(this, 22));

        TextView about = Ui.text(this, "بيشتغل من غير إنترنت. مفيش إعلانات، ولا تتبّع، ولا تحليلات، ولا أذونات شبكة.",
                12, p.dim);
        about.setLineSpacing(Ui.dp(this, 3), 1f);
        page.addView(about);
        TextView version = Ui.text(this, "الإصدار " + Num.digits(versionName()), 11, p.dim);
        version.setPadding(0, Ui.dp(this, 8), 0, 0);
        page.addView(version);

        addWarnings(page);
    }

    private void addWarnings(LinearLayout page) {
        if (lib == null) return;
        for (int i = 0; i < lib.warnings.size(); i++) {
            TextView w = Ui.text(this, lib.warnings.get(i), 12, p.gold);
            w.setPadding(0, Ui.dp(this, 10), 0, 0);
            page.addView(w);
        }
    }

    /** One chip per book, so a second book is a tap away and not a new screen. */
    private LinearLayout switcher() {
        LinearLayout bar = Ui.row(this);
        for (int i = 0; i < lib.books.size(); i++) {
            final Book b = lib.books.get(i);
            boolean on = b.id.equals(book.id);
            TextView chip = Ui.bold(this, b.shortName, 13, on ? p.surface : p.dim);
            chip.setGravity(Gravity.CENTER);
            chip.setBackground(Ui.box(this, on ? p.accent : p.chip, 14, p.border, 1));
            Ui.pad(chip, this, 14, 9, 14, 9);
            chip.setClickable(true);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Prefs.setBook(MainActivity.this, b.id);
                    recreate();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.leftMargin = Ui.dp(this, 8);
            chip.setLayoutParams(lp);
            bar.addView(chip);
        }
        return bar;
    }

    private LinearLayout searchBar() {
        LinearLayout search = Ui.row(this);
        search.setBackground(Ui.box(this, p.surface, 16, p.border, 1));
        Ui.pad(search, this, 14, 13, 14, 13);
        search.setClickable(true);
        TextView hint = Ui.text(this, "ابحث في كل الكتب…", 15, p.dim);
        hint.setLayoutParams(Ui.weighted());
        search.addView(hint);
        search.addView(Ui.bold(this, "بحث", 13, p.accent));
        search.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, SearchActivity.class));
            }
        });
        return search;
    }

    /** A tappable card: title on the right, a count and a chevron on the left. */
    private LinearLayout linkRow(String title, String meta, View.OnClickListener click) {
        LinearLayout card = Ui.row(this);
        card.setBackground(Ui.box(this, p.surface, 16, p.border, 1));
        Ui.pad(card, this, 14, 13, 14, 13);
        card.setClickable(true);
        card.setFocusable(true);
        card.setOnClickListener(click);

        TextView t = Ui.bold(this, title, 15, p.text);
        t.setLayoutParams(Ui.weighted());
        t.setLineSpacing(Ui.dp(this, 3), 1f);
        card.addView(t);

        if (meta != null) card.addView(Ui.badge(this, p, meta));
        TextView chevron = Ui.text(this, "‹", 22, p.dim);
        chevron.setGravity(Gravity.CENTER);
        chevron.setPadding(Ui.dp(this, 10), 0, 0, 0);
        card.addView(chevron);

        LinearLayout.LayoutParams lp = Ui.wide();
        lp.bottomMargin = Ui.dp(this, 8);
        card.setLayoutParams(lp);
        return card;
    }

    private LinearLayout fontCard() {
        LinearLayout card = Ui.row(this);
        card.setBackground(Ui.box(this, p.surface, 16, p.border, 1));
        Ui.pad(card, this, 14, 12, 14, 12);

        TextView label = Ui.bold(this, "حجم الخط", 14, p.text);
        label.setLayoutParams(Ui.weighted());
        card.addView(label);

        final TextView minus = Ui.button(this, p, "أ−", 16);
        minus.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Prefs.stepFont(MainActivity.this, -1);
                recreate();
            }
        });
        card.addView(minus);

        TextView value = Ui.bold(this, Prefs.fontPercent(this), 12, p.dim);
        value.setPadding(Ui.dp(this, 10), 0, Ui.dp(this, 10), 0);
        card.addView(value);

        final TextView plus = Ui.button(this, p, "أ+", 16);
        plus.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Prefs.stepFont(MainActivity.this, 1);
                recreate();
            }
        });
        card.addView(plus);
        return card;
    }

    private LinearLayout nightCard() {
        LinearLayout card = Ui.row(this);
        card.setBackground(Ui.box(this, p.surface, 16, p.border, 1));
        Ui.pad(card, this, 14, 12, 14, 12);

        TextView label = Ui.bold(this, "الوضع الليلي", 14, p.text);
        label.setLayoutParams(Ui.weighted());
        card.addView(label);

        TextView toggle = Ui.button(this, p, p.night ? "مفتوح" : "مقفول", 13);
        toggle.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Prefs.setNight(MainActivity.this, !Prefs.night(MainActivity.this));
                recreate();
            }
        });
        card.addView(toggle);
        return card;
    }

    private String versionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Throwable ignored) {
            return "";
        }
    }

    private void openExtra(Book.Extra ex) {
        Intent i = new Intent(this, ReadingActivity.class);
        i.putExtra(ReadingActivity.EXTRA_BOOK, book.id);
        i.putExtra(ReadingActivity.EXTRA_EXTRA, ex.key);
        startActivity(i);
    }

    private void openList(String mode, int group, String title) {
        Intent i = new Intent(this, SectionActivity.class);
        i.putExtra(SectionActivity.EXTRA_BOOK, book.id);
        i.putExtra(SectionActivity.EXTRA_MODE, mode);
        i.putExtra(SectionActivity.EXTRA_GROUP, group);
        i.putExtra(SectionActivity.EXTRA_TITLE, title);
        startActivity(i);
    }
}
