package com.example.clock.views.progress_bars;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.Nullable;

import com.example.clock.R;

public class CircularProgressBar extends View {
    private final Paint backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG), progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float thickness;
    private int max, progress;
    private float radius, segmentDegree, dashLength, gapLength, startY, stopY;

    public CircularProgressBar(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initializeFields(context, attrs);
    }

    public CircularProgressBar(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initializeFields(context, attrs);
    }

    private void initializeFields(Context context, AttributeSet attributeSet) {
        backgroundPaint.setStrokeCap(Paint.Cap.ROUND);
        progressPaint.setStrokeCap(Paint.Cap.ROUND);

        TypedArray attributes = context.getTheme().obtainStyledAttributes(attributeSet, R.styleable.circular_progress_bar, 0, 0);

        thickness = attributes.getDimensionPixelSize(R.styleable.circular_progress_bar_stroke_thickness,
                (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 15, context.getResources().getDisplayMetrics()));
        backgroundPaint.setColor(attributes.getColor(R.styleable.circular_progress_bar_background_color, Color.BLACK));
        progressPaint.setColor(attributes.getColor(R.styleable.circular_progress_bar_progress_color, Color.WHITE));
        max = attributes.getInt(R.styleable.circular_progress_bar_max, 50);
        progress = attributes.getInt(R.styleable.circular_progress_bar_progress, 0);

        attributes.recycle();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int height = getDefaultSize(getSuggestedMinimumHeight(), heightMeasureSpec),
                width = getDefaultSize(getSuggestedMinimumWidth(), widthMeasureSpec), side = Math.min(width, height);

        setMeasuredDimension(side, side);

        radius = side / 2F;

        float perimeter = (float) (2 * Math.PI * radius), segmentLength = perimeter / max;

        // Formula of arc length: L = π * r * α / 180°, where L - arc length, α - arc degree.
        // Accordingly, formula of arc degree: α = 180° * L / π / r.
        segmentDegree = (float) (180 * segmentLength / Math.PI / radius);

        // SegmentLength contains dashLength and gapLength. DashLength : gapLength = 1 : 5.
        dashLength = segmentLength / 6;
        gapLength = dashLength * 5;

        backgroundPaint.setStrokeWidth(dashLength);
        progressPaint.setStrokeWidth(dashLength);

        // The length of line's rounded corner is always a half the stroke of line.
        float lineRoundedCapLength = dashLength / 2;

        // The length of the line's rounded corners is subtracted from the height of the rounded line to match the height of not rounded line.
        startY = 0 + lineRoundedCapLength;
        stopY = thickness - lineRoundedCapLength;

        float lowestY = side - lineRoundedCapLength;
        if (stopY > lowestY) stopY = lowestY;

        if (startY > stopY) stopY = startY;
    }

    @Override
    public void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        drawBackground(canvas);
        drawProgress(canvas);
    }

    private void drawBackground(Canvas canvas) {
        canvas.save();

        for (float i = 0; i < 360; i += segmentDegree) {
            canvas.drawLine(radius, startY, radius, stopY, backgroundPaint);
            canvas.rotate(segmentDegree, radius, radius);
        }

        canvas.restore();
    }

    private void drawProgress(Canvas canvas) {
        float progressLength = progress == 0 ? 0 : progress * dashLength + (progress - 1) * gapLength,
                progressDegree = (float) (180 * progressLength / Math.PI / radius);

        for (float i = 0; i < progressDegree; i += segmentDegree) {
            canvas.drawLine(radius, startY, radius, stopY, progressPaint);
            canvas.rotate(segmentDegree, radius, radius);
        }
    }

    public void setProgress(int progress) {
        this.progress = progress;
        invalidate();
    }

    public int getProgressColor() {
        return progressPaint.getColor();
    }

    public void setProgressColor(int progressColor) {
        progressPaint.setColor(progressColor);
        invalidate();
    }
}