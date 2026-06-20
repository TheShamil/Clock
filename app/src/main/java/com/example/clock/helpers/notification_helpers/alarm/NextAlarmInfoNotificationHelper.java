package com.example.clock.helpers.notification_helpers.alarm;

import android.app.AlarmManager;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.os.Build;
import android.os.SystemClock;
import android.text.format.DateFormat;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.clock.R;
import com.example.clock.activities.other_activities.other_activities.MainActivity;
import com.example.clock.helpers.PendingIntentHelper;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.notification_helpers.NotificationHelper;
import com.example.clock.helpers.notification_helpers.NotificationIdHelper;
import com.example.clock.others.others.Time;
import com.example.clock.others.others.repeats.Repeat;
import com.example.clock.others.others.time_objects.Alarm;
import com.example.clock.receivers.alarm.NextAlarmInfoNotificationActionReceiver;
import com.example.clock.receivers.alarm.NextAlarmInfoNotificationCreationReceiver;

import java.util.ArrayList;
import java.util.HashMap;

public class NextAlarmInfoNotificationHelper extends NotificationHelper {
    private static final String NEXT_ALARM_INFO_NOTIFICATION_CHANNEL_ID = "NEXT_ALARM_INFO_NOTIFICATION_CHANNEL";

    @RequiresApi(api = Build.VERSION_CODES.O)
    public static void createNotificationChannel(Context context, NotificationManager notificationManager) {
        createNotificationChannel(
                notificationManager,
                NEXT_ALARM_INFO_NOTIFICATION_CHANNEL_ID,
                context.getString(R.string.next_alarm_info_notification_channel_description),
                NotificationManager.IMPORTANCE_DEFAULT,
                INFO_NOTIFICATION_GROUP_ID,
                getInfoNotificationGroupDescription(context)
        );
    }

    public static void scheduleNotification(Context context, ArrayList<Alarm> alarms) {
        long nextAlarmNotificationTimeInMillis = FileHelper.getDefaultAlarmSettings(context).nextAlarmNotificationTime.getTimeInMillis();
        if (nextAlarmNotificationTimeInMillis == 0) return;

        Time currentTime = Time.getCurrentTime();

        int alarmPosition = getPositionOfAlarmWithMinRemainingTime(context, currentTime, alarms);
        PendingIntent nextAlarmNotificationPendingIntent = createNextAlarmNotificationPendingIntent(context, alarmPosition);

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        alarmManager.cancel(nextAlarmNotificationPendingIntent);
        NotificationManagerCompat.from(context).cancel(NotificationIdHelper.NEXT_ALARM_INFO_NOTIFICATION_ID);

        if (alarmPosition == -1) return;

        Alarm alarmWithMinRemainingTime = alarms.get(alarmPosition);

        long nextAlarmNotificationRemainingTimeInMillis = Time.getDurationBetweenTimes(currentTime, alarmWithMinRemainingTime.alarmSettings.time,
                alarmWithMinRemainingTime.alarmSettings.repeat).getTimeInMillis() - nextAlarmNotificationTimeInMillis;

        if (nextAlarmNotificationRemainingTimeInMillis > 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.ELAPSED_REALTIME_WAKEUP,
                        SystemClock.elapsedRealtime() + nextAlarmNotificationRemainingTimeInMillis,
                        nextAlarmNotificationPendingIntent
                );
            else alarmManager.setExact(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    SystemClock.elapsedRealtime() + nextAlarmNotificationRemainingTimeInMillis,
                    nextAlarmNotificationPendingIntent
            );
        else updateNotification(context, alarms, alarmPosition, nextAlarmNotificationPendingIntent);
    }

