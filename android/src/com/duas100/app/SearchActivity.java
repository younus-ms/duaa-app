package com.duas100.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

/**
 * Search across every book in the library.
 *
 * Typing ignores tashkeel and the shapes of alef, hamza, yaa and taa marbuta,
 * so a reader can type "اللهم اني اسالك الجنة" and get
 * "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْجَنَّةَ". Every word of the query must appear
 * in the entry, in any order.
 */
public class SearchActivity extends Activity {

    public static final String EXTRA_QUERY = "q";

    private Palette p;
    private Library lib;
    private EditText input;
    private LinearLayout results;
    private TextView status;
    private float builtScale = 1f;

    @Override protected void onCreate(Bundle saved) {
        p = Palette.of(Prefs.night(this));
        setTheme(p.night ? R.style.AppThemeDark : R.style.AppThemeLight);
        super.onCreate(saved);
        try {
            Ui.window(this, p);
            lib = Library.load(this);
            builtScale = Prefs.fontScale(this);
            build();
        } catch (Throwable t) {
            Crash.show(this, t);
        }
    }

    @Override protected void onResume() {
        super.onResume();
        if (Math.abs(Prefs.fontScale(this) - builtScale) > 0.001f || Prefs.night(this) != p.night) {
            recreate();
        }
    }

    private void build() {
        LinearLayout root = Ui.column(this);
        root.setBackgroundColor(p.bg);
        setContentView(root);

        LinearLayout header = Ui.column(this);
        header.setPadding(Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 18), Ui.dp(this, 10));
        root.addView(header);

        header.addView(Ui.topBar(this, p, "بحث في المكتبة", "رجوع"));
        header.addView(Ui.spacer(this, 14));

        input = new EditText(this);
        input.setHint("اكتب كلمة من الدعاء…");
        input.setHintTextColor(p.dim);
        input.setTextColor(p.text);
        input.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 16);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        input.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        input.setTextDirection(View.TEXT_DIRECTION_RTL);
        input.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        input.setBackground(Ui.box(this, p.surface, 14, p.border, 1));
        Ui.pad(input, this, 14, 11, 14, 11);
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { render(s.toString()); }
        });
        header.addView(input);

        status = Ui.text(this, "بدون تشكيل: الكلمة تتنطق زي ما هي.", 12, p.dim);
        status.setPadding(0, Ui.dp(this, 10), 0, 0);
        header.addView(status);

        ScrollView scroll = new ScrollView(this);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        results = Ui.column(this);
        results.setPadding(Ui.dp(this, 18), Ui.dp(this, 4), Ui.dp(this, 18), Ui.dp(this, 30));
        scroll.addView(results);
        root.addView(scroll);

        String prefill = getIntent() == null ? null : getIntent().getStringExtra(EXTRA_QUERY);
        if (prefill != null && prefill.length() > 0) {
            input.setText(prefill);
            input.setSelection(prefill.length());
            // opened with a query already in it (a test, or a word handed over):
            // do not cover the results with the keyboard
            input.clearFocus();
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
            android.view.inputmethod.InputMethodManager imm =
                    (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
        } else {
            input.requestFocus();
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        render(input.getText().toString());
    }

    private void render(String query) {
        results.removeAllViews();
        if (query.trim().length() == 0) {
            status.setText("بدون تشكيل: الكلمة تتنطق زي ما هي.");
            return;
        }
        List<Search.Hit> hits = Search.findAll(lib.books, query);
        if (hits.isEmpty()) {
            status.setText("مفيش نتائج");
            TextView none = Ui.text(this, "جرّب كلمة أقصر، أو كلمة من غير التشكيل.", 14, p.dim);
            none.setLineSpacing(Ui.dp(this, 4), 1f);
            results.addView(none);
            return;
        }
        status.setText("النتائج: " + Num.of(hits.size()));
        for (int i = 0; i < hits.size(); i++) results.addView(hitRow(hits.get(i)));
    }

    private LinearLayout hitRow(final Search.Hit hit) {
        LinearLayout card = Ui.row(this);
        card.setBackground(Ui.box(this, p.surface, 16, p.border, 1));
        Ui.pad(card, this, 13, 12, 13, 13);
        card.setClickable(true);
        card.setFocusable(true);
        card.setGravity(Gravity.TOP);
        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Intent i = new Intent(SearchActivity.this, DuaActivity.class);
                i.putExtra(DuaActivity.EXTRA_BOOK, hit.book.id);
                i.putExtra(DuaActivity.EXTRA_KEY, hit.item.key);
                startActivity(i);
            }
        });

        LinearLayout body = Ui.column(this);
        body.setLayoutParams(Ui.weighted());

        LinearLayout meta = Ui.row(this);
        if (hit.item.number > 0) meta.addView(Ui.bold(this, "الدعاء " + Num.of(hit.item.number), 12, p.accent));
        else meta.addView(Ui.bold(this, "من الملحق", 12, p.accent));
        if (lib.books.size() > 1) {
            TextView from = Ui.text(this, hit.book.shortName, 11, p.dim);
            from.setPadding(Ui.dp(this, 8), 0, 0, 0);
            meta.addView(from);
        }
        body.addView(meta);

        if (hit.item.title != null) {
            TextView t = Ui.bold(this, hit.item.title, 16, p.text);
            t.setPadding(0, Ui.dp(this, 5), 0, 0);
            body.addView(t);
        }

        TextView preview = Ui.text(this, hit.item.first(), 15 * Prefs.fontScale(this), p.text);
        preview.setMaxLines(3);
        preview.setEllipsize(TextUtils.TruncateAt.END);
        preview.setLineSpacing(Ui.dp(this, 5), 1f);
        preview.setPadding(0, Ui.dp(this, 6), 0, 0);
        body.addView(preview);
        card.addView(body);

        if (Prefs.isFav(this, hit.book.id, hit.item.key)) {
            TextView star = Ui.text(this, "★", 15, p.gold);
            star.setPadding(Ui.dp(this, 8), 0, 0, 0);
            card.addView(star);
        }

        LinearLayout.LayoutParams lp = Ui.wide();
        lp.bottomMargin = Ui.dp(this, 8);
        card.setLayoutParams(lp);
        return card;
    }
}
