package com.example.clock.helpers.animation_helpers;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;

import androidx.appcompat.widget.AppCompatImageView;

import com.example.clock.R;

public class ImageViewAnimationHelper {
    public static final int IMAGE_COLOR_TAG_KEY = R.id.image_color;

    private static final int IMAGE_COLOR_ANIMATION_DURATION = 200, IMAGE_DRAWABLE_FADE_OUT_ANIMATION_DURATION = 100,
            IMAGE_DRAWABLE_FADE_IN_ANIMATION_DURATION = 100;

    public static void animateImageColor(AppCompatImageView imageView, int color) {
        ValueAnimator colorAnimator = ValueAnimator.ofArgb((int) imageView.getTag(IMAGE_COLOR_TAG_KEY), color);
        colorAnimator.setDuration(IMAGE_COLOR_ANIMATION_DURATION);
        colorAnimator.addUpdateListener(animator -> {
            int currentColor = (int) animator.getAnimatedValue();
            imageView.setColorFilter(currentColor);
            imageView.setTag(IMAGE_COLOR_TAG_KEY, currentColor);
        });
        colorAnimator.start();
    }

    public static void animateImageDrawable(AppCompatImageView imageView, int imageResource) {
        ViewAnimationHelper.animateAlpha(imageView, 0, IMAGE_DRAWABLE_FADE_OUT_ANIMATION_DURATION, new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                imageView.setImageResource(imageResource);
                ViewAnimationHelper.animateAlpha(imageView, 1, IMAGE_DRAWABLE_FADE_IN_ANIMATION_DURATION);
            }
        });
    }
}