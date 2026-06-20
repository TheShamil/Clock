package com.example.clock.helpers.notification_helpers.stopwatch;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.clock.R;
import com.example.clock.activities.other_activities.other_activities.MainActivity;
import com.example.clock.helpers.PendingIntentHelper;
import com.example.clock.helpers.notification_helpers.NotificationHelper;
import com.example.clock.helpers.notification_helpers.NotificationIdHelper;
import com.example.clock.others.others.time_objects.Stopwatch;
import com.example.clock.receivers.stopwatch.StopwatchInfoNotificationActionReceiver;

import java.util.HashMap;

public class StopwatchInfoNotificationHelper extends NotificationHelper {
    private static final String STOPWATCH_INFO_NOTIFICATION_CHANNEL_ID = "STOPWATCH_INFO_NOTIFICATION_CHANNEL";

    @RequiresApi(api = Build.VERSION_CODES.O)
    public static void createNotificationChannel(Context context, NotificationManager notificationManager) {
        createNotificationChannel(
                notificationManager,
                STOPWATCH_INFO_NOTIFICATION_CHANNEL_ID,
                context.getString(R.string.stopwatch_info_notification_channel_description),
                NotificationManager.IMPORTANCE_DEFAULT,
                INFO_NOTIFICATION_GROUP_ID,
                getInfoNotificationGroupDescription(context)
        );
    }

    public static synchronized Notification updateNotification(Context context, Stopwatch stopwatch, boolean notify) {
        NotificationManagerCompat notificationManagerCompat = NotificationManagerCompat.from(context);

        if (stopwatch == null) {
            notificationManagerCompat.cancel(NotificationIdHelper.STOPWATCH_INFO_NOTIFICATION_ID);
            return null;
        }

        NotificationCompat.Action firstAction;
        String contentTitle;

        switch (stopwatch.state) {
            case STARTED:
                firstAction = new NotificationCompat.Action(
                        null,
                        context.getString(R.string.pause_button),
                        PendingIntentHelper.getBroadcastReceiver(
                                context, 0, StopwatchInfoNotificationActionReceiver.class,
                                StopwatchInfoNotificationActionReceiver.PAUSE_ACTION, null
                        )
                );
                contentTitle = context.getString(R.string.stopwatch_is_started);
                break;
            case PAUSED:
                firstAction = new NotificationCompat.Action(
                        null,
                        context.getString(R.string.continue_button),
                        PendingIntentHelper.getBroadcastReceiver(
                                context, 0, StopwatchInfoNotificationActionReceiver.class,
                                StopwatchInfoNotificationActionReceiver.START_ACTION, null
                        )
                );
                contentTitle = context.getString(R.string.stopwatch_is_paused);
                break;
            case STOPPED:
            default:
                notificationManagerCompat.cancel(NotificationIdHelper.STOPWATCH_INFO_NOTIFICATION_ID);
                return null;
        }

        Notification notification = new NotificationCompat.Builder(context, STOPWATCH_INFO_NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.drawable.stopwatch)
                .setContentTitle(contentTitle)
                .setContentText(stopwatch.elapsedTime.getTimeInString4())
                .setContentIntent(PendingIntentHelper.getActivity(context,
                        MainActivity.RequestCodeHelper.STOPWATCH_INFO_NOTIFICATION_HELPER_REQUEST_CODE, MainActivity.class, null,
                        0, new HashMap<>() {{
                            put(MainActivity.PAGE_FRAGMENT_POSITION_ACCESS, MainActivity.STOPWATCH_PAGE_FRAGMENT_POSITION);
                        }}))
                .setPriority(Notification.PRIORITY_HIGH)
                .addAction(firstAction)
                .addAction(new NotificationCompat.Action(
                        null,
                        context.getString(R.string.stop_button),
                        PendingIntentHelper.getBroadcastReceiver(
                                context, 0, StopwatchInfoNotificationActionReceiver.class,
                                StopwatchInfoNotificationActionReceiver.STOP_ACTION, null
                        )
                ))
                .addAction(new NotificationCompat.Action(
                        null,
                        context.getString(R.string.flag_button),
                        PendingIntentHelper.getBroadcastReceiver(
                                context, 0, StopwatchInfoNotificationActionReceiver.class,
                                StopwatchInfoNotificationActionReceiver.FLAG_ACTION, null
                        )
                ))
                .build();

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) notification.flags |= Notification.FLAG_NO_CLEAR;

        createAllNotificationChannels(context);

        if (notify) notificationManagerCompat.notify(NotificationIdHelper.STOPWATCH_INFO_NOTIFICATION_ID, notification);
        return notification;
    }
}