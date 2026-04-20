package com.redlab.lifelogs;

import com.redlab.lifelogs.ThemeManager;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.switchmaterial.SwitchMaterial;

public class AlarmSettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alarm_settings);
        ThemeManager.applyBackground(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Nightly Reminder");
        }

        TimePicker     timePicker = findViewById(R.id.timePicker);
        SwitchMaterial sw        = findViewById(R.id.switchAlarmEnabled);
        Button         btnSave   = findViewById(R.id.btnSaveAlarm);
        timePicker.setIs24HourView(false);

        SharedPreferences prefs =
                getSharedPreferences(AlarmScheduler.PREFS_NAME, MODE_PRIVATE);
        timePicker.setHour(  prefs.getInt(AlarmScheduler.KEY_HOUR,   AlarmScheduler.DEFAULT_HOUR));
        timePicker.setMinute(prefs.getInt(AlarmScheduler.KEY_MINUTE, AlarmScheduler.DEFAULT_MIN));
        sw.setChecked(prefs.getBoolean(AlarmScheduler.KEY_ENABLED, true));

        btnSave.setOnClickListener(v -> {
            int hour   = timePicker.getHour();
            int minute = timePicker.getMinute();
            boolean en = sw.isChecked();
            prefs.edit()
                    .putInt(AlarmScheduler.KEY_HOUR,   hour)
                    .putInt(AlarmScheduler.KEY_MINUTE, minute)
                    .putBoolean(AlarmScheduler.KEY_ENABLED, en)
                    .apply();
            AlarmScheduler.scheduleNightlyAlarm(this);
            Toast.makeText(this,
                    en ? String.format("⏰ Reminder set for %d:%02d %s",
                            hour % 12 == 0 ? 12 : hour % 12, minute, hour < 12 ? "AM" : "PM")
                            : "🔕 Reminder disabled",
                    Toast.LENGTH_LONG).show();
            finish();
        });
    }

    @Override public boolean onSupportNavigateUp() { finish(); return true; }
}
