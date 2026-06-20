package com.example.clock.receivers.alarm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.notification_helpers.alarm.DelayedAlarmInfoNotificationHelper;
import com.example.clock.helpers.notification_helpers.alarm.NextAlarmInfoNotificationHelper;
import com.example.clock.helpers.notification_helpers.alarm.StartedAlarmsInfoNotificationHelper;
import com.example.clock.helpers.other_helpers.time_object_helpers.time_object_helpers.AlarmsHelper;
import com.example.clock.others.others.time_objects.Alarm;
import com.example.clock.utilities.ChangeHandler;

import java.util.ArrayList;
import java.util.List;

public class DelayedAlarmInfoNotificationActionReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        int alarmPosition = intent.getIntExtra(Alarm.ALARM_POSITION_ACCESS, -1);
        if (alarmPosition == -1) return;

        ArrayList<Alarm> alarms = FileHelper.getAlarms(context);
        if (alarms == null) {
            DelayedAlarmInfoNotificationHelper.updateNotification(context, null, alarmPosition);
            return;
        }

        Alarm alarm = alarms.get(alarmPosition);

        ArrayList<String> changeActions = new ArrayList<>(List.of(ChangeHandler.ChangeActionHelper.ALARMS_CHANGE_ACTION));

        if (alarm.alarmSettings.isRemovingAfterTriggering) {
            if (AlarmsHelper.removeAlarmAndSaveItInTrash(context, alarms, alarm, alarmPosition))
                changeActions.add(ChangeHandler.ChangeActionHelper.ALARM_TRASH_CHANGE_ACTION);
            StartedAlarmsInfoNotificationHelper.updateNotification(context, alarms, 0);
        } else {
            alarm.delayedAlarm.createAndCancel(context, alarmPosition);
            DelayedAlarmInfoNotificationHelper.updateNotification(context, null, alarmPosition);
            alarm.delayedAlarm.annulDelayedAlarmData();
        }

        NextAlarmInfoNotificationHelper.scheduleNotification(context, alarms);
        FileHelper.saveAlarms(context, alarms);
        ChangeHandler.sendChangeActions(changeActions);
    }
}