package com.example.clock.fragments.timer;

import android.content.Context;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.clock.R;
import com.example.clock.fragments.PageFragment;
import com.example.clock.fragments.StateChangingPageFragment;
import com.example.clock.helpers.animation_helpers.CircularProgressBarAnimationHelper;
import com.example.clock.helpers.animation_helpers.TextViewAnimationHelper;
import com.example.clock.helpers.animation_helpers.ViewAnimationHelper;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.other_helpers.time_object_helpers.time_object_helpers.TimerHelper;
import com.example.clock.others.State;
import com.example.clock.others.others.Time;
import com.example.clock.others.others.time_objects.Timer;
import com.example.clock.utilities.ChangeHandler;
import com.example.clock.views.progress_bars.CircularProgressBar;

public class TimerEnabledPageFragment extends StateChangingPageFragment<Timer> {
    private CircularProgressBar remainingTimeProgressBar;
    private TextView remainingTimeText, totalTimeText;

    public TimerEnabledPageFragment() {
        super(32);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.timer_enabled_page_fragment, container, false);

        Context context = requireContext();

        getActionButtons(context);
        initializeFields();
        findViewsById(view);

        setTotalTimeTextView(context);

        setOnStartOrPauseButtonClickListener();
        setOnStopButtonClickListener();

        update(context, getTimeObject(context, true), false);

        return view;
    }

    private void initializeFields() {
        setChangeHandler(new ChangeHandler(this, action -> {
            if (!action.equals(ChangeHandler.ChangeActionHelper.TIMER_REMAINING_TIME_CHANGE_ACTION)
                    && !action.equals(ChangeHandler.ChangeActionHelper.TIMER_STATE_CHANGE_ACTION)) return;

            Context context = requireContext();

            Timer timer = getTimeObject(context, true);
            if (timer == null) return;

            switch (action) {
                case ChangeHandler.ChangeActionHelper.TIMER_REMAINING_TIME_CHANGE_ACTION:
                    remainingTimeProgressBar.setProgress(timer.getProgress());
                    remainingTimeText.setText(timer.remainingTime.getTimeInString5());
                    break;
                case ChangeHandler.ChangeActionHelper.TIMER_STATE_CHANGE_ACTION:
                    update(context, timer, true);
                    break;
            }
        }));
    }

    private void findViewsById(View view) {
        remainingTimeProgressBar = view.findViewById(R.id.remaining_time_progress_bar);
        remainingTimeText = view.findViewById(R.id.remaining_time_text);
        totalTimeText = view.findViewById(R.id.total_time_text);
    }

    private void setTotalTimeTextView(Context context) {
        Timer timer = getTimeObject(context, true);
        if (timer == null) return;

        totalTimeText.setText(getString(R.string.total_time, timer.totalTime.getTimeInString4()));
    }

    private void setOnStartOrPauseButtonClickListener() {
        actionButtons[1].setOnClickListener(v -> {
            Context context = requireContext();

            ViewAnimationHelper.animateBounceClick(context, v);

            Timer timer = getTimeObjectWithChecking(context, false);
            if (timer == null) return;

            Resources resources = getResources();

            if (timer.state == State.STARTED) {
                TimerHelper.pauseTimer(context, timer);

                actionButtons[1].setImageResource(R.drawable.start);
                int pausedTimeObjectSubtitleTextColor = resources.getColor(R.color.paused_time_object_subtitle_text_color);
                CircularProgressBarAnimationHelper.animateProgressColor(remainingTimeProgressBar, pausedTimeObjectSubtitleTextColor);
                setTextColorWithAnimation(resources.getColor(R.color.paused_time_object_title_text_color), pausedTimeObjectSubtitleTextColor);
            } else {
                TimerHelper.startTimer(context, timer);

                actionButtons[1].setImageResource(R.drawable.pause);
                CircularProgressBarAnimationHelper.animateProgressColor(remainingTimeProgressBar, resources.getColor(R.color.blue));
                setTextColorWithAnimation(resources.getColor(R.color.super_dark_gray), resources.getColor(R.color.very_dark_gray));
            }
        });
    }

    private void setOnStopButtonClickListener() {
        actionButtons[0].setOnClickListener(v -> {
            Context context = requireContext();

            ViewAnimationHelper.animateBounceClick(context, v);

            Timer timer = getTimeObjectWithChecking(context, false);
            if (timer == null) return;

            TimerHelper.stopTimer(context, timer);

            replaceFragment(context, TimerDisabledPageFragment.newInstance(timer.totalTime));
        });
    }

    @Override
    public int[] getActionButtonIds() {
        return new int[]{R.id.timer_stop_button, R.id.timer_start_pause_button};
    }

    @Override
    public PageFragment getNewInstanceToReplaceAnotherFragment() {
        return new TimerEnabledPageFragment();
    }

    @Override
    protected Timer getTimeObject(Context context, boolean unlockImmediatelyUponReceipt) {
        return FileHelper.getTimer(context, unlockImmediatelyUponReceipt);
    }

    @Override
    protected void unlockTimeObjectLock() {
        FileHelper.unlockTimerLock();
    }

    @Override
    protected void update(Context context, Timer timer, boolean animate) {
        if (timer == null) replaceFragment(context, TimerDisabledPageFragment.newInstance(new Time()));
        else if (timer.state == State.STARTED) {
            remainingTimeText.setText(timer.remainingTime.getTimeInString5());
            actionButtons[1].setImageResource(R.drawable.pause);

            Resources resources = getResources();
            int startedTimeObjectTitleTextColor = resources.getColor(R.color.super_dark_gray),
                    startedTimeObjectSubtitleTextColor = resources.getColor(R.color.very_dark_gray);

            remainingTimeProgressBar.setProgressColor(resources.getColor(R.color.blue));
            remainingTimeProgressBar.setProgress(timer.getProgress());

            if (animate) setTextColorWithAnimation(startedTimeObjectTitleTextColor, startedTimeObjectSubtitleTextColor);
            else setTextColor(startedTimeObjectTitleTextColor, startedTimeObjectSubtitleTextColor);
        } else if (timer.state == State.PAUSED) {
            remainingTimeText.setText(timer.remainingTime.getTimeInString5());
            actionButtons[1].setImageResource(R.drawable.start);

            Resources resources = getResources();
            int pausedTimeObjectTitleTextColor = resources.getColor(R.color.paused_time_object_title_text_color),
                    pausedTimeObjectSubtitleTextColor = resources.getColor(R.color.paused_time_object_subtitle_text_color);

            remainingTimeProgressBar.setProgressColor(pausedTimeObjectSubtitleTextColor);
            remainingTimeProgressBar.setProgress(timer.getProgress());

            if (animate) setTextColorWithAnimation(pausedTimeObjectTitleTextColor, pausedTimeObjectSubtitleTextColor);
            else setTextColor(pausedTimeObjectTitleTextColor, pausedTimeObjectSubtitleTextColor);
        } else replaceFragment(context, TimerDisabledPageFragment.newInstance(timer.totalTime));
    }

    private void setTextColor(int remainingTimeTextColor, int totalTimeTextColor) {
        remainingTimeText.setTextColor(remainingTimeTextColor);
        totalTimeText.setTextColor(totalTimeTextColor);
    }

    private void setTextColorWithAnimation(int remainingTimeTextColor, int totalTimeTextColor) {
        TextViewAnimationHelper.animateTextColor(remainingTimeText, remainingTimeTextColor);
        TextViewAnimationHelper.animateTextColor(totalTimeText, totalTimeTextColor);
    }
}