package com.example.clock.receivers.alarm;

import android.content.Context;
import android.content.Intent;

import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.notification_helpers.alarm.NextAlarmInfoNotificationHelper;
import com.example.clock.helpers.notification_helpers.alarm.StartedAlarmsInfoNotificationHelper;
import com.example.clock.helpers.other_helpers.time_object_helpers.time_object_helpers.AlarmsHelper;
import com.example.clock.others.others.time_objects.Alarm;
import com.example.clock.receivers.Receiver;
import com.example.clock.utilities.ChangeHandler;

import java.util.ArrayList;
import java.util.List;

public class StartedAlarmsNotificationActionReceiver extends Receiver {
    public static final String GO_TO_PAGE_ACTION = "GO_TO_PAGE_ACTION", TURN_OFF_ACTION = "TURN_OFF_ACTION", REMOVE_ACTION = "REMOVE_ACTION",
            PAGE_INDEX_ACCESS = "PAGE_INDEX";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        if (isActionFalse(action)) return;

        ArrayList<Alarm> alarms = FileHelper.getAlarms(context);
        if (alarms == null) {
            StartedAlarmsInfoNotificationHelper.updateNotification(context, null, -1);
            return;
        }

        int pageIndex = intent.getIntExtra(PAGE_INDEX_ACCESS, -1);
        if (pageIndex == -1) return;

        if (action.equals(TURN_OFF_ACTION) || action.equals(REMOVE_ACTION)) {
            int alarmPosition = intent.getIntExtra(Alarm.ALARM_POSITION_ACCESS, -1);
            if (alarmPosition == -1) return;

            Alarm alarm = alarms.get(alarmPosition);

            ArrayList<String> changeActions = new ArrayList<>(List.of(ChangeHandler.ChangeActionHelper.ALARMS_CHANGE_ACTION));

            if (action.equals(TURN_OFF_ACTION)) alarm.createAndCancel(context, alarmPosition);
            else if (AlarmsHelper.removeAlarmAndSaveItInTrash(context, alarms, alarm, alarmPosition))
                changeActions.add(ChangeHandler.ChangeActionHelper.ALARM_TRASH_CHANGE_ACTION);

            NextAlarmInfoNotificationHelper.scheduleNotification(context, alarms);
            FileHelper.saveAlarms(context, alarms);
            ChangeHandler.sendChangeActions(changeActions);

            ArrayList<Alarm> startedAlarms = new ArrayList<>();

            for (int i = 0; i < alarms.size(); i++) {
                Alarm alarm1 = alarms.get(i);
                if (alarm1.isStarted(context, i)) startedAlarms.add(alarm1);
            }

            if (pageIndex * StartedAlarmsInfoNotificationHelper.MAX_VALUE_OF_STARTED_ALARMS_IN_NOTIFICATION == startedAlarms.size()) pageIndex--;
        }

        StartedAlarmsInfoNotificationHelper.updateNotification(context, alarms, pageIndex);
    }

    @Override
    protected boolean isActionFalse(String action) {
        return !action.equals(GO_TO_PAGE_ACTION) && !action.equals(TURN_OFF_ACTION) && !action.equals(REMOVE_ACTION);
    }
}