    private static int getPositionOfAlarmWithMinRemainingTime(Context context, Time currentTime, ArrayList<Alarm> alarms) {
        if (alarms != null) {
            ArrayList<Alarm> startedAlarms = new ArrayList<>();
            for (int i = 0; i < alarms.size(); i++) {
                Alarm alarm = alarms.get(i);
                if (alarm.isStarted(context, i)) startedAlarms.add(alarm);
            }

            ArrayList<Alarm> delayedAlarms = new ArrayList<>();
            for (int i = 0; i < alarms.size(); i++) {
                Alarm alarm = alarms.get(i);
                if (alarm.delayedAlarm.isStarted(context, i)) delayedAlarms.add(alarm);
            }

            if (startedAlarms.size() != 0) {
                Alarm firstAlarm = startedAlarms.get(0);

                Time timeOfAlarmWithMinRemainingTime = firstAlarm.alarmSettings.time;
                Time minRemainingTime = Time.getDurationBetweenTimes(currentTime, firstAlarm.alarmSettings.time, firstAlarm.alarmSettings.repeat);

                for (int i = 1; i < startedAlarms.size(); i++) {
                    Alarm startedAlarm = startedAlarms.get(i);

                    Time remainingTime = Time.getDurationBetweenTimes(currentTime, startedAlarm.alarmSettings.time,
                            startedAlarm.alarmSettings.repeat);

                    if (minRemainingTime.compareTo(remainingTime) > 0) {
                        minRemainingTime = remainingTime;
                        timeOfAlarmWithMinRemainingTime = startedAlarm.alarmSettings.time;
                    }
                }

                for (int i = 0; i < delayedAlarms.size(); i++) {
                    Time remainingTime = Time.getDurationBetweenTimes(currentTime, delayedAlarms.get(i).delayedAlarm.time, Repeat.getOnce());

                    if (minRemainingTime.compareTo(remainingTime) >= 0) return -1;
                }

                for (int i = 0; i < alarms.size(); i++) if (alarms.get(i).alarmSettings.time.equals(timeOfAlarmWithMinRemainingTime)) return i;
            }
        }
        return -1;
    }

    public static void updateNotification(@NonNull Context context, @NonNull ArrayList<Alarm> alarms, int alarmPosition,
                                          @NonNull PendingIntent nextAlarmNotificationPendingIntent) {
        nextAlarmNotificationPendingIntent.cancel();

        NotificationManagerCompat notificationManagerCompat = NotificationManagerCompat.from(context);

        createAllNotificationChannels(context);

        Alarm alarm = alarms.get(alarmPosition);

        notificationManagerCompat.notify(NotificationIdHelper.NEXT_ALARM_INFO_NOTIFICATION_ID, new NotificationCompat.Builder(context,
                NEXT_ALARM_INFO_NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.drawable.alarm)
                .setContentTitle(context.getString(R.string.next_alarm_info_notification_title))
                .setContentText(Time.getExactTime(Time.getCurrentTime(), alarm.alarmSettings.time, alarm.alarmSettings.repeat)
                        .getTimeInString3(context, DateFormat.is24HourFormat(context)))
                .setContentIntent(PendingIntentHelper.getActivity(context,
                        MainActivity.RequestCodeHelper.NEXT_ALARM_INFO_NOTIFICATION_HELPER_REQUEST_CODE, MainActivity.class, null,
                        0, new HashMap<>() {{
                            put(MainActivity.PAGE_FRAGMENT_POSITION_ACCESS, MainActivity.ALARM_PAGE_FRAGMENT_POSITION);
                        }}))
                .addAction(new NotificationCompat.Action(
                        null,
                        context.getString(R.string.turn_off),
                        PendingIntentHelper.getAndUpdateBroadcastReceiver(
                                context,
                                0,
                                NextAlarmInfoNotificationActionReceiver.class,
                                NextAlarmInfoNotificationActionReceiver.TURN_OFF_ACTION,
                                new HashMap<>() {{
                                    put(Alarm.ALARM_POSITION_ACCESS, alarmPosition);
                                }}
                        )
                ))
                .addAction(new NotificationCompat.Action(
                        null,
                        context.getString(R.string.remove_button),
                        PendingIntentHelper.getAndUpdateBroadcastReceiver(
                                context,
                                0,
                                NextAlarmInfoNotificationActionReceiver.class,
                                NextAlarmInfoNotificationActionReceiver.REMOVE_ACTION,
                                new HashMap<>() {{
                                    put(Alarm.ALARM_POSITION_ACCESS, alarmPosition);
                                }}
                        )
                ))
                .build()
        );
    }

    public static PendingIntent createNextAlarmNotificationPendingIntent(Context context, int alarmPosition) {
        return PendingIntentHelper.getAndUpdateBroadcastReceiver(context, 0, NextAlarmInfoNotificationCreationReceiver.class, null,
                new HashMap<>() {{
                    put(Alarm.ALARM_POSITION_ACCESS, alarmPosition);
                }});
    }
}