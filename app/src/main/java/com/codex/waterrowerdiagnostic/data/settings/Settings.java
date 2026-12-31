package com.codex.waterrowerdiagnostic.data.settings;

import android.content.Context;


public final class Settings {
    public static final String PREFS_NAME = "diagnostic-settings";
    private static final String PREF_STREAM = "stream-to-laptop";
    private static final String PREF_TIMEZONE = "clock-timezone";
    private static final String PREF_24HOUR = "clock-24hour";
    private static final String PREF_AUTO_UPDATE = "auto-update";

    private Settings() {}

    public static boolean isStreamingEnabled(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(PREF_STREAM, false);
    }

    public static void setStreamingEnabled(Context context, boolean enabled) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(PREF_STREAM, enabled)
                .apply();
    }

    public static String getClockTimeZone(Context context, String defaultTimeZone) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(PREF_TIMEZONE, defaultTimeZone);
    }

    public static boolean is24HourClock(Context context, boolean defaultValue) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(PREF_24HOUR, defaultValue);
    }

    public static void setClockSettings(
            Context context, String timeZone, boolean use24Hour) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(PREF_TIMEZONE, timeZone)
                .putBoolean(PREF_24HOUR, use24Hour)
                .apply();
    }

    public static boolean isAutoUpdateEnabled(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(PREF_AUTO_UPDATE, true);
    }

    public static void setAutoUpdateEnabled(Context context, boolean enabled) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(PREF_AUTO_UPDATE, enabled)
                .apply();
    }
}