package com.redlab.lifelogs;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Splash screen that mirrors the Life Logs brand:
 *  - Deep dark background  (#080F14)
 *  - Logo fades + scales in with an overshoot bounce
 *  - "Life Logs" title slides up with teal glow
 *  - Tagline fades in last
 *  - Transitions to MainActivity after ~2.4 s total
 */
public class SplashActivity extends AppCompatActivity {

    private static final long TOTAL_DURATION = 2400L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView ivLogo   = findViewById(R.id.ivSplashLogo);
        TextView  tvTitle  = findViewById(R.id.tvSplashTitle);
        TextView  tvTagline= findViewById(R.id.tvSplashTagline);
        View      glowRing = findViewById(R.id.viewGlowRing);

        // ── Start at invisible / scaled down ────────────────────────────────
        ivLogo.setAlpha(0f);
        ivLogo.setScaleX(0.4f);
        ivLogo.setScaleY(0.4f);

        glowRing.setAlpha(0f);
        glowRing.setScaleX(0.3f);
        glowRing.setScaleY(0.3f);

        tvTitle.setAlpha(0f);
        tvTitle.setTranslationY(40f);

        tvTagline.setAlpha(0f);
        tvTagline.setTranslationY(20f);

        // ── Logo: scale + fade in (0 → 550ms) ───────────────────────────────
        ObjectAnimator logoAlpha  = ObjectAnimator.ofFloat(ivLogo, "alpha",  0f, 1f).setDuration(500);
        ObjectAnimator logoScaleX = ObjectAnimator.ofFloat(ivLogo, "scaleX", 0.4f, 1f).setDuration(600);
        ObjectAnimator logoScaleY = ObjectAnimator.ofFloat(ivLogo, "scaleY", 0.4f, 1f).setDuration(600);
        logoScaleX.setInterpolator(new OvershootInterpolator(1.4f));
        logoScaleY.setInterpolator(new OvershootInterpolator(1.4f));

        AnimatorSet logoSet = new AnimatorSet();
        logoSet.playTogether(logoAlpha, logoScaleX, logoScaleY);
        logoSet.setStartDelay(100);

        // ── Glow ring pulse (200 → 900ms) ────────────────────────────────────
        ObjectAnimator glowAlpha  = ObjectAnimator.ofFloat(glowRing, "alpha",  0f, 0.55f, 0f).setDuration(900);
        ObjectAnimator glowScaleX = ObjectAnimator.ofFloat(glowRing, "scaleX", 0.3f, 1.6f).setDuration(900);
        ObjectAnimator glowScaleY = ObjectAnimator.ofFloat(glowRing, "scaleY", 0.3f, 1.6f).setDuration(900);
        glowAlpha.setInterpolator(new AccelerateDecelerateInterpolator());
        AnimatorSet glowSet = new AnimatorSet();
        glowSet.playTogether(glowAlpha, glowScaleX, glowScaleY);
        glowSet.setStartDelay(200);

        // ── Title slides up (550 → 950ms) ────────────────────────────────────
        ObjectAnimator titleAlpha = ObjectAnimator.ofFloat(tvTitle, "alpha", 0f, 1f).setDuration(400);
        ObjectAnimator titleSlide = ObjectAnimator.ofFloat(tvTitle, "translationY", 40f, 0f).setDuration(400);
        titleSlide.setInterpolator(new AccelerateDecelerateInterpolator());
        AnimatorSet titleSet = new AnimatorSet();
        titleSet.playTogether(titleAlpha, titleSlide);
        titleSet.setStartDelay(550);

        // ── Tagline fades (900 → 1200ms) ─────────────────────────────────────
        ObjectAnimator tagAlpha = ObjectAnimator.ofFloat(tvTagline, "alpha", 0f, 1f).setDuration(400);
        ObjectAnimator tagSlide = ObjectAnimator.ofFloat(tvTagline, "translationY", 20f, 0f).setDuration(400);
        AnimatorSet tagSet = new AnimatorSet();
        tagSet.playTogether(tagAlpha, tagSlide);
        tagSet.setStartDelay(900);

        // ── Run all ───────────────────────────────────────────────────────────
        AnimatorSet master = new AnimatorSet();
        master.playTogether(logoSet, glowSet, titleSet, tagSet);
        master.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                // brief pause then launch
                new Handler(Looper.getMainLooper()).postDelayed(
                    SplashActivity.this::launchMain, 700L);
            }
        });
        master.start();
    }

    private void launchMain() {
        // Always go through LoginActivity — it decides whether to show login or pass through
        startActivity(new Intent(this, LoginActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
