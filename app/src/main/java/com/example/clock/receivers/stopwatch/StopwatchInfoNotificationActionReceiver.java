package com.example.clock.receivers.stopwatch;

import android.content.Context;
import android.content.Intent;

import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.other_helpers.FlagsHelper;
import com.example.clock.helpers.other_helpers.time_object_helpers.time_object_helpers.StopwatchHelper;
import com.example.clock.others.State;
import com.example.clock.others.others.time_objects.Stopwatch;
import com.example.clock.receivers.StateChangingReceiver;
import com.example.clock.utilities.ChangeHandler;

import java.util.List;

public class StopwatchInfoNotificationActionReceiver extends StateChangingReceiver {
    public static final String FLAG_ACTION = "FLAG_ACTION";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        if (isActionFalse(action)) return;

        Stopwatch stopwatch = FileHelper.getStopwatch(context, false);
        if (stopwatch == null) return;
        else if (stopwatch.state == State.STOPPED) {
            FileHelper.unlockStopwatchLock();
            return;
        }

        switch (action) {
            case START_ACTION:
                if (stopwatch.state == State.STARTED) {
                    FileHelper.unlockStopwatchLock();
                    return;
                }
                StopwatchHelper.startStopwatch(context, stopwatch);
                ChangeHandler.sendChangeActions(List.of(ChangeHandler.ChangeActionHelper.STOPWATCH_STATE_CHANGE_ACTION));
                break;
            case PAUSE_ACTION:
                if (stopwatch.state == State.PAUSED) {
                    FileHelper.unlockStopwatchLock();
                    return;
                }
                StopwatchHelper.pauseStopwatch(context, stopwatch);
                ChangeHandler.sendChangeActions(List.of(ChangeHandler.ChangeActionHelper.STOPWATCH_STATE_CHANGE_ACTION));
                break;
            case STOP_ACTION:
                StopwatchHelper.stopStopwatch(context, stopwatch);
                ChangeHandler.sendChangeActions(List.of(ChangeHandler.ChangeActionHelper.STOPWATCH_STATE_CHANGE_ACTION));
                break;
            case FLAG_ACTION:
                FileHelper.unlockStopwatchLock();
                if (FlagsHelper.isAddingFlagPossible(context, stopwatch, FileHelper.getFlags(context)) == null) return;
                ChangeHandler.sendChangeActions(List.of(ChangeHandler.ChangeActionHelper.STOPWATCH_FLAGS_CHANGE_ACTION));
                break;
        }
    }

    @Override
    protected boolean isActionFalse(String action) {
        return !action.equals(FLAG_ACTION) && super.isActionFalse(action);
    }
}