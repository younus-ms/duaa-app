package com.duas100.app;

import android.app.Application;

/** The process: installs the crash handler before any screen exists. */
public class App extends Application {
    @Override public void onCreate() {
        super.onCreate();
        Crash.install(this);
    }
}
