package com.example.clock.helpers.notification_helpers.alarm;

import android.app.NotificationManager;
import android.content.Context;
import android.content.res.Resources;
import android.os.Build;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.RemoteViews;

import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.clock.R;
import com.example.clock.activities.other_activities.other_activities.MainActivity;
import com.example.clock.helpers.PendingIntentHelper;
import com.example.clock.helpers.StringHelper;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.notification_helpers.NotificationHelper;
import com.example.clock.helpers.notification_helpers.NotificationIdHelper;
import com.example.clock.others.others.Time;
import com.example.clock.others.others.time_objects.Alarm;
import com.example.clock.receivers.alarm.StartedAlarmsNotificationActionReceiver;

import java.util.ArrayList;
import java.util.HashMap;

public class StartedAlarmsInfoNotificationHelper extends NotificationHelper {
    public static final int MAX_VALUE_OF_STARTED_ALARMS_IN_NOTIFICATION = 3;
    private static final String STARTED_ALARMS_INFO_NOTIFICATION_CHANNEL_ID = "STARTED_ALARMS_INFO_NOTIFICATION_CHANNEL";

    @RequiresApi(api = Build.VERSION_CODES.O)
    public static void createNotificationChannel(Context context, NotificationManager notificationManager) {
        createNotificationChannel(
                notificationManager,
                STARTED_ALARMS_INFO_NOTIFICATION_CHANNEL_ID,
                context.getString(R.string.started_alarms_info_channel_description),
                NotificationManager.IMPORTANCE_DEFAULT,
                INFO_NOTIFICATION_GROUP_ID,
                getInfoNotificationGroupDescription(context)
        );
    }

    public static void updateNotification(Context context, ArrayList<Alarm> alarms, int pageIndex) {
        if (!FileHelper.getDefaultAlarmSettings(context).isStartedAlarmsInfoNotification)
            return;

        NotificationManagerCompat notificationManagerCompat = NotificationManagerCompat.from(context);

        RemoteViews extendedRemoteViews = getExtendedRemoteViews(context, alarms, pageIndex);
        if (extendedRemoteViews == null) {
            notificationManagerCompat.cancel(NotificationIdHelper.STARTED_ALARMS_INFO_NOTIFICATION_ID);
            return;
        }

        createAllNotificationChannels(context);

        notificationManagerCompat.notify(NotificationIdHelper.STARTED_ALARMS_INFO_NOTIFICATION_ID, new NotificationCompat.Builder(context,
                STARTED_ALARMS_INFO_NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.drawable.alarm)
                .setContentTitle(context.getString(R.string.started_alarms_info_notification_title))
                .setContentText(context.getString(R.string.started_alarms_info_notification_description))
                .setContentIntent(PendingIntentHelper.getActivity(context,
                        MainActivity.RequestCodeHelper.STARTED_ALARMS_INFO_NOTIFICATION_HELPER_REQUEST_CODE, MainActivity.class, null,
                        0, new HashMap<>() {{
                            put(MainActivity.PAGE_FRAGMENT_POSITION_ACCESS, MainActivity.ALARM_PAGE_FRAGMENT_POSITION);
                        }}))
                .setCustomBigContentView(extendedRemoteViews)
                .setStyle(new NotificationCompat.DecoratedCustomViewStyle())
                .build()
        );
    }

