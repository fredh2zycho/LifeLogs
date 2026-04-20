package com.redlab.lifelogs;

import android.content.Context;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;

import java.util.concurrent.Executor;

/**
 * Wraps AndroidX BiometricPrompt for easy use throughout the app.
 *
 * Usage:
 *   BiometricHelper.authenticate(activity, "Unlock Entry", callback);
 */
public class BiometricHelper {

    public interface AuthCallback {
        void onSuccess();
        void onFailure(String reason);
        void onError(int errorCode, String message);
    }

    /**
     * Returns true if the device supports biometric or device-credential auth.
     */
    public static boolean isAvailable(Context context) {
        BiometricManager bm = BiometricManager.from(context);
        int result = bm.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG
                        | BiometricManager.Authenticators.BIOMETRIC_WEAK
                        | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
        return result == BiometricManager.BIOMETRIC_SUCCESS;
    }

    /**
     * Launch the biometric prompt from a FragmentActivity.
     *
     * @param activity      host activity (must be FragmentActivity / AppCompatActivity)
     * @param title         title shown in prompt dialog
     * @param subtitle      subtitle shown in prompt dialog
     * @param callback      result callback
     */
    public static void authenticate(@NonNull FragmentActivity activity,
                                    @NonNull String title,
                                    @NonNull String subtitle,
                                    @NonNull AuthCallback callback) {

        Executor executor = ContextCompat.getMainExecutor(activity);

        BiometricPrompt.AuthenticationCallback authCallback =
                new BiometricPrompt.AuthenticationCallback() {

                    @Override
                    public void onAuthenticationSucceeded(
                            @NonNull BiometricPrompt.AuthenticationResult result) {
                        callback.onSuccess();
                    }

                    @Override
                    public void onAuthenticationFailed() {
                        // A single attempt failed — don't close prompt yet
                        callback.onFailure("Authentication failed");
                    }

                    @Override
                    public void onAuthenticationError(int errorCode,
                                                      @NonNull CharSequence errString) {
                        callback.onError(errorCode, errString.toString());
                    }
                };

        BiometricPrompt prompt = new BiometricPrompt(activity, executor, authCallback);

        // Allow both biometric and PIN/pattern/password as fallback
        BiometricPrompt.PromptInfo.Builder builder = new BiometricPrompt.PromptInfo.Builder()
                .setTitle(title)
                .setSubtitle(subtitle)
                .setConfirmationRequired(false);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setAllowedAuthenticators(
                    BiometricManager.Authenticators.BIOMETRIC_STRONG
                            | BiometricManager.Authenticators.BIOMETRIC_WEAK
                            | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
        } else {
            builder.setAllowedAuthenticators(
                    BiometricManager.Authenticators.BIOMETRIC_STRONG
                            | BiometricManager.Authenticators.BIOMETRIC_WEAK
                            | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
        }

        prompt.authenticate(builder.build());
    }
}
