package com.example.clock.helpers.view_helpers;

import android.content.Context;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.widget.SeekBar;

import androidx.appcompat.content.res.AppCompatResources;

import com.example.clock.R;

public class SeekBarHelper {
    public static void setSeekBar(Context context, SeekBar seekBar, int maxValue, int progress) {
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();

        seekBar.setPadding(Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20, displayMetrics)),
                Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 25, displayMetrics)),
                Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20, displayMetrics)), 0);

        seekBar.setBackground(null);
        seekBar.setSplitTrack(false);
        seekBar.getThumb().mutate().setAlpha(0);
        seekBar.setProgressDrawable(AppCompatResources.getDrawable(context, R.drawable.seek_bar_progress));

        seekBar.setMax(maxValue);
        seekBar.setProgress(progress);
    }
}