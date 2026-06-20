package com.example.clock.helpers.other_helpers.time_object_helpers.time_object_helpers;

import android.content.Context;

import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.notification_helpers.alarm.DelayedAlarmInfoNotificationHelper;
import com.example.clock.helpers.notification_helpers.alarm.NextAlarmInfoNotificationHelper;
import com.example.clock.helpers.notification_helpers.alarm.StartedAlarmsInfoNotificationHelper;
import com.example.clock.others.others.Time;
import com.example.clock.others.others.time_objects.Alarm;
import com.example.clock.others.others.time_objects.time_object_settings.AlarmSettings;
import com.example.clock.services.services.TriggeringService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AlarmsHelper {
    public static final int MAX_COUNT_OF_ALARMS = 99, MAX_COUNT_OF_ALARMS_IN_TRASH = 99;

    public static void addAlarms(Context context, List<AlarmSettings> newAlarmSettings) {
        ArrayList<Alarm> alarms = FileHelper.getAlarms(context);

        if (alarms == null) alarms = new ArrayList<>();

        for (AlarmSettings alarmSettings : newAlarmSettings) {
            Alarm alarm = new Alarm(alarmSettings);

            alarms.add(alarm);

            Collections.sort(alarms);

            for (int i = 0; i < alarms.size(); i++)
                if (alarms.get(i).alarmSettings.time.equals(alarm.alarmSettings.time)) {
                    for (int j = alarms.size() - 1; j > i; j--) {
                        Alarm pushedDownAlarm = alarms.get(j);
                        if (pushedDownAlarm.isStarted(context, j - 1))
                            pushedDownAlarm.createAndRestartAtNewPosition(context, j - 1, j);
                        if (pushedDownAlarm.delayedAlarm.isStarted(context, j - 1)) {
                            pushedDownAlarm.delayedAlarm.createAndRestartAtNewPosition(context, j - 1, j);
                            DelayedAlarmInfoNotificationHelper.updateNotification(context, null, j - 1);
                            DelayedAlarmInfoNotificationHelper.updateNotification(context, alarms, j);
                        }
                    }
                    alarm.createAndStart(context, i);
                    break;
                }
        }

        updateAlarms(context, alarms);
    }

    public static void settingAlarm(Context context, AlarmSettings newAlarmSettings, Time previousAlarmTime) {
        ArrayList<Alarm> alarms = FileHelper.getAlarms(context);
        if (alarms == null) return;

        for (int i = 0; i < alarms.size(); i++) {
            Alarm alarm = alarms.get(i);

            if (alarm.alarmSettings.time.equals(previousAlarmTime)) {
                if (alarm.isStarted(context, i)) alarm.createAndCancel(context, i);
                if (alarm.delayedAlarm.isStarted(context, i)) {
                    alarm.delayedAlarm.createAndCancel(context, i);
                    DelayedAlarmInfoNotificationHelper.updateNotification(context, null, i);
                    alarm.delayedAlarm.annulDelayedAlarmData();
                }

                alarm.alarmSettings = newAlarmSettings;
                if (TriggeringService.actualAlarmTime != null && TriggeringService.actualAlarmTime.equals(previousAlarmTime))
                    TriggeringService.actualAlarmTime = newAlarmSettings.time;

                Collections.sort(alarms);

                for (int j = 0; j < alarms.size(); j++)
                    if (alarms.get(j).alarmSettings.time.equals(alarm.alarmSettings.time)) {
                        if (i < j) for (int k = i; k < j; k++) {
                            Alarm pushedUpAlarm = alarms.get(k);
                            if (pushedUpAlarm.isStarted(context, k + 1))
                                pushedUpAlarm.createAndRestartAtNewPosition(context, k + 1, k);
                            if (pushedUpAlarm.delayedAlarm.isStarted(context, k + 1)) {
                                pushedUpAlarm.delayedAlarm.createAndRestartAtNewPosition(context, k + 1, k);
                                DelayedAlarmInfoNotificationHelper.updateNotification(context, null, k + 1);
                                DelayedAlarmInfoNotificationHelper.updateNotification(context, alarms, k);
                            }
                        }
                        else if (i > j) for (int k = i; k > j; k--) {
                            Alarm pushedDownAlarm = alarms.get(k);
                            if (pushedDownAlarm.isStarted(context, k - 1))
                                pushedDownAlarm.createAndRestartAtNewPosition(context, k - 1, k);
                            if (pushedDownAlarm.delayedAlarm.isStarted(context, k - 1)) {
                                pushedDownAlarm.delayedAlarm.createAndRestartAtNewPosition(context, k - 1, k);
                                DelayedAlarmInfoNotificationHelper.updateNotification(context, null, k - 1);
                                DelayedAlarmInfoNotificationHelper.updateNotification(context, alarms, k);
                            }
                        }

                        alarm.createAndStart(context, j);

                        updateAlarms(context, alarms);
                        return;
                    }
            }
        }
    }

    public static boolean removeAlarmAndSaveItInTrash(Context context, ArrayList<Alarm> alarms, Alarm alarm, int alarmPosition) {
        boolean isSavingAlarmTrash = FileHelper.getDefaultMainSettings(context).isSavingAlarmTrash;

        ArrayList<AlarmSettings> alarmTrash = getAlarmTrashWithChecking(context, isSavingAlarmTrash);

        removeAlarm(context, alarms, alarmTrash, alarm, alarmPosition);

        if (isSavingAlarmTrash) {
            FileHelper.saveAlarmTrash(context, alarmTrash);
            return true;
        }
        return false;
    }

    public static void removeAlarms(Context context) {
        ArrayList<Alarm> alarms = FileHelper.getAlarms(context);
        if (alarms == null) return;

        boolean isSavingAlarmTrash = FileHelper.getDefaultMainSettings(context).isSavingAlarmTrash;

        ArrayList<AlarmSettings> alarmTrash = getAlarmTrashWithChecking(context, isSavingAlarmTrash);

        for (int i = 0; i < alarms.size(); i++) {
            Alarm removableAlarm = alarms.get(i);

            if (removableAlarm.isSelectedForRemoving) {
                removeAlarm(context, alarms, alarmTrash, removableAlarm, i);
                i--;
            }
        }

        if (isSavingAlarmTrash) FileHelper.saveAlarmTrash(context, alarmTrash);
        updateAlarms(context, alarms);
    }

    private static ArrayList<AlarmSettings> getAlarmTrashWithChecking(Context context, boolean isSavingAlarmTrash) {
        if (isSavingAlarmTrash) {
            ArrayList<AlarmSettings> alarmTrash = FileHelper.getAlarmTrash(context);
            if (alarmTrash == null) return new ArrayList<>();

            return alarmTrash;
        }
        return null;
    }

    private static void removeAlarm(Context context, ArrayList<Alarm> alarms, ArrayList<AlarmSettings> alarmTrash, Alarm alarm, int alarmPosition) {
        if (alarm.isStarted(context, alarmPosition)) alarm.createAndCancel(context, alarmPosition);
        if (alarm.delayedAlarm.isStarted(context, alarmPosition)) {
            alarm.delayedAlarm.createAndCancel(context, alarmPosition);
            DelayedAlarmInfoNotificationHelper.updateNotification(context, null, alarmPosition);
        }

        for (int i = alarmPosition + 1; i < alarms.size(); i++) {
            Alarm pushedUpAlarm = alarms.get(i);
            if (pushedUpAlarm.isStarted(context, i)) pushedUpAlarm.createAndRestartAtNewPosition(context, i, i - 1);
            if (pushedUpAlarm.delayedAlarm.isStarted(context, i)) {
                pushedUpAlarm.delayedAlarm.createAndRestartAtNewPosition(context, i, i - 1);
                DelayedAlarmInfoNotificationHelper.updateNotification(context, null, i);
            }
        }

        if (TriggeringService.actualAlarmTime != null && TriggeringService.actualAlarmTime.equals(alarm.alarmSettings.time))
            TriggeringService.actualAlarmTime = null;

        if (alarmTrash != null) {
            alarmTrash.add(0, alarm.alarmSettings);
            if (alarmTrash.size() == MAX_COUNT_OF_ALARMS_IN_TRASH + 1) alarmTrash.remove(alarmTrash.size() - 1);
        }

        alarms.remove(alarmPosition);

        for (int i = alarmPosition; i < alarms.size(); i++)
            if (alarms.get(i).delayedAlarm.isStarted(context, i)) DelayedAlarmInfoNotificationHelper.updateNotification(context, alarms, i);
    }

    public static void updateAlarmNotifications(Context context, ArrayList<Alarm> alarms) {
        StartedAlarmsInfoNotificationHelper.updateNotification(context, alarms, 0);
        NextAlarmInfoNotificationHelper.scheduleNotification(context, alarms);
    }

    public static void updateAlarms(Context context, ArrayList<Alarm> alarms) {
        updateAlarmNotifications(context, alarms);
        FileHelper.saveAlarms(context, alarms);
    }
}