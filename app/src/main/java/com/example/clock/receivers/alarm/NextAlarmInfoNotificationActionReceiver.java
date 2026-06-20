package com.example.clock.receivers.alarm;

import android.content.Context;
import android.content.Intent;

import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.notification_helpers.alarm.NextAlarmInfoNotificationHelper;
import com.example.clock.helpers.other_helpers.time_object_helpers.time_object_helpers.AlarmsHelper;
import com.example.clock.others.others.time_objects.Alarm;
import com.example.clock.receivers.Receiver;
import com.example.clock.utilities.ChangeHandler;

import java.util.ArrayList;
import java.util.List;

public class NextAlarmInfoNotificationActionReceiver extends Receiver {
    public static final String TURN_OFF_ACTION = "TURN_OFF_ACTION", REMOVE_ACTION = "REMOVE_ACTION";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        if (isActionFalse(action)) return;

        ArrayList<Alarm> alarms = FileHelper.getAlarms(context);
        if (alarms == null) {
            NextAlarmInfoNotificationHelper.scheduleNotification(context, null);
            return;
        }

        int alarmPosition = intent.getIntExtra(Alarm.ALARM_POSITION_ACCESS, -1);
        if (alarmPosition == -1) return;

        Alarm alarm = alarms.get(alarmPosition);

        ArrayList<String> changeActions = new ArrayList<>(List.of(ChangeHandler.ChangeActionHelper.ALARMS_CHANGE_ACTION));

        if (action.equals(TURN_OFF_ACTION)) alarm.createAndCancel(context, alarmPosition);
        else if (AlarmsHelper.removeAlarmAndSaveItInTrash(context, alarms, alarm, alarmPosition))
            changeActions.add(ChangeHandler.ChangeActionHelper.ALARM_TRASH_CHANGE_ACTION);

        AlarmsHelper.updateAlarms(context, alarms);
        ChangeHandler.sendChangeActions(changeActions);
    }

    @Override
    protected boolean isActionFalse(String action) {
        return !action.equals(TURN_OFF_ACTION) && !action.equals(REMOVE_ACTION);
    }
}