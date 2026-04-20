package com.redlab.lifelogs;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricPrompt;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * App-level login screen shown after splash.
 * - If a password has been set: show password field + optional biometric button.
 * - If no password set yet: show setup screen to create one.
 * - Biometric button only shown when device supports it.
 */
public class LoginActivity extends AppCompatActivity {

    public  static final String PREFS_AUTH       = "auth_prefs";
    public  static final String KEY_PASSWORD_HASH = "password_hash";
    public  static final String KEY_BIOMETRIC_ON  = "biometric_enabled";
    public  static final String KEY_APP_LOCKED     = "app_locked";

    private SharedPreferences authPrefs;
    private boolean           isSetupMode = false;

    private TextInputLayout   tilPassword, tilConfirm;
    private TextInputEditText etPassword, etConfirm;
    private MaterialButton    btnLogin, btnBiometric;
    private TextView          tvHeading, tvSubheading;
    private ImageButton       btnTogglePassword;
    private View              confirmGroup;
    private boolean           passwordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        authPrefs = getSharedPreferences(PREFS_AUTH, MODE_PRIVATE);

        bindViews();

        String hash = authPrefs.getString(KEY_PASSWORD_HASH, null);
        isSetupMode = (hash == null || hash.isEmpty());

        if (isSetupMode) {
            showSetupUI();
        } else {
            showLoginUI();
            // Auto-trigger biometric if enabled
            if (authPrefs.getBoolean(KEY_BIOMETRIC_ON, true)
                    && BiometricHelper.isAvailable(this)) {
                triggerBiometric();
            }
        }

        btnLogin.setOnClickListener(v -> {
            if (isSetupMode) handleSetup();
            else             handleLogin();
        });

        btnBiometric.setOnClickListener(v -> triggerBiometric());

        btnTogglePassword.setOnClickListener(v -> togglePasswordVisibility());
    }

    // ─── UI states ───────────────────────────────────────────────────────────

    private void showSetupUI() {
        tvHeading.setText("Create Password");
        tvSubheading.setText("Set a master password to protect your Life Logs.");
        btnLogin.setText("Set Password");
        confirmGroup.setVisibility(View.VISIBLE);
        btnBiometric.setVisibility(View.GONE);
    }

    private void showLoginUI() {
        tvHeading.setText("Welcome Back");
        tvSubheading.setText("Enter your password to continue.");
        btnLogin.setText("Unlock");
        confirmGroup.setVisibility(View.GONE);
        boolean bioAvailable = BiometricHelper.isAvailable(this)
                            && authPrefs.getBoolean(KEY_BIOMETRIC_ON, true);
        btnBiometric.setVisibility(bioAvailable ? View.VISIBLE : View.GONE);
    }

    // ─── Setup new password ───────────────────────────────────────────────────

    private void handleSetup() {
        String pw  = text(etPassword);
        String pw2 = text(etConfirm);

        if (pw.length() < 4) {
            tilPassword.setError("Password must be at least 4 characters");
            return;
        }
        tilPassword.setError(null);

        if (!pw.equals(pw2)) {
            tilConfirm.setError("Passwords do not match");
            return;
        }
        tilConfirm.setError(null);

        authPrefs.edit()
            .putString(KEY_PASSWORD_HASH, PasswordUtils.hash(pw))
            .putBoolean(KEY_BIOMETRIC_ON, BiometricHelper.isAvailable(this))
            .apply();

        Toast.makeText(this, "Password set! Welcome to Life Logs ✨", Toast.LENGTH_SHORT).show();
        launchMain();
    }

    // ─── Login with password ──────────────────────────────────────────────────

    private void handleLogin() {
        String pw   = text(etPassword);
        String hash = authPrefs.getString(KEY_PASSWORD_HASH, "");

        if (pw.isEmpty()) {
            tilPassword.setError("Enter your password");
            return;
        }
        tilPassword.setError(null);

        if (PasswordUtils.hash(pw).equals(hash)) {
            launchMain();
        } else {
            tilPassword.setError("Incorrect password");
            etPassword.setText("");
            shakeView(btnLogin);
        }
    }

    // ─── Biometric ───────────────────────────────────────────────────────────

    private void triggerBiometric() {
        BiometricHelper.authenticate(this,
            "Unlock Life Logs",
            "Use fingerprint or face to sign in",
            new BiometricHelper.AuthCallback() {
                @Override public void onSuccess() { launchMain(); }
                @Override public void onFailure(String r) { /* prompt stays open */ }
                @Override public void onError(int code, String msg) {
                    if (code != BiometricPrompt.ERROR_NEGATIVE_BUTTON
                     && code != BiometricPrompt.ERROR_USER_CANCELED) {
                        Toast.makeText(LoginActivity.this,
                            "Biometric error: " + msg, Toast.LENGTH_SHORT).show();
                    }
                }
            });
    }

    // ─── Toggle password visibility ──────────────────────────────────────────

    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;
        int inputType = passwordVisible
            ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        etPassword.setInputType(inputType);
        etPassword.setSelection(etPassword.length());
        btnTogglePassword.setImageResource(passwordVisible
            ? android.R.drawable.ic_menu_view
            : android.R.drawable.ic_secure);
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private void bindViews() {
        tvHeading        = findViewById(R.id.tvLoginHeading);
        tvSubheading     = findViewById(R.id.tvLoginSubheading);
        tilPassword      = findViewById(R.id.tilPassword);
        tilConfirm       = findViewById(R.id.tilConfirm);
        etPassword       = findViewById(R.id.etPassword);
        etConfirm        = findViewById(R.id.etConfirm);
        btnLogin         = findViewById(R.id.btnLogin);
        btnBiometric     = findViewById(R.id.btnBiometric);
        btnTogglePassword= findViewById(R.id.btnTogglePassword);
        confirmGroup     = findViewById(R.id.confirmGroup);
    }

    private String text(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void shakeView(View v) {
        v.animate().translationX(-16f).setDuration(60)
            .withEndAction(() -> v.animate().translationX(16f).setDuration(60)
            .withEndAction(() -> v.animate().translationX(-10f).setDuration(50)
            .withEndAction(() -> v.animate().translationX(0f).setDuration(50).start())
            .start()).start()).start();
    }

    private void launchMain() {
        startActivity(new Intent(this, MainActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override public void onBackPressed() {
        // Prevent back-skipping login
        finishAffinity();
    }
}
