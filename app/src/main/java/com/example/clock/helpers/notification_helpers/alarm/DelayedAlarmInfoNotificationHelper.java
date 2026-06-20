package com.example.clock.helpers.notification_helpers.alarm;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.text.format.DateFormat;

import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.clock.R;
import com.example.clock.activities.other_activities.other_activities.MainActivity;
import com.example.clock.helpers.PendingIntentHelper;
import com.example.clock.helpers.notification_helpers.NotificationHelper;
import com.example.clock.others.others.time_objects.Alarm;
import com.example.clock.receivers.alarm.DelayedAlarmInfoNotificationActionReceiver;

import java.util.ArrayList;
import java.util.HashMap;

public class DelayedAlarmInfoNotificationHelper extends NotificationHelper {
    private static final String DELAYED_ALARM_INFO_NOTIFICATION_CHANNEL_ID = "DELAYED_ALARM_INFO_NOTIFICATION_CHANNEL";

    @RequiresApi(api = Build.VERSION_CODES.O)
    public static void createNotificationChannel(Context context, NotificationManager notificationManager) {
        createNotificationChannel(
                notificationManager,
                DELAYED_ALARM_INFO_NOTIFICATION_CHANNEL_ID,
                context.getString(R.string.delayed_alarm_info_notification_channel_description),
                NotificationManager.IMPORTANCE_DEFAULT,
                INFO_NOTIFICATION_GROUP_ID,
                getInfoNotificationGroupDescription(context)
        );
    }

    public static void updateNotification(Context context, ArrayList<Alarm> alarms, int alarmPosition) {
        NotificationManagerCompat notificationManagerCompat = NotificationManagerCompat.from(context);

        if (alarms == null) {
            notificationManagerCompat.cancel(alarmPosition);
            return;
        }

        Alarm alarm = alarms.get(alarmPosition);

        Notification notification = new NotificationCompat.Builder(context, DELAYED_ALARM_INFO_NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.drawable.delayed_alarm)
                .setContentTitle(context.getString(R.string.delayed_alarm_info_notification_title))
                .setContentText(alarm.delayedAlarm.time.getTimeInString3(context, DateFormat.is24HourFormat(context)))
                .setContentIntent(PendingIntentHelper.getActivity(context,
                        MainActivity.RequestCodeHelper.DELAYED_ALARM_INFO_NOTIFICATION_HELPER_REQUEST_CODE, MainActivity.class, null,
                        0, new HashMap<>() {{
                            put(MainActivity.PAGE_FRAGMENT_POSITION_ACCESS, MainActivity.ALARM_PAGE_FRAGMENT_POSITION);
                        }}))
                .addAction(new NotificationCompat.Action(
                        null,
                        context.getString(R.string.turn_off),
                        PendingIntentHelper.getAndUpdateBroadcastReceiver(
                                context,
                                alarmPosition,
                                DelayedAlarmInfoNotificationActionReceiver.class,
                                null,
                                new HashMap<>() {{
                                    put(Alarm.ALARM_POSITION_ACCESS, alarmPosition);
                                }}
                        )
                ))
                .build();

        notification.flags |= Notification.FLAG_NO_CLEAR;

        createAllNotificationChannels(context);

        notificationManagerCompat.notify(alarmPosition, notification);
    }
}