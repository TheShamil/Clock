package com.example.clock.helpers.animation_helpers;

import android.animation.ValueAnimator;

import com.example.clock.views.progress_bars.CircularProgressBar;

public class CircularProgressBarAnimationHelper {
    private static final int PROGRESS_COLOR_ANIMATION_DURATION = 200;

    public static void animateProgressColor(CircularProgressBar circularProgressBar, int color) {
        ValueAnimator colorAnimator = ValueAnimator.ofArgb(circularProgressBar.getProgressColor(), color);
        colorAnimator.setDuration(PROGRESS_COLOR_ANIMATION_DURATION);
        colorAnimator.addUpdateListener(animator -> circularProgressBar.setProgressColor((int) animator.getAnimatedValue()));
        colorAnimator.start();
    }
}