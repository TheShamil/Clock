package com.example.clock.utilities;

import androidx.annotation.NonNull;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import java.util.List;

public class ChangeHandler {
    private static ChangeLiveData changeLiveData;
    private final LifecycleOwner lifecycleOwner;
    private final Observer<String> changeObserver;

    public ChangeHandler(@NonNull LifecycleOwner lifecycleOwner, @NonNull Observer<String> changeObserver) {
        changeLiveData = getChangeLiveData();
        this.lifecycleOwner = lifecycleOwner;
        this.changeObserver = changeObserver;
    }

    public static void sendChangeActions(@NonNull List<String> changeActions) {
        if (changeActions.size() != 0) {
            ChangeLiveData changeLiveData = getChangeLiveData();
            for (String action : changeActions) changeLiveData.sendChangeAction(action);
        }
    }

    private static ChangeLiveData getChangeLiveData() {
        if (changeLiveData == null) changeLiveData = new ChangeLiveData();
        return changeLiveData;
    }

    public void observeChange() {
        ChangeHandler.sendChangeActions(List.of(ChangeHandler.ChangeActionHelper.NO_CHANGE_ACTION));
        changeLiveData.observe(lifecycleOwner, changeObserver);
    }

    public void removeChangeObserver() {
        changeLiveData.removeObserver(changeObserver);
    }

    private static class ChangeLiveData extends LiveData<String> {
        public void sendChangeAction(String changeAction) {
            setValue(changeAction);
        }
    }

    public static class ChangeActionHelper {
        public static final String NO_CHANGE_ACTION = "NO_CHANGE_ACTION",
                ALARMS_CHANGE_ACTION = "ALARMS_CHANGE_ACTION",
                ALARM_TRASH_CHANGE_ACTION = "ALARM_TRASH_CHANGE_ACTION",
                HISTORY_CHANGE_ACTION = "HISTORY_CHANGE_ACTION",
                STOPWATCH_ELAPSED_TIME_CHANGE_ACTION = "STOPWATCH_ELAPSED_TIME_CHANGE_ACTION",
                STOPWATCH_STATE_CHANGE_ACTION = "STOPWATCH_STATE_CHANGE_ACTION",
                STOPWATCH_FLAGS_CHANGE_ACTION = "STOPWATCH_FLAGS_CHANGE_ACTION",
                TIMER_REMAINING_TIME_CHANGE_ACTION = "TIMER_REMAINING_TIME_CHANGE_ACTION",
                TIMER_STATE_CHANGE_ACTION = "TIMER_STATE_CHANGE_ACTION";
    }
}