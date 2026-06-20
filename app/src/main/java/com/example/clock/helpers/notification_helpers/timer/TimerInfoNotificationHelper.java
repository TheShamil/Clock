package com.example.clock.helpers.notification_helpers.timer;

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
import com.example.clock.others.others.time_objects.Timer;
import com.example.clock.receivers.timer.TimerInfoNotificationActionReceiver;

import java.util.HashMap;

public class TimerInfoNotificationHelper extends NotificationHelper {
    private static final String TIMER_INFO_NOTIFICATION_CHANNEL_ID = "TIMER_INFO_NOTIFICATION_CHANNEL";

    @RequiresApi(api = Build.VERSION_CODES.O)
    public static void createNotificationChannel(Context context, NotificationManager notificationManager) {
        createNotificationChannel(
                notificationManager,
                TIMER_INFO_NOTIFICATION_CHANNEL_ID,
                context.getString(R.string.timer_info_notification_channel_description),
                NotificationManager.IMPORTANCE_DEFAULT,
                INFO_NOTIFICATION_GROUP_ID,
                getInfoNotificationGroupDescription(context)
        );
    }

    public static synchronized Notification updateNotification(Context context, Timer timer, boolean notify) {
        NotificationManagerCompat notificationManagerCompat = NotificationManagerCompat.from(context);

        if (timer == null) {
            notificationManagerCompat.cancel(NotificationIdHelper.TIMER_INFO_NOTIFICATION_ID);
            return null;
        }

        final NotificationCompat.Action firstAction;
        final String contentTitle;

        switch (timer.state) {
            case STARTED:
                firstAction = new NotificationCompat.Action(
                        null,
                        context.getString(R.string.pause_button),
                        PendingIntentHelper.getBroadcastReceiver(
                                context, 0, TimerInfoNotificationActionReceiver.class, TimerInfoNotificationActionReceiver.PAUSE_ACTION,
                                null
                        )
                );
                contentTitle = context.getString(R.string.timer_is_started);
                break;
            case PAUSED:
                firstAction = new NotificationCompat.Action(
                        null,
                        context.getString(R.string.continue_button),
                        PendingIntentHelper.getBroadcastReceiver(
                                context, 0, TimerInfoNotificationActionReceiver.class, TimerInfoNotificationActionReceiver.START_ACTION,
                                null
                        )
                );
                contentTitle = context.getString(R.string.timer_is_paused);
                break;
            case STOPPED:
            default:
                notificationManagerCompat.cancel(NotificationIdHelper.TIMER_INFO_NOTIFICATION_ID);
                return null;
        }

        Notification notification = new NotificationCompat.Builder(context, TIMER_INFO_NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.drawable.timer)
                .setContentTitle(contentTitle)
                .setContentText(timer.remainingTime.getTimeInString5())
                .setContentIntent(PendingIntentHelper.getActivity(context, MainActivity.RequestCodeHelper.TIMER_INFO_NOTIFICATION_HELPER_REQUEST_CODE,
                        MainActivity.class, null, 0, new HashMap<>() {{
                            put(MainActivity.PAGE_FRAGMENT_POSITION_ACCESS, MainActivity.TIMER_PAGE_FRAGMENT_POSITION);
                        }}))
                .setPriority(Notification.PRIORITY_HIGH)
                .addAction(firstAction)
                .addAction(new NotificationCompat.Action(
                        null,
                        context.getString(R.string.stop_button),
                        PendingIntentHelper.getBroadcastReceiver(
                                context, 0, TimerInfoNotificationActionReceiver.class, TimerInfoNotificationActionReceiver.STOP_ACTION,
                                null
                        )
                ))
                .build();

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) notification.flags |= Notification.FLAG_NO_CLEAR;

        createAllNotificationChannels(context);

        if (notify) notificationManagerCompat.notify(NotificationIdHelper.TIMER_INFO_NOTIFICATION_ID, notification);
        return notification;
    }
}