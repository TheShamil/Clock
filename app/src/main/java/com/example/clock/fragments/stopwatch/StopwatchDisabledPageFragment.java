package com.example.clock.fragments.stopwatch;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.clock.R;
import com.example.clock.fragments.PageFragment;
import com.example.clock.helpers.animation_helpers.ViewAnimationHelper;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.others.State;
import com.example.clock.others.others.Time;
import com.example.clock.others.others.time_objects.Stopwatch;
import com.example.clock.services.services.StopwatchService;

import java.util.ArrayList;

public class StopwatchDisabledPageFragment extends PageFragment {
    public StopwatchDisabledPageFragment() {
        super(21);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.stopwatch_disabled_page_fragment, container, false);

        getActionButtons(requireContext());

        setOnStartButtonClickListener();

        return view;
    }

    private void setOnStartButtonClickListener() {
        actionButtons[0].setOnClickListener(v -> {
            Context context = requireContext();

            ViewAnimationHelper.animateBounceClick(context, v);

            Stopwatch stopwatch = FileHelper.getStopwatch(context, true);

            if (stopwatch != null && stopwatch.state != State.STOPPED) return;

            FileHelper.saveStopwatch(context, new Stopwatch(new Time(), State.STARTED));
            FileHelper.saveFlags(context, new ArrayList<>());

            StopwatchService.start(context);

            replaceFragment(context, new StopwatchEnabledPageFragment());
        });
    }

    @Override
    public int[] getActionButtonIds() {
        return new int[]{R.id.stopwatch_start_button};
    }

    @Override
    public StopwatchDisabledPageFragment getNewInstanceToReplaceAnotherFragment() {
        return new StopwatchDisabledPageFragment();
    }
}