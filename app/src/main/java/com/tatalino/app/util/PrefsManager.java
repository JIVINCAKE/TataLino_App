package com.tatalino.app.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/** SharedPreferences wrapper: profile, first-launch flag, theme and reminder settings. */
public class PrefsManager {
    public static final int THEME_LIGHT = 0;
    public static final int THEME_DARK = 1;
    public static final int THEME_SYSTEM = 2;

    private static final String FILE = "tatalino_prefs";
    private static final String KEY_SETUP_DONE = "setup_done";
    private static final String KEY_NAME = "user_name";
    private static final String KEY_AGE = "user_age";
    private static final String KEY_THEME = "theme_mode";
    private static final String KEY_REMINDER_ON = "reminder_on";
    private static final String KEY_REMINDER_HOUR = "reminder_hour";
    private static final String KEY_REMINDER_MINUTE = "reminder_minute";

    private final SharedPreferences sp;

    public PrefsManager(Context context) {
        sp = context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    // ---- Profile ----
    public boolean isSetupDone() {
        return sp.getBoolean(KEY_SETUP_DONE, false);
    }

    /** @param age pass -1 when the user left age empty. */
    public void saveProfile(String name, int age) {
        sp.edit().putString(KEY_NAME, name).putInt(KEY_AGE, age).putBoolean(KEY_SETUP_DONE, true).apply();
    }

    public String getName() {
        return sp.getString(KEY_NAME, "Student");
    }

    /** @return the saved age, or -1 if none. */
    public int getAge() {
        return sp.getInt(KEY_AGE, -1);
    }

    // ---- Theme ----
    public int getThemeMode() {
        return sp.getInt(KEY_THEME, THEME_SYSTEM);
    }

    public void setThemeMode(int mode) {
        sp.edit().putInt(KEY_THEME, mode).apply();
        applyTheme();
    }

    public void applyTheme() {
        switch (getThemeMode()) {
            case THEME_LIGHT:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            case THEME_DARK:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            default:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
    }

    // ---- Study reminder ----
    public boolean isReminderOn() {
        return sp.getBoolean(KEY_REMINDER_ON, false);
    }

    public int getReminderHour() {
        return sp.getInt(KEY_REMINDER_HOUR, 19);
    }

    public int getReminderMinute() {
        return sp.getInt(KEY_REMINDER_MINUTE, 0);
    }

    public void saveReminder(boolean on, int hour, int minute) {
        sp.edit().putBoolean(KEY_REMINDER_ON, on)
                .putInt(KEY_REMINDER_HOUR, hour)
                .putInt(KEY_REMINDER_MINUTE, minute).apply();
    }
}
