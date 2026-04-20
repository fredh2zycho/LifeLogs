package com.redlab.lifelogs;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

/**
 * Applies the user-selected font to an entire View hierarchy.
 * Call FontManager.apply(context, rootView) in each Activity's onCreate
 * after setContentView().
 */
public class FontManager {

    public static Typeface getTypeface(Context ctx) {
        SharedPreferences prefs = ctx.getSharedPreferences(
            SettingsActivity.PREFS_SETTINGS, Context.MODE_PRIVATE);
        String font = prefs.getString(SettingsActivity.KEY_FONT, "roboto");

        switch (font) {
            case "serif":
                return Typeface.SERIF;
            case "monospace":
                return Typeface.MONOSPACE;
            case "cursive":
                // Android doesn't ship a cursive font, but we can use SANS_SERIF italic
                return Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC);
            case "roboto":
            default:
                return Typeface.SANS_SERIF;
        }
    }

    /**
     * Recursively applies the chosen typeface to all TextViews in the hierarchy.
     * Call this after setContentView().
     */
    public static void apply(Context ctx, View root) {
        Typeface tf = getTypeface(ctx);
        applyRecursive(root, tf);
    }

    private static void applyRecursive(View view, Typeface tf) {
        if (view instanceof TextView) {
            TextView tv = (TextView) view;
            // Preserve existing style (bold/italic) but swap the family
            int style = tv.getTypeface() != null ? tv.getTypeface().getStyle() : Typeface.NORMAL;
            tv.setTypeface(Typeface.create(tf, style));
        } else if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyRecursive(vg.getChildAt(i), tf);
            }
        }
    }
}
