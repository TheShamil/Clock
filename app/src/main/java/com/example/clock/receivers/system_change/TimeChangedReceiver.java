package com.example.clock.receivers.system_change;

import android.content.Context;
import android.content.Intent;

import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.notification_helpers.alarm.DelayedAlarmInfoNotificationHelper;
import com.example.clock.helpers.notification_helpers.alarm.NextAlarmInfoNotificationHelper;
import com.example.clock.helpers.notification_helpers.alarm.StartedAlarmsInfoNotificationHelper;
import com.example.clock.others.others.time_objects.Alarm;
import com.example.clock.receivers.Receiver;

import java.util.ArrayList;

public class TimeChangedReceiver extends Receiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (isActionFalse(intent.getAction())) return;

        restartAlarms(context);
    }

    private void restartAlarms(Context context) {
        ArrayList<Alarm> alarms = FileHelper.getAlarms(context);

        if (alarms != null)
            for (int i = 0; i < alarms.size(); i++) {
                Alarm alarm = alarms.get(i);
                if (alarm.isStarted(context, i)) alarm.createAndRestart(context, i);
                if (alarm.delayedAlarm.isStarted(context, i)) {
                    alarm.delayedAlarm.createAndRestart(context, i);
                    DelayedAlarmInfoNotificationHelper.updateNotification(context, alarms, i);
                }
            }

        NextAlarmInfoNotificationHelper.scheduleNotification(context, alarms);
        StartedAlarmsInfoNotificationHelper.updateNotification(context, alarms, 0);
    }

    @Override
    protected boolean isActionFalse(String action) {
        return !action.equals(Intent.ACTION_DATE_CHANGED) && !action.equals(Intent.ACTION_TIME_CHANGED)
                && !action.equals(Intent.ACTION_TIMEZONE_CHANGED);
    }
}