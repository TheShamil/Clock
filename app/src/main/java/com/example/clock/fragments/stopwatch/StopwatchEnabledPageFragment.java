package com.example.clock.fragments.stopwatch;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clock.R;
import com.example.clock.fragments.PageFragment;
import com.example.clock.fragments.StateChangingPageFragment;
import com.example.clock.helpers.animation_helpers.TextViewAnimationHelper;
import com.example.clock.helpers.animation_helpers.ViewAnimationHelper;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.other_helpers.FlagsHelper;
import com.example.clock.helpers.other_helpers.time_object_helpers.time_object_helpers.StopwatchHelper;
import com.example.clock.lists.adapters.flag.FlagAdapter;
import com.example.clock.lists.edge_effect_factories.BounceEdgeEffectFactory;
import com.example.clock.others.State;
import com.example.clock.others.others.Flag;
import com.example.clock.others.others.time_objects.Stopwatch;
import com.example.clock.utilities.ChangeHandler;

import java.util.ArrayList;
import java.util.Objects;

public class StopwatchEnabledPageFragment extends StateChangingPageFragment<Stopwatch> {
    private TextView elapsedTimeText;

    private RecyclerView flagRecyclerView;
    private FlagAdapter flagAdapter;

    public StopwatchEnabledPageFragment() {
        super(22);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.stopwatch_enabled_page_fragment, container, false);

        Context context = requireContext();

        getActionButtons(context);
        initializeFields();
        findViewsById(view);

        setOnStartOrPauseButtonClickListener();
        setOnStopButtonClickListener();
        setOnFlagButtonClickListener();

        setFlagRecyclerView(context);

        update(context, getTimeObject(context, true), false);

