package com.duas100.app;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The few view helpers every screen shares.
 *
 * All screens are built in code rather than in XML layouts, so the colours, the
 * font size and the right-to-left direction come from one place and cannot
 * disagree with each other. Every root view is given an explicit RTL layout
 * direction, which is what puts the first child on the right and flips START
 * and END with it.
 */
public final class Ui {

    private Ui() { }

    public static int dp(Activity a, float value) {
        return Math.round(value * a.getResources().getDisplayMetrics().density);
    }

    public static LinearLayout column(Activity a) {
        LinearLayout l = new LinearLayout(a);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return l;
    }

    public static LinearLayout row(Activity a) {
        LinearLayout l = new LinearLayout(a);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    public static TextView text(Activity a, CharSequence s, float sp, int color) {
        TextView t = new TextView(a);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        t.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        return t;
    }

    public static TextView bold(Activity a, CharSequence s, float sp, int color) {
        TextView t = text(a, s, sp, color);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    public static GradientDrawable box(Activity a, int fill, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(fill);
        d.setCornerRadius(dp(a, radiusDp));
        return d;
    }

    public static GradientDrawable box(Activity a, int fill, float radiusDp, int stroke, float strokeDp) {
        GradientDrawable d = box(a, fill, radiusDp);
        d.setStroke(dp(a, strokeDp), stroke);
        return d;
    }

    public static void pad(View v, Activity a, float l, float t, float r, float b) {
        v.setPadding(dp(a, l), dp(a, t), dp(a, r), dp(a, b));
    }

    public static LinearLayout.LayoutParams wide() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    public static LinearLayout.LayoutParams weighted() {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
    }

    public static View spacer(Activity a, float heightDp) {
        View v = new View(a);
        v.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(a, heightDp)));
        return v;
    }

    /** A small rounded button made of text; no widget chrome, so it matches the page. */
    public static TextView button(Activity a, Palette p, CharSequence label, float sp) {
        TextView t = bold(a, label, sp, p.accent);
        t.setGravity(Gravity.CENTER);
        t.setBackground(box(a, p.chip, 12, p.border, 1));
        pad(t, a, 14, 9, 14, 9);
        t.setClickable(true);
        t.setFocusable(true);
        return t;
    }

    /** A small count badge, like "٥" beside a section title. */
    public static TextView badge(Activity a, Palette p, CharSequence label) {
        TextView t = bold(a, label, 12, p.accent);
        t.setGravity(Gravity.CENTER);
        t.setBackground(box(a, p.accentSoft, 10));
        pad(t, a, 9, 3, 9, 3);
        return t;
    }

    /** The status bar and navigation bar follow the page, and so do their icons. */
    public static void window(Activity a, Palette p) {
        Window w = a.getWindow();
        w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(p.bg));
        if (Build.VERSION.SDK_INT >= 21) {
            w.setStatusBarColor(p.bg);
            w.setNavigationBarColor(p.bg);
        }
        if (Build.VERSION.SDK_INT >= 23) {
            int flags = a.getWindow().getDecorView().getSystemUiVisibility();
            if (p.night) flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            else flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            a.getWindow().getDecorView().setSystemUiVisibility(flags);
        }
    }

    /** A screen's own top bar: a back control on the right, the title beside it. */
    public static LinearLayout topBar(final Activity a, Palette p, String title, String backLabel) {
        LinearLayout bar = row(a);
        TextView back = button(a, p, backLabel, 13);
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { a.finish(); }
        });
        bar.addView(back);
        TextView t = bold(a, title, 15, p.dim);
        t.setLayoutParams(weighted());
        t.setPadding(dp(a, 12), 0, dp(a, 6), 0);
        bar.addView(t);
        return bar;
    }
}
