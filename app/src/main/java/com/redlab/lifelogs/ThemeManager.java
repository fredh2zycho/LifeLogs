package com.redlab.lifelogs;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.View;

/**
 * Applies the user-chosen background color to an Activity's window and root view.
 * Call ThemeManager.applyBackground(activity) in every Activity's onCreate()
 * AFTER setContentView().
 */
public class ThemeManager {

    public static void applyBackground(Activity activity) {
        String hex = getSavedColor(activity);
        try {
            int color = Color.parseColor(hex);
            // Apply to window background (behind all views)
            activity.getWindow().getDecorView().setBackgroundColor(color);
            // Also apply to the root content view
            View root = activity.findViewById(android.R.id.content);
            if (root != null) root.setBackgroundColor(color);
        } catch (IllegalArgumentException ignored) {}
    }

    /** Returns the currently saved hex color, defaulting to the dark logo background. */
    public static String getSavedColor(Context ctx) {
        SharedPreferences prefs = ctx.getSharedPreferences(
                SettingsActivity.PREFS_SETTINGS, Context.MODE_PRIVATE);
        return prefs.getString(SettingsActivity.KEY_BG_COLOR,
                SettingsActivity.BG_COLOR_VALUES[0]);
    }

    public static int getSavedColorInt(Context ctx) {
        try {
            return Color.parseColor(getSavedColor(ctx));
        } catch (IllegalArgumentException e) {
            return Color.parseColor(SettingsActivity.BG_COLOR_VALUES[0]);
        }
    }
}
