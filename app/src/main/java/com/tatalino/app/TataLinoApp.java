package com.tatalino.app;

import android.app.Application;

import com.tatalino.app.util.PrefsManager;

/** Applies the saved light/dark theme before any screen is created. */
public class TataLinoApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        new PrefsManager(this).applyTheme();
    }
}
