package com.redlab.lifelogs;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

import java.util.Calendar;

public class AlarmScheduler {

    private static final String TAG          = "AlarmScheduler";
    public  static final String PREFS_NAME   = "lifelogs_prefs";
    public  static final String KEY_HOUR     = "alarm_hour";
    public  static final String KEY_MINUTE   = "alarm_minute";
    public  static final String KEY_ENABLED  = "alarm_enabled";
    public  static final int    DEFAULT_HOUR = 21;
    public  static final int    DEFAULT_MIN  = 0;
    public  static final int    REQUEST_CODE = 7777;

    public static void scheduleNightlyAlarm(Context ctx) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        if (!prefs.getBoolean(KEY_ENABLED, true)) { cancelAlarm(ctx); return; }

        int hour   = prefs.getInt(KEY_HOUR,   DEFAULT_HOUR);
        int minute = prefs.getInt(KEY_MINUTE, DEFAULT_MIN);

        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        Intent intent = new Intent(ctx, AlarmReceiver.class);
        intent.setAction("com.redlab.lifelogs.NIGHTLY_REMINDER");

        PendingIntent pi = PendingIntent.getBroadcast(ctx, REQUEST_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis())
            cal.add(Calendar.DAY_OF_YEAR, 1);

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && am.canScheduleExactAlarms())
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
            else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
            else
                am.setExact(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
            Log.d(TAG, "Alarm set for " + hour + ":" + String.format("%02d", minute));
        } catch (SecurityException e) {
            Log.e(TAG, "Exact alarm permission denied: " + e.getMessage());
        }
    }

    public static void cancelAlarm(Context ctx) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        PendingIntent pi = PendingIntent.getBroadcast(ctx, REQUEST_CODE,
                new Intent(ctx, AlarmReceiver.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.cancel(pi);
    }
}
