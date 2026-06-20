package com.example.clock.fragments.timer;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.NumberPicker;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.clock.R;
import com.example.clock.fragments.PageFragment;
import com.example.clock.helpers.animation_helpers.ViewAnimationHelper;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.view_helpers.NumberPickerHelper;
import com.example.clock.others.State;
import com.example.clock.others.others.Time;
import com.example.clock.others.others.time_objects.Timer;
import com.example.clock.services.services.TimerService;

public class TimerDisabledPageFragment extends PageFragment {
    private static final String TIME_ACCESS = "TIME";

    private Time time;

    public TimerDisabledPageFragment() {
        super(31);
    }

    public static TimerDisabledPageFragment newInstance(Time time) {
        TimerDisabledPageFragment timerDisabledPageFragment = new TimerDisabledPageFragment();

        Bundle arguments = new Bundle();
        arguments.putSerializable(TIME_ACCESS, time);
        timerDisabledPageFragment.setArguments(arguments);

        return timerDisabledPageFragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.timer_disabled_page_fragment, container, false);

        getActionButtons(requireContext());
        getData();

        setHourPicker(view);
        setMinutePicker(view);
        setSecondPicker(view);

        setOnStartButtonClickListener();

        return view;
    }

    private void getData() {
        Bundle arguments = getArguments();
        if (arguments != null) time = (Time) arguments.getSerializable(TIME_ACCESS);
    }

    private void setHourPicker(View view) {
        NumberPicker hourPicker = view.findViewById(R.id.hour_picker);
        NumberPickerHelper.setTimeNumberPicker(hourPicker, 0, 23, time.hour);
        hourPicker.setOnValueChangedListener((picker, oldVal, newVal) -> time.hour = newVal);
    }

    private void setMinutePicker(View view) {
        NumberPicker minutePicker = view.findViewById(R.id.minute_picker);
        NumberPickerHelper.setTimeNumberPicker(minutePicker, 0, 59, time.minute);
        minutePicker.setOnValueChangedListener((picker, oldVal, newVal) -> time.minute = newVal);
    }

    private void setSecondPicker(View view) {
        NumberPicker secondPicker = view.findViewById(R.id.second_picker);
        NumberPickerHelper.setTimeNumberPicker(secondPicker, 0, 59, time.second);
        secondPicker.setOnValueChangedListener((picker, oldVal, newVal) -> time.second = newVal);
    }

    private void setOnStartButtonClickListener() {
        actionButtons[0].setOnClickListener(v -> {
            Context context = requireContext();

            ViewAnimationHelper.animateBounceClick(context, v);

            if (time.hour != 0 || time.minute != 0 || time.second != 0) {
                Timer timer = FileHelper.getTimer(context, true);

                if (timer != null && timer.state != State.STOPPED) return;

                FileHelper.saveTimer(context, new Timer(time, State.STARTED));

                TimerService.start(context);

                replaceFragment(context, new TimerEnabledPageFragment());
            }
        });
    }

    @Override
    public int[] getActionButtonIds() {
        return new int[]{R.id.timer_start_button};
    }

    @Override
    public PageFragment getNewInstanceToReplaceAnotherFragment() {
        TimerDisabledPageFragment newFragment = new TimerDisabledPageFragment();
        newFragment.setArguments(getArguments());
        return newFragment;
    }
}