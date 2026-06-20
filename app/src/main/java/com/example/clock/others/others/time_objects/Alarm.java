package com.example.clock.others.others.time_objects;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;

import com.example.clock.activities.other_activities.other_activities.MainActivity;
import com.example.clock.helpers.PendingIntentHelper;
import com.example.clock.others.Removable;
import com.example.clock.others.others.Time;
import com.example.clock.others.others.repeats.Repeat;
import com.example.clock.others.others.time_objects.time_object_settings.AlarmSettings;
import com.example.clock.receivers.alarm.AlarmTriggeringNotificationCreationReceiver;

import java.io.Serializable;
import java.util.Calendar;
import java.util.HashMap;

public class Alarm extends Removable implements Serializable, Comparable<Alarm> {
    public static final transient String ALARM_POSITION_ACCESS = "ALARM_POSITION";

    public final DelayedAlarm delayedAlarm;
    public AlarmSettings alarmSettings;

    private transient AlarmManager alarmManager;
    private transient PendingIntent pendingIntent;

    private boolean shouldBeStarted;

    public Alarm(AlarmSettings alarmSettings) {
        this.alarmSettings = alarmSettings;
        this.delayedAlarm = new DelayedAlarm();
    }

    public void create(Context context, int position) {
        if (alarmManager == null) alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        createPendingIntent(context, position);
    }

    public void createPendingIntent(Context context, int position) {
        if (pendingIntent == null) pendingIntent = PendingIntentHelper.getBroadcastReceiver(
                context, position, AlarmTriggeringNotificationCreationReceiver.class,
                AlarmTriggeringNotificationCreationReceiver.ALARM_TRIGGERING_ACTION, new HashMap<>() {{
                    put(ALARM_POSITION_ACCESS, position);
                }}
        );
    }

    public void start(Context context) {
        if (pendingIntent != null && alarmManager != null) {
            alarmManager.setAlarmClock(
                    new AlarmManager.AlarmClockInfo(
                            Calendar.getInstance().getTimeInMillis()
                                    + Time.getDurationBetweenTimes(Time.getCurrentTime(), alarmSettings.time, alarmSettings.repeat).getTimeInMillis(),
                            PendingIntentHelper.getActivity(context, MainActivity.RequestCodeHelper.ALARM_REQUEST_CODE, MainActivity.class,
                                    null, 0, new HashMap<>() {{
                                        put(MainActivity.PAGE_FRAGMENT_POSITION_ACCESS, MainActivity.ALARM_PAGE_FRAGMENT_POSITION);
                                    }})
                    ),
                    pendingIntent
            );
            shouldBeStarted = true;
        }
    }

    public void cancel() {
        if (pendingIntent != null && alarmManager != null) alarmManager.cancel(pendingIntent);
        cancelPendingIntent();
    }

    public void cancelPendingIntent() {
        if (pendingIntent != null) {
            pendingIntent.cancel();
            pendingIntent = null;
            shouldBeStarted = false;
        }
    }

    public void createAndStart(Context context, int position) {
        create(context, position);
        start(context);
    }

    public void createAndCancel(Context context, int position) {
        create(context, position);
        cancel();
    }

    public void createAndRestart(Context context, int position) {
        createAndCancel(context, position);
        createAndStart(context, position);
    }

    public void createAndRestartAtNewPosition(Context context, int oldPosition, int newPosition) {
        createAndCancel(context, oldPosition);
        createAndStart(context, newPosition);
    }

    public boolean isStarted(Context context, int position) {
        if (pendingIntent == null) pendingIntent = PendingIntentHelper.getExistingBroadcastReceiver(context, position,
                AlarmTriggeringNotificationCreationReceiver.class, AlarmTriggeringNotificationCreationReceiver.ALARM_TRIGGERING_ACTION);
        return pendingIntent != null;
    }

    public boolean shouldBeStarted() {
        return shouldBeStarted;
    }

    @Override
    public int compareTo(Alarm o) {
        return alarmSettings.time.compareTo(o.alarmSettings.time);
    }

    public static class DelayedAlarm implements Serializable {
        public int numberOfCompletedRepeats = -1;
        public Time time;

        private transient AlarmManager alarmManager;
        private transient PendingIntent pendingIntent;

        public void create(Context context, int position) {
            if (alarmManager == null) alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            createPendingIntent(context, position);
        }

        public void createPendingIntent(Context context, int position) {
            if (pendingIntent == null) pendingIntent = PendingIntentHelper.getBroadcastReceiver(
                    context, position, AlarmTriggeringNotificationCreationReceiver.class,
                    AlarmTriggeringNotificationCreationReceiver.DELAYED_ALARM_TRIGGERING_ACTION, new HashMap<>() {{
                        put(ALARM_POSITION_ACCESS, position);
                    }}
            );
        }

        public void start(Context context) {
            if (pendingIntent != null && alarmManager != null && time != null) {
                alarmManager.setAlarmClock(
                        new AlarmManager.AlarmClockInfo(
                                Calendar.getInstance().getTimeInMillis()
                                        + Time.getDurationBetweenTimes(Time.getCurrentTime(), time, Repeat.getOnce()).getTimeInMillis(),
                                PendingIntentHelper.getActivity(context, MainActivity.RequestCodeHelper.DELAYED_ALARM_REQUEST_CODE,
                                        MainActivity.class, null, 0, new HashMap<>() {{
                                            put(MainActivity.PAGE_FRAGMENT_POSITION_ACCESS, MainActivity.ALARM_PAGE_FRAGMENT_POSITION);
                                        }})
                        ),
                        pendingIntent
                );
            }
        }

        public void cancel() {
            if (pendingIntent != null && alarmManager != null) alarmManager.cancel(pendingIntent);
            cancelPendingIntent();
        }

        public void cancelPendingIntent() {
            if (pendingIntent != null) {
                pendingIntent.cancel();
                pendingIntent = null;
            }
        }

        public void createAndStart(Context context, int position) {
            create(context, position);
            start(context);
        }

        public void createAndCancel(Context context, int position) {
            create(context, position);
            cancel();
        }

        public void createAndRestart(Context context, int position) {
            createAndCancel(context, position);
            createAndStart(context, position);
        }

        public void createAndRestartAtNewPosition(Context context, int oldPosition, int newPosition) {
            createAndCancel(context, oldPosition);
            createAndStart(context, newPosition);
        }

        public void annulDelayedAlarmData() {
            numberOfCompletedRepeats = -1;
            time = null;
        }

        public boolean isStarted(Context context, int position) {
            if (pendingIntent == null) pendingIntent = PendingIntentHelper.getExistingBroadcastReceiver(context, position,
                    AlarmTriggeringNotificationCreationReceiver.class, AlarmTriggeringNotificationCreationReceiver.DELAYED_ALARM_TRIGGERING_ACTION);
            return pendingIntent != null;
        }
    }
}