    private static RemoteViews getExtendedRemoteViews(Context context, ArrayList<Alarm> alarms, int pageIndex) {
        if (alarms == null || pageIndex < 0) return null;

        ArrayList<Alarm> startedAlarms = new ArrayList<>();
        ArrayList<Integer> alarmPositions = new ArrayList<>();

        for (int i = 0; i < alarms.size(); i++) {
            Alarm alarm = alarms.get(i);
            if (alarm.isStarted(context, i)) {
                startedAlarms.add(alarm);
                alarmPositions.add(i);
            }
        }

        if (startedAlarms.size() == 0) return null;

        final String packageName = context.getPackageName();
        final Resources resources = context.getResources();

        int firstStartedAlarmPosition = pageIndex * MAX_VALUE_OF_STARTED_ALARMS_IN_NOTIFICATION, minPageIndex = 0,
                maxPageIndex = (startedAlarms.size() - 1) / MAX_VALUE_OF_STARTED_ALARMS_IN_NOTIFICATION;

        ArrayList<Alarm> requiredStartedAlarms = new ArrayList<>();
        ArrayList<Integer> requiredStartedAlarmPositions = new ArrayList<>(), requiredAlarmPositions = new ArrayList<>();

        for (int i = firstStartedAlarmPosition; i < startedAlarms.size(); i++)
            if (i != firstStartedAlarmPosition + MAX_VALUE_OF_STARTED_ALARMS_IN_NOTIFICATION) {
                requiredStartedAlarms.add(startedAlarms.get(i));
                requiredStartedAlarmPositions.add(i);
                requiredAlarmPositions.add(alarmPositions.get(i));
            } else break;

        RemoteViews extendedRemoteViews = new RemoteViews(packageName, R.layout.started_alarms_info_notification_expanded);

        if (pageIndex != minPageIndex) {
            extendedRemoteViews.setOnClickPendingIntent(R.id.go_to_previous_page_button, PendingIntentHelper.getAndUpdateBroadcastReceiver(
                    context, 0, StartedAlarmsNotificationActionReceiver.class, StartedAlarmsNotificationActionReceiver.GO_TO_PAGE_ACTION,
                    new HashMap<>() {{
                        put(StartedAlarmsNotificationActionReceiver.PAGE_INDEX_ACCESS, pageIndex - 1);
                    }}));

            extendedRemoteViews.setOnClickPendingIntent(R.id.previous_page_button, PendingIntentHelper.getAndUpdateBroadcastReceiver(
                    context, 1, StartedAlarmsNotificationActionReceiver.class, StartedAlarmsNotificationActionReceiver.GO_TO_PAGE_ACTION,
                    new HashMap<>() {{
                        put(StartedAlarmsNotificationActionReceiver.PAGE_INDEX_ACCESS, pageIndex - 1);
                    }}));

            extendedRemoteViews.setTextViewText(R.id.previous_page_button, StringHelper.getIntegerInString(pageIndex));
        }

        if (pageIndex != maxPageIndex) {
            extendedRemoteViews.setOnClickPendingIntent(R.id.go_to_next_page_button, PendingIntentHelper.getAndUpdateBroadcastReceiver(
                    context, 2, StartedAlarmsNotificationActionReceiver.class,
                    StartedAlarmsNotificationActionReceiver.GO_TO_PAGE_ACTION, new HashMap<>() {{
                        put(StartedAlarmsNotificationActionReceiver.PAGE_INDEX_ACCESS, pageIndex + 1);
                    }}));

            extendedRemoteViews.setOnClickPendingIntent(R.id.next_page_button, PendingIntentHelper.getAndUpdateBroadcastReceiver(
                    context, 3, StartedAlarmsNotificationActionReceiver.class,
                    StartedAlarmsNotificationActionReceiver.GO_TO_PAGE_ACTION, new HashMap<>() {{
                        put(StartedAlarmsNotificationActionReceiver.PAGE_INDEX_ACCESS, pageIndex + 1);
                    }}));

            extendedRemoteViews.setTextViewText(R.id.next_page_button, StringHelper.getIntegerInString(pageIndex + 2));
        }

        if (pageIndex != minPageIndex && pageIndex != minPageIndex + 1) {
            extendedRemoteViews.setOnClickPendingIntent(R.id.first_page_button, PendingIntentHelper.getAndUpdateBroadcastReceiver(
                    context, 4, StartedAlarmsNotificationActionReceiver.class,
                    StartedAlarmsNotificationActionReceiver.GO_TO_PAGE_ACTION, new HashMap<>() {{
                        put(StartedAlarmsNotificationActionReceiver.PAGE_INDEX_ACCESS, minPageIndex);
                    }}));

            extendedRemoteViews.setTextViewText(R.id.first_page_button, StringHelper.getIntegerInString(minPageIndex + 1));
        }

        if (pageIndex != maxPageIndex && pageIndex != maxPageIndex - 1) {
            extendedRemoteViews.setOnClickPendingIntent(R.id.last_page_button, PendingIntentHelper.getAndUpdateBroadcastReceiver(
                    context, 5, StartedAlarmsNotificationActionReceiver.class,
                    StartedAlarmsNotificationActionReceiver.GO_TO_PAGE_ACTION, new HashMap<>() {{
                        put(StartedAlarmsNotificationActionReceiver.PAGE_INDEX_ACCESS, maxPageIndex);
                    }}));

            extendedRemoteViews.setTextViewText(R.id.last_page_button, StringHelper.getIntegerInString(maxPageIndex + 1));
        }

        extendedRemoteViews.setTextViewText(R.id.current_page_text, StringHelper.getIntegerInString(pageIndex + 1));

        for (int i = MAX_VALUE_OF_STARTED_ALARMS_IN_NOTIFICATION - 1; i >= requiredStartedAlarms.size(); i--)
            extendedRemoteViews.setViewVisibility(getResourceId(resources, packageName, "started_alarm_layout_" + i), View.INVISIBLE);

        for (int i = 0; i < requiredStartedAlarms.size(); i++) {
            Alarm startedAlarm = requiredStartedAlarms.get(i);
            extendedRemoteViews.setTextViewText(getResourceId(resources, packageName, "started_alarm_info_text_" + i),
                    StringHelper.getIntegerInString(requiredStartedAlarmPositions.get(i) + 1) + context.getString(R.string.full_stop) + " "
                            + Time.getExactTime(Time.getCurrentTime(), startedAlarm.alarmSettings.time,
                            startedAlarm.alarmSettings.repeat).getTimeInString3(context, DateFormat.is24HourFormat(context)));

            int i1 = i;
            extendedRemoteViews.setOnClickPendingIntent(getResourceId(resources, packageName, "turn_off_started_alarm_button_" + i),
                    PendingIntentHelper.getAndUpdateBroadcastReceiver(context, i, StartedAlarmsNotificationActionReceiver.class,
                            StartedAlarmsNotificationActionReceiver.TURN_OFF_ACTION, new HashMap<>() {{
                                put(Alarm.ALARM_POSITION_ACCESS, requiredAlarmPositions.get(i1));
                                put(StartedAlarmsNotificationActionReceiver.PAGE_INDEX_ACCESS, pageIndex);
                            }}));
            extendedRemoteViews.setOnClickPendingIntent(getResourceId(resources, packageName, "remove_started_alarm_button_" + i),
                    PendingIntentHelper.getAndUpdateBroadcastReceiver(context, i, StartedAlarmsNotificationActionReceiver.class,
                            StartedAlarmsNotificationActionReceiver.REMOVE_ACTION, new HashMap<>() {{
                                put(Alarm.ALARM_POSITION_ACCESS, requiredAlarmPositions.get(i1));
                                put(StartedAlarmsNotificationActionReceiver.PAGE_INDEX_ACCESS, pageIndex);
                            }}));
        }
        return extendedRemoteViews;
    }

    private static int getResourceId(Resources resources, String packageName, String stringId) {
        try {
            return resources.getIdentifier(stringId, "id", packageName);
        } catch (Exception e) {
            return -1;
        }
    }
}