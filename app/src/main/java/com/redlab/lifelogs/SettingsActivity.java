package com.redlab.lifelogs;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class SettingsActivity extends AppCompatActivity {

    public static final String PREFS_SETTINGS        = "settings_prefs";
    public static final String KEY_FONT              = "app_font";
    public static final String KEY_ALARM_SOUND_URI   = "alarm_sound_uri";
    public static final String KEY_ALARM_SOUND_NAME  = "alarm_sound_name";
    public static final String KEY_BG_COLOR          = "bg_color";

    // ── Font options ──
    public static final String[] FONT_LABELS = {
            "Roboto (Default)", "Serif Classic", "Monospace", "Cursive"
    };
    public static final String[] FONT_VALUES = {
            "roboto", "serif", "monospace", "cursive"
    };

    // ── Background color options: label / hex value ──
    // All warm/cool muted tones — not too dark, not too bright
    public static final String[] BG_COLOR_LABELS = {
            "Deep Dark (Default)",
            "Slate Night",
            "Warm Charcoal",
            "Navy Dusk",
            "Forest Dark",
            "Plum Dusk",
            "Deep Teal",
            "Espresso Brown",
            "Smoke Gray"
    };
    public static final String[] BG_COLOR_VALUES = {
            "#080F14",   // default — matches logo
            "#1C2333",   // slate blue-gray
            "#2A2420",   // warm charcoal
            "#0F1B2D",   // deep navy
            "#141F1A",   // forest dark green
            "#1E1428",   // plum/purple dusk
            "#0A1E20",   // deep teal-green
            "#1E1510",   // espresso brown
            "#1A1C20"    // neutral smoke
    };

    // ── Request code — must NOT match any other activity's codes ──
    private static final int REQ_PICK_AUDIO = 7001;

    private SharedPreferences prefs;
    private SharedPreferences authPrefs;
    private MediaPlayer       previewPlayer;

    // Views
    private SwitchMaterial switchAlarm;
    private TimePicker     timePicker;
    private TextView       tvSoundName;
    private MaterialButton btnPickSound, btnPreviewSound, btnSaveAlarm;
    private Spinner        spinnerFont;
    private Spinner        spinnerBgColor;
    private View           colorSwatch;
    private SwitchMaterial switchBiometric;
    private MaterialButton btnChangePassword;

    // ─── Lifecycle ───────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs     = getSharedPreferences(PREFS_SETTINGS, MODE_PRIVATE);
        authPrefs = getSharedPreferences(LoginActivity.PREFS_AUTH, MODE_PRIVATE);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Settings");
        }

        bindViews();
        ThemeManager.applyBackground(this);
        loadAlarmSection();
        loadAppearanceSection();
        loadSecuritySection();
        wireListeners();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        releasePlayer();
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }

    // ─── Bind views ──────────────────────────────────────────────────────────

    private void bindViews() {
        switchAlarm       = findViewById(R.id.switchAlarm);
        timePicker        = findViewById(R.id.timePicker);
        tvSoundName       = findViewById(R.id.tvSoundName);
        btnPickSound      = findViewById(R.id.btnPickSound);
        btnPreviewSound   = findViewById(R.id.btnPreviewSound);
        btnSaveAlarm      = findViewById(R.id.btnSaveAlarm);
        spinnerFont       = findViewById(R.id.spinnerFont);
        spinnerBgColor    = findViewById(R.id.spinnerBgColor);
        colorSwatch       = findViewById(R.id.colorSwatch);
        switchBiometric   = findViewById(R.id.switchBiometric);
        btnChangePassword = findViewById(R.id.btnChangePassword);
    }

    // ─── Alarm section ───────────────────────────────────────────────────────

    private void loadAlarmSection() {
        SharedPreferences ap = getSharedPreferences(AlarmScheduler.PREFS_NAME, MODE_PRIVATE);
        boolean enabled = ap.getBoolean(AlarmScheduler.KEY_ENABLED, true);
        switchAlarm.setChecked(enabled);
        timePicker.setIs24HourView(false);
        timePicker.setHour(ap.getInt(AlarmScheduler.KEY_HOUR,   AlarmScheduler.DEFAULT_HOUR));
        timePicker.setMinute(ap.getInt(AlarmScheduler.KEY_MINUTE, AlarmScheduler.DEFAULT_MIN));

        String soundName = prefs.getString(KEY_ALARM_SOUND_NAME, "Default Notification");
        tvSoundName.setText("🎵 " + soundName);

        updateTimePickerEnabled(enabled);
    }

    private void saveAlarmSettings() {
        boolean enabled = switchAlarm.isChecked();
        getSharedPreferences(AlarmScheduler.PREFS_NAME, MODE_PRIVATE).edit()
                .putBoolean(AlarmScheduler.KEY_ENABLED, enabled)
                .putInt(AlarmScheduler.KEY_HOUR,   timePicker.getHour())
                .putInt(AlarmScheduler.KEY_MINUTE, timePicker.getMinute())
                .apply();
        AlarmScheduler.scheduleNightlyAlarm(this);

        String msg = enabled
                ? String.format("⏰ Reminder set for %d:%02d %s",
                timePicker.getHour() % 12 == 0 ? 12 : timePicker.getHour() % 12,
                timePicker.getMinute(),
                timePicker.getHour() < 12 ? "AM" : "PM")
                : "🔕 Reminder disabled";
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    private void updateTimePickerEnabled(boolean enabled) {
        timePicker.setAlpha(enabled ? 1f : 0.45f);
        timePicker.setEnabled(enabled);
    }

    // ─── Audio picker — FIXED ────────────────────────────────────────────────
    // Root cause of the "jumps back to MainActivity" bug:
    //   ACTION_PICK + MediaStore.Audio on many OEMs (Samsung, Xiaomi, OPPO)
    //   launches the media app with FLAG_ACTIVITY_NEW_TASK which can collapse
    //   the back-stack back to MainActivity instead of returning to SettingsActivity.
    //
    // Fix: Use ACTION_GET_CONTENT (standard SAF picker) which always returns
    //   a result to onActivityResult of THIS activity.
    //   Also take persistable URI permission so the URI stays readable after reboot.
    // ─────────────────────────────────────────────────────────────────────────

    private void pickAlarmSound() {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("audio/*");
        i.addCategory(Intent.CATEGORY_OPENABLE);
        // FLAG_GRANT_READ_URI_PERMISSION lets us keep the URI past this session
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivityForResult(
                Intent.createChooser(i, "Choose Alarm Sound"), REQ_PICK_AUDIO);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQ_PICK_AUDIO
                && resultCode == RESULT_OK
                && data != null
                && data.getData() != null) {

            Uri uri = data.getData();

            // Take persistable permission so we can read the file after activity restarts
            try {
                getContentResolver().takePersistableUriPermission(
                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (SecurityException e) {
                // Not all providers support persistable permissions — that's OK,
                // we'll fall back to copying the filename string
            }

            String name = getDisplayNameFromUri(uri);

            // Save both the URI string AND the display name
            prefs.edit()
                    .putString(KEY_ALARM_SOUND_URI,  uri.toString())
                    .putString(KEY_ALARM_SOUND_NAME, name)
                    .apply();

            tvSoundName.setText("🎵 " + name);

            // IMPORTANT: delete and recreate the notification channel so Android
            // picks up the new sound. On API 26+ the channel sound is immutable
            // after creation — deleting forces a fresh channel with new sound.
            AlarmReceiver.deleteChannel(this);

            Toast.makeText(this, "✅ Alarm sound set: " + name, Toast.LENGTH_SHORT).show();
        }
    }

    /** Resolves a content URI to a human-readable filename. */
    private String getDisplayNameFromUri(Uri uri) {
        // Try OpenableColumns (works for SAF / content URIs)
        try (Cursor c = getContentResolver().query(
                uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                String name = c.getString(0);
                if (name != null && !name.isEmpty()) return name;
            }
        } catch (Exception ignored) {}

        // Fallback: MediaStore DISPLAY_NAME
        try (Cursor c = getContentResolver().query(
                uri, new String[]{MediaStore.Audio.Media.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                String name = c.getString(0);
                if (name != null && !name.isEmpty()) return name;
            }
        } catch (Exception ignored) {}

        // Last resort: path segment
        String seg = uri.getLastPathSegment();
        return (seg != null && !seg.isEmpty()) ? seg : "Custom Sound";
    }

    // ─── Preview ─────────────────────────────────────────────────────────────

    private void previewSound() {
        if (previewPlayer != null && previewPlayer.isPlaying()) {
            releasePlayer();
            btnPreviewSound.setText("▶ Preview");
            return;
        }

        String uriStr = prefs.getString(KEY_ALARM_SOUND_URI, null);
        Uri soundUri = uriStr != null
                ? Uri.parse(uriStr)
                : android.provider.Settings.System.DEFAULT_NOTIFICATION_URI;

        try {
            previewPlayer = new MediaPlayer();
            previewPlayer.setDataSource(this, soundUri);
            previewPlayer.prepare();
            previewPlayer.start();
            btnPreviewSound.setText("⏹ Stop");
            previewPlayer.setOnCompletionListener(mp -> {
                btnPreviewSound.setText("▶ Preview");
                releasePlayer();
            });
        } catch (Exception e) {
            releasePlayer();
            Toast.makeText(this, "Cannot preview: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void releasePlayer() {
        if (previewPlayer != null) {
            try { previewPlayer.stop(); } catch (Exception ignored) {}
            previewPlayer.release();
            previewPlayer = null;
        }
    }

    // ─── Appearance section ───────────────────────────────────────────────────

    private void loadAppearanceSection() {
        // Font spinner
        ArrayAdapter<String> fontAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, FONT_LABELS);
        fontAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFont.setAdapter(fontAdapter);

        String currentFont = prefs.getString(KEY_FONT, "roboto");
        for (int i = 0; i < FONT_VALUES.length; i++) {
            if (FONT_VALUES[i].equals(currentFont)) { spinnerFont.setSelection(i); break; }
        }

        // Background color spinner
        ArrayAdapter<String> colorAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, BG_COLOR_LABELS);
        colorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBgColor.setAdapter(colorAdapter);

        String currentBg = prefs.getString(KEY_BG_COLOR, BG_COLOR_VALUES[0]);
        for (int i = 0; i < BG_COLOR_VALUES.length; i++) {
            if (BG_COLOR_VALUES[i].equalsIgnoreCase(currentBg)) {
                spinnerBgColor.setSelection(i);
                updateColorSwatch(currentBg);
                break;
            }
        }
    }

    private void updateColorSwatch(String hex) {
        try {
            colorSwatch.setBackgroundColor(Color.parseColor(hex));
        } catch (IllegalArgumentException ignored) {}
    }

    // ─── Security section ─────────────────────────────────────────────────────

    private void loadSecuritySection() {
        boolean bioAvailable = BiometricHelper.isAvailable(this);
        switchBiometric.setEnabled(bioAvailable);
        switchBiometric.setChecked(
                bioAvailable && authPrefs.getBoolean(LoginActivity.KEY_BIOMETRIC_ON, true));
        if (!bioAvailable) {
            TextView tvBioNote = findViewById(R.id.tvBioNote);
            if (tvBioNote != null)
                tvBioNote.setText("⚠️ Biometric not available on this device");
        }
    }

    // ─── Wire listeners ───────────────────────────────────────────────────────

    private void wireListeners() {
        switchAlarm.setOnCheckedChangeListener((v, checked) -> updateTimePickerEnabled(checked));
        btnSaveAlarm.setOnClickListener(v -> saveAlarmSettings());
        btnPickSound.setOnClickListener(v -> pickAlarmSound());
        btnPreviewSound.setOnClickListener(v -> previewSound());

        // Font
        spinnerFont.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            boolean first = true; // suppress initial callback on load
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                if (first) { first = false; return; }
                prefs.edit().putString(KEY_FONT, FONT_VALUES[pos]).apply();
                Toast.makeText(SettingsActivity.this,
                        "Font updated ✓", Toast.LENGTH_SHORT).show();
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });

        // Background color
        spinnerBgColor.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            boolean first = true;
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                if (first) { first = false; return; }
                String hex = BG_COLOR_VALUES[pos];
                prefs.edit().putString(KEY_BG_COLOR, hex).apply();
                updateColorSwatch(hex);
                // Apply immediately to this screen's root
                getWindow().getDecorView().setBackgroundColor(Color.parseColor(hex));
                Toast.makeText(SettingsActivity.this,
                        "Background updated ✓", Toast.LENGTH_SHORT).show();
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });

        // Biometric
        switchBiometric.setOnCheckedChangeListener((v, checked) ->
                authPrefs.edit().putBoolean(LoginActivity.KEY_BIOMETRIC_ON, checked).apply());

        // Change password
        btnChangePassword.setOnClickListener(v -> {
            authPrefs.edit().remove(LoginActivity.KEY_PASSWORD_HASH).apply();
            Toast.makeText(this,
                    "Password cleared — set a new one on next launch", Toast.LENGTH_LONG).show();
            finish();
        });
    }
}
