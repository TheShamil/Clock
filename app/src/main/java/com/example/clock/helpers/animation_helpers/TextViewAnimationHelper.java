package com.example.clock.helpers.animation_helpers;

import android.animation.ValueAnimator;
import android.widget.TextView;

public class TextViewAnimationHelper {
    private static final int TEXT_COLOR_ANIMATION_DURATION = 200;

    public static void animateTextColor(TextView textView, int color) {
        ValueAnimator colorAnimator = ValueAnimator.ofArgb(textView.getCurrentTextColor(), color);
        colorAnimator.setDuration(TEXT_COLOR_ANIMATION_DURATION);
        colorAnimator.addUpdateListener(animator -> textView.setTextColor((int) animator.getAnimatedValue()));
        colorAnimator.start();
    }
}