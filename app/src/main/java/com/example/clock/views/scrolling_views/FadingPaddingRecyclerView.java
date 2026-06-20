package com.example.clock.views.scrolling_views;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

public class FadingPaddingRecyclerView extends RecyclerView {
    {
        setHasFixedSize(true);
        setNestedScrollingEnabled(false);
    }

    public FadingPaddingRecyclerView(@NonNull Context context) {
        super(context);
    }

    public FadingPaddingRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public FadingPaddingRecyclerView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected boolean isPaddingOffsetRequired() {
        return true;
    }

    @Override
    protected int getTopPaddingOffset() {
        return -getPaddingTop();
    }

    @Override
    protected int getBottomPaddingOffset() {
        return getPaddingBottom();
    }

    @Override
    protected float getTopFadingEdgeStrength() {
        return 0;
    }
}