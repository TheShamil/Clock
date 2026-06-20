package com.example.clock.helpers;

import android.graphics.drawable.Drawable;
import android.graphics.drawable.TransitionDrawable;

public class TransitionDrawableHelper {
    public static TransitionDrawable getTransitionDrawable(Drawable startDrawable, Drawable endDrawable) {
        TransitionDrawable transitionDrawable = new TransitionDrawable(new Drawable[]{startDrawable, endDrawable});
        transitionDrawable.setCrossFadeEnabled(true);
        return transitionDrawable;
    }
}