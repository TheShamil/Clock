package com.example.clock.helpers.animation_helpers;

import android.animation.ValueAnimator;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.example.clock.helpers.DimHelper;

public class DimAnimationHelper {
    private static final int DIM_ANIMATION_DURATION = 220;
    private static float currentDimAmount = 0;

    public static void animateDim(@NonNull ViewGroup parent, float dimAmount) {
        ValueAnimator dimAnimator = ValueAnimator.ofFloat(currentDimAmount, dimAmount);
        dimAnimator.setDuration(DIM_ANIMATION_DURATION);
        dimAnimator.addUpdateListener(animator -> {
            float currentDimAmount = (float) animator.getAnimatedValue();
            DimHelper.clearDim(parent);
            DimHelper.applyDim(parent, currentDimAmount);
            if (currentDimAmount == 0) DimHelper.clearDim(parent);
            DimAnimationHelper.currentDimAmount = currentDimAmount;
        });
        dimAnimator.start();
    }
}