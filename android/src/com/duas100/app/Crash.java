package com.duas100.app;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * The safety net under every screen.
 *
 * A phone is not an emulator: a screen that opens on API 25 can fail on a newer
 * release, and "the app closed" tells nobody anything. So every screen wraps its
 * own start-up, and the app keeps one handler for whatever escapes a tap:
 *
 *   - the exception type, its message and the first stack frames go to
 *     crash.txt in the app's own files folder, append-only
 *   - the same text is shown on a plain screen with a copy button, so a photo
 *     of the phone is enough to name the cause
 *
 * Nothing here reads the book, the preferences or the clipboard: the reporter
 * must not be able to fail for the reason it is reporting.
 */
final class Crash {

    private static final String FILE = "crash.txt";
    private static final int MAX_SHOWN = 8000;

    private Crash() { }

    static void install(final Context context) {
        final Context c = context.getApplicationContext();
        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override public void uncaughtException(Thread thread, Throwable t) {
                save(c, t, "thread " + thread.getName());
                if (previous != null) previous.uncaughtException(thread, t);
            }
        });
    }

    /** A screen that failed to open: record it, then show the reason. */
    static void show(Activity a, Throwable t) {
        save(a, t, "screen " + a.getClass().getSimpleName());
        try {
            Intent i = new Intent(a, CrashActivity.class);
            i.putExtra("detail", describe(t));
            i.putExtra("where", a.getClass().getSimpleName());
            a.startActivity(i);
        } catch (Throwable ignored) { }
        try { a.finish(); } catch (Throwable ignored) { }
    }

    static String describe(Throwable t) {
        if (t == null) return "(no exception)";
        StringBuilder sb = new StringBuilder();
        sb.append(t.getClass().getName()).append('\n');
        sb.append(t.getMessage() == null ? "(no message)" : t.getMessage()).append('\n');
        StringWriter sw = new StringWriter();
        try { t.printStackTrace(new PrintWriter(sw)); } catch (Throwable ignored) { }
        int frames = 0;
        for (String line : sw.toString().split("\n")) {
            String trimmed = line.trim();
            if (trimmed.startsWith("at ")) {
                sb.append(trimmed).append('\n');
                if (++frames >= 4) break;
            }
        }
        return sb.toString();
    }

    static void save(Context c, Throwable t, String where) {
        String stamped = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date())
                + "  (" + where + ")\n" + describe(t) + "\n";
        try {
            FileOutputStream out = c.getApplicationContext().openFileOutput(FILE, Context.MODE_APPEND);
            try { out.write(stamped.getBytes("UTF-8")); } finally { out.close(); }
        } catch (Throwable ignored) { }
    }

    static String last(Context c) {
        try {
            FileInputStream in = c.getApplicationContext().openFileInput(FILE);
            byte[] buf = new byte[64 * 1024];
            int n = in.read(buf);
            in.close();
            if (n <= 0) return "";
            String all = new String(buf, 0, n, "UTF-8");
            return all.length() > MAX_SHOWN ? all.substring(all.length() - MAX_SHOWN) : all;
        } catch (Throwable ignored) {
            return "";
        }
    }

    static void clear(Context c) {
        try { c.getApplicationContext().deleteFile(FILE); } catch (Throwable ignored) { }
    }

    static String path(Context c) {
        return c.getApplicationContext().getFilesDir().getAbsolutePath() + "/" + FILE;
    }
}
