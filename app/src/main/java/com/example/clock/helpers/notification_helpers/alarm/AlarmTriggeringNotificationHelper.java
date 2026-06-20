package com.example.clock.helpers.notification_helpers.alarm;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.os.Build;
import android.text.format.DateFormat;

import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.clock.R;
import com.example.clock.activities.other_activities.other_activities.TriggeringActivity;
import com.example.clock.helpers.PendingIntentHelper;
import com.example.clock.helpers.notification_helpers.NotificationHelper;
import com.example.clock.helpers.notification_helpers.NotificationIdHelper;
import com.example.clock.others.others.time_objects.time_object_settings.HistoryObjectSettings;
import com.example.clock.receivers.triggering_service.TriggeringServiceActionReceiver;

import java.util.HashMap;

public class AlarmTriggeringNotificationHelper extends NotificationHelper {
    private static final String ALARM_TRIGGERING_NOTIFICATION_CHANNEL_ID = "ALARM_TRIGGERING_NOTIFICATION_CHANNEL";

    @RequiresApi(api = Build.VERSION_CODES.O)
    public static void createNotificationChannel(Context context, NotificationManager notificationManager) {
        createNotificationChannel(
                notificationManager,
                ALARM_TRIGGERING_NOTIFICATION_CHANNEL_ID,
                context.getString(R.string.alarm_triggering_notification_channel_description),
                NotificationManager.IMPORTANCE_HIGH,
                TRIGGERING_NOTIFICATION_GROUP_ID,
                getTriggeringNotificationGroupDescription(context)
        );
    }

    public static Notification updateNotification(Context context, HistoryObjectSettings historyObjectSettings, boolean notify) {
        NotificationManagerCompat notificationManagerCompat = NotificationManagerCompat.from(context);

        if (historyObjectSettings == null) {
            notificationManagerCompat.cancel(NotificationIdHelper.ALARM_TRIGGERING_NOTIFICATION_ID);
            return null;
        }

        PendingIntent notificationPendingIntent = PendingIntentHelper.getActivity(context,
                TriggeringActivity.RequestCodeHelper.ALARM_TRIGGERING_NOTIFICATION_HELPER_REQUEST_CODE, TriggeringActivity.class, null,
                PendingIntent.FLAG_UPDATE_CURRENT, new HashMap<>() {{
                    put(TriggeringActivity.HISTORY_OBJECT_SETTINGS_ACCESS, historyObjectSettings);
                }});

        Notification notification = new NotificationCompat.Builder(context, ALARM_TRIGGERING_NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.drawable.alarm)
                .setContentTitle(context.getString(R.string.alarm))
                .setContentText(historyObjectSettings.time.getTimeInString2(context, DateFormat.is24HourFormat(context)))
                .setContentIntent(notificationPendingIntent)
                .setFullScreenIntent(notificationPendingIntent, true)
                .setPriority(Notification.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .addAction(new NotificationCompat.Action(
                        null,
                        context.getString(R.string.stop_button),
                        PendingIntentHelper.getBroadcastReceiver(
                                context, 0, TriggeringServiceActionReceiver.class,
                                TriggeringServiceActionReceiver.STOP_TRIGGERING_ACTION, null
                        )
                ))
                .addAction(new NotificationCompat.Action(
                        null,
                        context.getString(R.string.delay_button),
                        PendingIntentHelper.getBroadcastReceiver(
                                context, 0, TriggeringServiceActionReceiver.class,
                                TriggeringServiceActionReceiver.DELAY_TRIGGERING_ACTION, null
                        )
                ))
                //.setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
                .build();

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) notification.flags |= Notification.FLAG_NO_CLEAR;

        createAllNotificationChannels(context);

        if (notify) notificationManagerCompat.notify(NotificationIdHelper.ALARM_TRIGGERING_NOTIFICATION_ID, notification);
        return notification;
    }
}