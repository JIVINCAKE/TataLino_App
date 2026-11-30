package com.tatalino.app.util;

import android.content.Context;

import com.tatalino.app.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Small helpers for formatting dates and durations. */
public final class TimeUtils {
    private TimeUtils() { }

    public static long startOfDay(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    /** "Studied today", "Studied yesterday" or "N days ago". */
    public static String studiedLabel(Context context, long timestamp) {
        long days = Math.round((startOfDay(System.currentTimeMillis()) - startOfDay(timestamp)) / 86400000.0);
        if (days <= 0) return context.getString(R.string.studied_today);
        if (days == 1) return context.getString(R.string.studied_yesterday);
        return context.getString(R.string.days_ago, (int) days);
    }

    /** e.g. "7:30 PM". */
    public static String clock(long timestamp) {
        return new SimpleDateFormat("h:mm a", Locale.getDefault()).format(new Date(timestamp));
    }

    /** e.g. "6h 45m" or "12m". */
    public static String duration(long totalSeconds) {
        if (totalSeconds < 60) return totalSeconds + "s";
        long h = totalSeconds / 3600;
        long m = (totalSeconds % 3600) / 60;
        return h > 0 ? h + "h " + m + "m" : m + "m";
    }

    /** e.g. "2:05" (minutes:seconds). */
    public static String mmss(long totalSeconds) {
        return String.format(Locale.getDefault(), "%d:%02d", totalSeconds / 60, totalSeconds % 60);
    }

    /** e.g. "7:00 PM" for an hour/minute pair. */
    public static String clockOf(int hour, int minute) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, hour);
        c.set(Calendar.MINUTE, minute);
        return clock(c.getTimeInMillis());
    }

    /** Index of today inside a Monday-first week: Mon=0 ... Sun=6. */
    public static int todayIndexInWeek() {
        int dow = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);   // Sun=1, Mon=2 ... Sat=7
        return (dow + 5) % 7;
    }

    /** 8 timestamps: start of Monday ... start of next Monday (week boundaries, DST-safe). */
    public static long[] currentWeekBoundaries() {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(startOfDay(System.currentTimeMillis()));
        c.add(Calendar.DAY_OF_YEAR, -todayIndexInWeek());
        long[] bounds = new long[8];
        for (int i = 0; i < 8; i++) {
            bounds[i] = c.getTimeInMillis();
            c.add(Calendar.DAY_OF_YEAR, 1);
        }
        return bounds;
    }
}
