package com.codex.waterrowerdiagnostic.ui.settings;

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ToggleButton;
import android.text.format.DateFormat;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.Spinner;
import android.widget.TextClock;

import java.util.TimeZone;

import com.codex.waterrowerdiagnostic.R;
import com.codex.waterrowerdiagnostic.data.settings.Settings;

public class SettingsView extends LinearLayout {
    public interface Host {
        void onBack();
        void onCalibrate();
        void onDiagnostics();
        boolean isStreamingEnabled();
        void onStreamingChanged(boolean enabled);
        void onClockSettingsChanged();
        boolean isAutoUpdateEnabled();
        void onAutoUpdateChanged(boolean enabled);
        void onCheckUpdatesNow();
    }

    private final ToggleButton streamToggle;
    private boolean updatingStreamToggle;

    public SettingsView(Context context, Host host) {
        super(context);
        setOrientation(VERTICAL);
        setPadding(dp(context, 18), dp(context, 12), dp(context, 18), dp(context, 12));

        LinearLayout header = new LinearLayout(context);
        header.setOrientation(HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView back = new TextView(context);
        back.setText("\u2039  HOME");
        back.setTextSize(18);
        back.setTypeface(Typeface.DEFAULT_BOLD);
        back.setPadding(dp(context, 4), dp(context, 8), dp(context, 18), dp(context, 8));
        back.setTextColor(context.getResources().getColor(R.color.text_secondary));
        back.setOnClickListener(v -> host.onBack());
        header.addView(back);

        TextView title = new TextView(context);
        title.setText("SETTINGS");
        title.setTextSize(24);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(context.getResources().getColor(R.color.primary));
        header.addView(title);
        addView(header);

        // Clock configuration remains implemented by ClockSettings.
        TextView clockLabel = sectionLabel(context, "CLOCK");
        addView(clockLabel, topMargin(context, 12));

        CheckBox hour24Check = new CheckBox(context);
        hour24Check.setText("Use 24-hour clock");
        hour24Check.setTextSize(16);
        hour24Check.setTextColor(context.getResources().getColor(R.color.text_primary));
        hour24Check.setChecked(Settings.is24HourClock(
                context, DateFormat.is24HourFormat(context)));
        addView(hour24Check, topMargin(context, 4));

        TextView timeZoneLabel = sectionLabel(context, "TIME ZONE");
        addView(timeZoneLabel, topMargin(context, 8));

        String[] timeZones = TimeZone.getAvailableIDs();
        Spinner timeZoneSpinner = new Spinner(context);
        ArrayAdapter<String> timeZoneAdapter = new ArrayAdapter<>(
                context, android.R.layout.simple_spinner_item, timeZones);
        timeZoneAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        timeZoneSpinner.setAdapter(timeZoneAdapter);

        String initialTimeZone = Settings.getClockTimeZone(
                context, TimeZone.getDefault().getID());
        timeZoneSpinner.setSelection(findTimeZoneIndex(timeZones, initialTimeZone));
        addView(timeZoneSpinner, topMargin(context, 4));

        TextClock clockPreview = ClockView.createClock(context, 24);
        addView(clockPreview, topMargin(context, 4));

        hour24Check.setOnCheckedChangeListener((button, checked) -> {
            Settings.setClockSettings(
                    context,
                    (String) timeZoneSpinner.getSelectedItem(),
                    checked);
            host.onClockSettingsChanged();
        });

        timeZoneSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(
                    android.widget.AdapterView<?> parent, android.view.View view,
                    int position, long id) {
                Settings.setClockSettings(
                        context,
                        timeZones[position],
                        hour24Check.isChecked());
                host.onClockSettingsChanged();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
                // Keep the last saved clock settings.
            }
        });

        Button calibrate = actionButton(context, "CALIBRATE");
        calibrate.setOnClickListener(v -> host.onCalibrate());
        addView(calibrate, topMargin(context, 16));

        Button diagnostics = actionButton(context, "DIAGNOSTICS");
        diagnostics.setOnClickListener(v -> host.onDiagnostics());
        addView(diagnostics, topMargin(context, 8));

        streamToggle = new ToggleButton(context);
        streamToggle.setTextOn("STREAM: ON");
        streamToggle.setTextOff("STREAM: OFF");
        streamToggle.setTextSize(16);
        streamToggle.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        streamToggle.setChecked(host.isStreamingEnabled());
        streamToggle.setOnCheckedChangeListener((button, checked) -> {
            if (!updatingStreamToggle) {
                host.onStreamingChanged(checked);
            }
        });
        addView(streamToggle, topMargin(context, 8));

        CheckBox autoUpdateCheck = new CheckBox(context);
        autoUpdateCheck.setText("Auto-update");
        autoUpdateCheck.setTextSize(16);
        autoUpdateCheck.setTextColor(context.getResources().getColor(R.color.text_primary));
        autoUpdateCheck.setChecked(host.isAutoUpdateEnabled());
        autoUpdateCheck.setOnCheckedChangeListener(
                (button, enabled) -> host.onAutoUpdateChanged(enabled));
        addView(autoUpdateCheck, topMargin(context, 8));

        Button checkUpdates = actionButton(context, "CHECK FOR UPDATES NOW");
        checkUpdates.setOnClickListener(v -> host.onCheckUpdatesNow());
        addView(checkUpdates, topMargin(context, 8));
    }

    public void setStreamingEnabled(boolean enabled) {
        if (streamToggle.isChecked() == enabled) {
            return;
        }
        updatingStreamToggle = true;
        streamToggle.setChecked(enabled);
        updatingStreamToggle = false;
    }

    private static int findTimeZoneIndex(String[] timeZones, String timeZone) {
        for (int i = 0; i < timeZones.length; i++) {
            if (timeZones[i].equals(timeZone)) {
                return i;
            }
        }

        String systemTimeZone = TimeZone.getDefault().getID();
        for (int i = 0; i < timeZones.length; i++) {
            if (timeZones[i].equals(systemTimeZone)) {
                return i;
            }
        }

        return 0;
    }

    private String getStreamLabel(Context context) {
        return getStreamLabel(Settings.isStreamingEnabled(context));
    }

    private String getStreamLabel(Boolean autoUpload) {
        return autoUpload
                ? "Streaming to laptop: ON  \u00b7  tap to turn off for smoother graphics"
                : "Streaming to laptop: OFF  \u00b7  tap to turn on";
    }


    private static TextView sectionLabel(Context context, String text) {
        TextView label = new TextView(context);
        label.setText(text);
        label.setTextSize(13);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setTextColor(context.getResources().getColor(R.color.text_secondary));
        return label;
    }

    private static Button actionButton(Context context, String text) {
        Button button = new Button(context);
        button.setText(text);
        button.setTextColor(context.getResources().getColor(R.color.text_primary));
        return button;
    }

    private static LayoutParams topMargin(Context context, int marginDp) {
        LayoutParams params = new LayoutParams(
                LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(context, marginDp);
        return params;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}