package com.redlab.lifelogs;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

/**
 * Nightly alarm receiver.
 *
 * KEY FIX: On Android O+, NotificationChannel.setSound() is immutable after
 * creation. So when the user picks a new alarm sound we call deleteChannel()
 * to force Android to create a fresh channel (with the new URI) next time
 * the alarm fires. Without this, the channel keeps the original sound forever.
 */
public class AlarmReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID  = "lifelogs_reminder_v2"; // bump avoids stale channel
    public static final int    NOTIF_ID    = 1001;

    @Override
    public void onReceive(Context ctx, Intent intent) {
        String action = intent != null ? intent.getAction() : null;
        if (Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            AlarmScheduler.scheduleNightlyAlarm(ctx);
            return;
        }
        // Recreate channel on every fire so latest sound is always used
        deleteChannel(ctx);
        createChannel(ctx);
        showNotification(ctx);
        AlarmScheduler.scheduleNightlyAlarm(ctx);
    }

    // ─── Public helper called from SettingsActivity after user picks new sound ──

    public static void deleteChannel(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm =
                    (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.deleteNotificationChannel(CHANNEL_ID);
        }
    }

    // ─── Notification ────────────────────────────────────────────────────────

    private void showNotification(Context ctx) {
        Intent open = new Intent(ctx, MainActivity.class)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent piOpen = PendingIntent.getActivity(ctx, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent write = new Intent(ctx, NewEntryActivity.class)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent piWrite = PendingIntent.getActivity(ctx, 1, write,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Build notification (sound is set on the channel for API 26+,
        // and on the notification itself for API < 26)
        NotificationCompat.Builder nb = new NotificationCompat.Builder(ctx, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("📖  Time to write your Life Log!")
                .setContentText("How was your day? Capture your memories before sleep. 🌙")
                .setStyle(new NotificationCompat.BigTextStyle()
                        .bigText("Your day has stories worth remembering. Take a few minutes "
                                + "to write down what happened, how you felt, and attach a photo, "
                                + "audio, or video memory. 🌙"))
                .setColor(Color.parseColor("#00C9B1"))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setAutoCancel(true)
                .setContentIntent(piOpen)
                .addAction(android.R.drawable.ic_menu_edit, "Write Now", piWrite)
                .setVibrate(new long[]{0, 400, 200, 400});

        // For API < 26, set sound directly on notification
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            nb.setSound(getSoundUri(ctx));
        }

        try {
            NotificationManagerCompat.from(ctx).notify(NOTIF_ID, nb.build());
        } catch (SecurityException ignored) {}
    }

    // ─── Channel creation ────────────────────────────────────────────────────

    private void createChannel(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID,
                    "Nightly Life Log Reminder",
                    NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Reminds you to write your daily life log before bed.");
            ch.enableLights(true);
            ch.setLightColor(Color.parseColor("#00C9B1"));
            ch.enableVibration(true);
            ch.setVibrationPattern(new long[]{0, 400, 200, 400});

            // Set sound on channel using user-picked URI (or default)
            Uri soundUri = getSoundUri(ctx);
            AudioAttributes att = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build();
            ch.setSound(soundUri, att);

            NotificationManager nm =
                    (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.createNotificationChannel(ch);
        }
    }

    // ─── Helper: get the current sound URI from prefs ────────────────────────

    private static Uri getSoundUri(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(
                SettingsActivity.PREFS_SETTINGS, Context.MODE_PRIVATE);
        // Use correct key — KEY_ALARM_SOUND_URI (was renamed from KEY_ALARM_SOUND)
        String uriStr = sp.getString(SettingsActivity.KEY_ALARM_SOUND_URI, null);
        if (uriStr != null && !uriStr.isEmpty()) {
            try {
                return Uri.parse(uriStr);
            } catch (Exception ignored) {}
        }
        return android.provider.Settings.System.DEFAULT_NOTIFICATION_URI;
    }
}
