package com.example.clock.views.switches;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;

public class SwitchWithCorrectAnimation extends SwitchCompat {
    public SwitchWithCorrectAnimation(@NonNull Context context) {
        super(context);
    }

    public SwitchWithCorrectAnimation(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public SwitchWithCorrectAnimation(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    // Switch's animation won't interrupt in a recycler view.
    @Override
    public boolean isLaidOut() {
        return true;
    }
}