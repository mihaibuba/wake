package com.codex.waterrowerdiagnostic.ui.settings;

import android.content.Context;
import android.graphics.Typeface;
import android.text.format.DateFormat;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextClock;

import com.codex.waterrowerdiagnostic.R;
import com.codex.waterrowerdiagnostic.data.settings.Settings;

import java.util.TimeZone;

public class ClockView {

    public static TextClock createClock(Context context, float sp) {
        TextClock clock = new TextClock(context);
        applySettings(context, clock);

        clock.setTextSize(sp);
        clock.setTypeface(Typeface.DEFAULT_BOLD);
        clock.setLetterSpacing(0.04f);
        clock.setTextColor(context.getResources().getColor(R.color.text_primary));
        clock.setPadding(dp(context, 16), dp(context, 4), dp(context, 16), dp(context, 4));
        clock.setSingleLine(true);
        return clock;
    }

    public static void refreshClocks(Context context, View view) {
        if (view instanceof TextClock) {
            applySettings(context, (TextClock) view);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                refreshClocks(context, group.getChildAt(i));
            }
        }
    }

    private static void applySettings(Context context, TextClock clock) {
        String timeZone = Settings.getClockTimeZone(
                context, TimeZone.getDefault().getID());
        boolean use24Hour = Settings.is24HourClock(
                context, DateFormat.is24HourFormat(context));

        String format = use24Hour ? "HH:mm" : "h:mm a zz";
        clock.setTimeZone(timeZone);
        clock.setFormat24Hour(format);
        clock.setFormat12Hour(format);
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}