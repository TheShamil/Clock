package com.example.clock.receivers.timer;

import android.content.Context;
import android.content.Intent;

import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.other_helpers.time_object_helpers.time_object_helpers.TimerHelper;
import com.example.clock.others.State;
import com.example.clock.others.others.time_objects.Timer;
import com.example.clock.receivers.StateChangingReceiver;
import com.example.clock.utilities.ChangeHandler;

import java.util.List;

public class TimerInfoNotificationActionReceiver extends StateChangingReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        if (isActionFalse(action)) return;

        Timer timer = FileHelper.getTimer(context, false);
        if (timer == null) return;
        else if (timer.state == State.STOPPED) {
            FileHelper.unlockTimerLock();
            return;
        }

        switch (action) {
            case START_ACTION:
                if (timer.state == State.STARTED) {
                    FileHelper.unlockTimerLock();
                    return;
                }
                TimerHelper.startTimer(context, timer);
                break;
            case PAUSE_ACTION:
                if (timer.state == State.PAUSED) {
                    FileHelper.unlockTimerLock();
                    return;
                }
                TimerHelper.pauseTimer(context, timer);
                break;
            case STOP_ACTION:
                TimerHelper.stopTimer(context, timer);
                break;
        }
        ChangeHandler.sendChangeActions(List.of(ChangeHandler.ChangeActionHelper.TIMER_STATE_CHANGE_ACTION));
    }
}