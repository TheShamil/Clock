package com.example.clock.receivers.alarm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.notification_helpers.alarm.NextAlarmInfoNotificationHelper;
import com.example.clock.others.others.time_objects.Alarm;

import java.util.ArrayList;

public class NextAlarmInfoNotificationCreationReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        ArrayList<Alarm> alarms = FileHelper.getAlarms(context);
        if (alarms == null) {
            NextAlarmInfoNotificationHelper.scheduleNotification(context, null);
            return;
        }

        int alarmPosition = intent.getIntExtra(Alarm.ALARM_POSITION_ACCESS, -1);
        if (alarmPosition == -1) return;

        NextAlarmInfoNotificationHelper.updateNotification(context, alarms, alarmPosition,
                NextAlarmInfoNotificationHelper.createNextAlarmNotificationPendingIntent(context, alarmPosition));
    }
}