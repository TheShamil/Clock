package com.example.clock.helpers.notification_helpers;

import android.app.NotificationChannel;
import android.app.NotificationChannelGroup;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

import androidx.annotation.RequiresApi;

import com.example.clock.R;
import com.example.clock.helpers.notification_helpers.alarm.AlarmTriggeringNotificationHelper;
import com.example.clock.helpers.notification_helpers.alarm.DelayedAlarmInfoNotificationHelper;
import com.example.clock.helpers.notification_helpers.alarm.NextAlarmInfoNotificationHelper;
import com.example.clock.helpers.notification_helpers.alarm.StartedAlarmsInfoNotificationHelper;
import com.example.clock.helpers.notification_helpers.stopwatch.StopwatchInfoNotificationHelper;
import com.example.clock.helpers.notification_helpers.stub.StubNotificationHelper;
import com.example.clock.helpers.notification_helpers.timer.TimerInfoNotificationHelper;
import com.example.clock.helpers.notification_helpers.timer.TimerTriggeringNotificationHelper;

public abstract class NotificationHelper {
    protected static final String INFO_NOTIFICATION_GROUP_ID = "INFO_NOTIFICATION_GROUP",
            TRIGGERING_NOTIFICATION_GROUP_ID = "TRIGGERING_NOTIFICATION_GROUP";

    protected static String getInfoNotificationGroupDescription(Context context) {
        return context.getString(R.string.info_notification_group_description);
    }

    protected static String getTriggeringNotificationGroupDescription(Context context) {
        return context.getString(R.string.triggering_notification_group_description);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    protected static void createNotificationChannel(NotificationManager notificationManager, String channelId, String channelDescription,
                                                    int channelImportance, String groupId, String groupDescription) {
        if (notificationManager.getNotificationChannel(channelId) == null) {
            NotificationChannel channel = new NotificationChannel(channelId, channelDescription, channelImportance);
            channel.setSound(null, null);

            if (groupId != null && groupDescription != null) if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                if (notificationManager.getNotificationChannelGroup(groupId) == null)
                    notificationManager.createNotificationChannelGroup(new NotificationChannelGroup(groupId, groupDescription));

                channel.setGroup(groupId);
            }
            notificationManager.createNotificationChannel(channel);
        }
    }

    protected static synchronized void createAllNotificationChannels(Context context) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);

            AlarmTriggeringNotificationHelper.createNotificationChannel(context, notificationManager);
            DelayedAlarmInfoNotificationHelper.createNotificationChannel(context, notificationManager);
            NextAlarmInfoNotificationHelper.createNotificationChannel(context, notificationManager);
            StartedAlarmsInfoNotificationHelper.createNotificationChannel(context, notificationManager);
            StopwatchInfoNotificationHelper.createNotificationChannel(context, notificationManager);
            StubNotificationHelper.createNotificationChannel(context, notificationManager);
            TimerInfoNotificationHelper.createNotificationChannel(context, notificationManager);
            TimerTriggeringNotificationHelper.createNotificationChannel(context, notificationManager);
        }
    }
}