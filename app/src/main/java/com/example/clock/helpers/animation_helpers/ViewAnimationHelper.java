package com.example.clock.helpers.animation_helpers;

import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.TransitionDrawable;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.AnimationUtils;

import com.example.clock.R;
import com.example.clock.helpers.TransitionDrawableHelper;

public class ViewAnimationHelper {
    public static final int ALPHA_TAG_KEY = R.id.alpha;

    private static final int ALPHA_ANIMATION_DURATION = 200, BACKGROUND_DRAWABLE_ANIMATION_DURATION = 200;

    public static void animateBounceClick(Context context, View view) {
        view.startAnimation(AnimationUtils.loadAnimation(context, R.anim.bounce));
    }

    public static void animateAlpha(View view, float alpha) {
        animateAlphaDefault(view, alpha, ALPHA_ANIMATION_DURATION, null);
    }

    public static void animateAlpha(View view, float alpha, int duration) {
        animateAlphaDefault(view, alpha, duration, null);
    }

    public static void animateAlpha(View view, float alpha, int duration, AnimatorListenerAdapter animatorListenerAdapter) {
        animateAlphaDefault(view, alpha, duration, animatorListenerAdapter);
    }

    private static void animateAlphaDefault(View view, float alpha, int duration, AnimatorListenerAdapter animatorListenerAdapter) {
        ValueAnimator alphaAnimator = ValueAnimator.ofFloat((float) view.getTag(ALPHA_TAG_KEY), alpha);
        alphaAnimator.setDuration(duration);
        alphaAnimator.setInterpolator(new AccelerateInterpolator());
        alphaAnimator.addUpdateListener(animator -> {
            float currentAlpha = (float) animator.getAnimatedValue();
            view.setAlpha(currentAlpha);
            view.setTag(ALPHA_TAG_KEY, currentAlpha);
        });
        if (animatorListenerAdapter != null) alphaAnimator.addListener(animatorListenerAdapter);
        alphaAnimator.start();
    }

    public static void animateBackgroundDrawable(View view, Drawable backgroundDrawable) {
        TransitionDrawable transitionDrawable = TransitionDrawableHelper.getTransitionDrawable(view.getBackground(), backgroundDrawable);
        view.setBackground(transitionDrawable);
        transitionDrawable.startTransition(BACKGROUND_DRAWABLE_ANIMATION_DURATION);
    }
}