        return view;
    }

    @SuppressLint("NotifyDataSetChanged")
    private void initializeFields() {
        setChangeHandler(new ChangeHandler(this, action -> {
            if (!action.equals(ChangeHandler.ChangeActionHelper.STOPWATCH_ELAPSED_TIME_CHANGE_ACTION)
                    && !action.equals(ChangeHandler.ChangeActionHelper.STOPWATCH_STATE_CHANGE_ACTION)
                    && !action.equals(ChangeHandler.ChangeActionHelper.STOPWATCH_FLAGS_CHANGE_ACTION)) return;

            Context context = requireContext();

            Stopwatch stopwatch = getTimeObject(context, true);
            if (stopwatch == null) return;

            switch (action) {
                case ChangeHandler.ChangeActionHelper.STOPWATCH_ELAPSED_TIME_CHANGE_ACTION:
                    elapsedTimeText.setText(stopwatch.elapsedTime.getTimeInString6());
                    break;
                case ChangeHandler.ChangeActionHelper.STOPWATCH_STATE_CHANGE_ACTION:
                    update(context, stopwatch, true);
                    break;
                case ChangeHandler.ChangeActionHelper.STOPWATCH_FLAGS_CHANGE_ACTION:
                    flagAdapter.notifyDataSetChanged();
                    break;
            }
        }));
    }

    private void findViewsById(View view) {
        elapsedTimeText = view.findViewById(R.id.elapsed_time_text);
        flagRecyclerView = view.findViewById(R.id.items_recycler_view);
    }

    private void setOnStartOrPauseButtonClickListener() {
        actionButtons[2].setOnClickListener(v -> {
            Context context = requireContext();

            ViewAnimationHelper.animateBounceClick(context, v);

            Stopwatch stopwatch = getTimeObjectWithChecking(context, false);
            if (stopwatch == null) return;

            if (stopwatch.state == State.STARTED) {
                StopwatchHelper.pauseStopwatch(context, stopwatch);

                actionButtons[2].setImageResource(R.drawable.start);
                TextViewAnimationHelper.animateTextColor(elapsedTimeText, getResources().getColor(R.color.paused_time_object_title_text_color));
            } else {
                StopwatchHelper.startStopwatch(context, stopwatch);

                actionButtons[2].setImageResource(R.drawable.pause);
                TextViewAnimationHelper.animateTextColor(elapsedTimeText, getResources().getColor(R.color.super_dark_gray));
            }
        });
    }

    private void setOnStopButtonClickListener() {
        actionButtons[1].setOnClickListener(v -> {
            Context context = requireContext();

            ViewAnimationHelper.animateBounceClick(context, v);

            Stopwatch stopwatch = getTimeObjectWithChecking(context, false);
            if (stopwatch == null) return;

            StopwatchHelper.stopStopwatch(context, stopwatch);

            replaceFragment(context, new StopwatchDisabledPageFragment());
        });
    }

    @SuppressLint("NotifyDataSetChanged")
    private void setOnFlagButtonClickListener() {
        actionButtons[0].setOnClickListener(v -> {
            Context context = requireContext();

            ViewAnimationHelper.animateBounceClick(context, v);

            Stopwatch stopwatch = getTimeObjectWithChecking(context, true);
            if (stopwatch == null) return;

            ArrayList<Flag> flags = FileHelper.getFlags(context);

            Boolean isAddingFlagPossible = FlagsHelper.isAddingFlagPossible(context, stopwatch, flags);
            if (isAddingFlagPossible == Boolean.TRUE) flagAdapter.notifyItemInserted(Objects.requireNonNull(flags).size() - 1);
            else if (isAddingFlagPossible == Boolean.FALSE) flagAdapter.notifyDataSetChanged();
        });
    }

    private void setFlagRecyclerView(Context context) {
        flagRecyclerView.setEdgeEffectFactory(new BounceEdgeEffectFactory());

        flagAdapter = new FlagAdapter(context);
        flagRecyclerView.setAdapter(flagAdapter);
    }

    @Override
    public int[] getActionButtonIds() {
        return new int[]{R.id.stopwatch_flag_button, R.id.stopwatch_stop_button, R.id.stopwatch_start_pause_button};
    }

    @Override
    public PageFragment getNewInstanceToReplaceAnotherFragment() {
        return new StopwatchEnabledPageFragment();
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void resume() {
        flagAdapter.notifyDataSetChanged();
        super.resume();
    }

    @Override
    protected Stopwatch getTimeObject(Context context, boolean unlockImmediatelyUponReceipt) {
        return FileHelper.getStopwatch(context, unlockImmediatelyUponReceipt);
    }

    @Override
    protected void unlockTimeObjectLock() {
        FileHelper.unlockStopwatchLock();
    }

    @Override
    protected void update(Context context, Stopwatch stopwatch, boolean animate) {
        if (stopwatch == null) replaceFragment(context, new StopwatchDisabledPageFragment());
        else if (stopwatch.state == State.STARTED) {
            elapsedTimeText.setText(stopwatch.elapsedTime.getTimeInString6());
            actionButtons[2].setImageResource(R.drawable.pause);

            int startedTimeObjectTitleTextColor = getResources().getColor(R.color.super_dark_gray);
            if (animate) TextViewAnimationHelper.animateTextColor(elapsedTimeText, startedTimeObjectTitleTextColor);
            else elapsedTimeText.setTextColor(startedTimeObjectTitleTextColor);
        } else if (stopwatch.state == State.PAUSED) {
            elapsedTimeText.setText(stopwatch.elapsedTime.getTimeInString6());
            actionButtons[2].setImageResource(R.drawable.start);

            int pausedTimeObjectTitleTextColor = getResources().getColor(R.color.paused_time_object_title_text_color);
            if (animate) TextViewAnimationHelper.animateTextColor(elapsedTimeText, pausedTimeObjectTitleTextColor);
            else elapsedTimeText.setTextColor(pausedTimeObjectTitleTextColor);
        } else replaceFragment(context, new StopwatchDisabledPageFragment());
    }
}