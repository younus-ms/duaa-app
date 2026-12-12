package com.duas100.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * The reason screen. It is deliberately plain: no palette, no book, no
 * preferences - only text and two buttons - because it has to open on a phone
 * where something else already failed.
 */
public class CrashActivity extends Activity {

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0xFFFFFFFF));
        String detail = getIntent() == null ? null : getIntent().getStringExtra("detail");
        if (detail == null || detail.trim().isEmpty()) {
            String all = Crash.last(this);
            detail = all.isEmpty() ? "مفيش أخطاء مسجلة." : all;
        }
        String where = getIntent() == null ? "" : String.valueOf(getIntent().getStringExtra("where"));

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFFFFFFFF);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        page.setPadding(dp(16), dp(28), dp(16), dp(32));
        scroll.addView(page);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("حصل خطأ في التطبيق");
        title.setTextSize(20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xFF1A1C1F);
        page.addView(title);

        TextView sub = new TextView(this);
        sub.setText("صوّر الشاشة دي وابعت الصورة. السطور اللي تحت هي السبب.");
        sub.setTextSize(14);
        sub.setTextColor(0xFF5B6270);
        sub.setPadding(0, dp(8), 0, dp(14));
        page.addView(sub);

        if (!where.isEmpty() && !"null".equals(where)) {
            TextView at = new TextView(this);
            at.setText("المكان: " + where);
            at.setTextSize(13);
            at.setTextColor(0xFF5B6270);
            page.addView(at);
        }

        TextView body = new TextView(this);
        body.setText(detail);
        body.setTextSize(13);
        body.setTypeface(Typeface.MONOSPACE);
        body.setTextColor(0xFF1A1C1F);
        body.setTextDirection(View.TEXT_DIRECTION_LTR);
        body.setGravity(Gravity.START);
        body.setPadding(dp(12), dp(12), dp(12), dp(12));
        page.addView(body);

        TextView file = new TextView(this);
        file.setText("الملف: " + Crash.path(this));
        file.setTextSize(11);
        file.setTextColor(0xFF5B6270);
        file.setPadding(0, dp(10), 0, dp(6));
        page.addView(file);

        Button copy = new Button(this);
        copy.setText("انسخ التفاصيل");
        copy.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    String text = Crash.last(CrashActivity.this);
                    cm.setPrimaryClip(ClipData.newPlainText("Duas crash", text.isEmpty() ? "مفيش أخطاء مسجلة." : text));
                    Toast.makeText(CrashActivity.this, "اتنسخ", Toast.LENGTH_SHORT).show();
                } catch (Throwable ignored) { }
            }
        });
        page.addView(withTop(copy, 10));

        Button back = new Button(this);
        back.setText("رجوع");
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        page.addView(withTop(back, 8));

        Button clear = new Button(this);
        clear.setText("امسح سجل الأخطاء");
        clear.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Crash.clear(CrashActivity.this);
                Toast.makeText(CrashActivity.this, "اتمسح", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
        page.addView(withTop(clear, 8));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private View withTop(View v, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(top);
        v.setLayoutParams(p);
        return v;
    }
}
