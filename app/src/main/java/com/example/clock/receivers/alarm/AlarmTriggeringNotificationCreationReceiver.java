package com.example.clock.receivers.alarm;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;

import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.notification_helpers.alarm.DelayedAlarmInfoNotificationHelper;
import com.example.clock.helpers.notification_helpers.alarm.NextAlarmInfoNotificationHelper;
import com.example.clock.helpers.other_helpers.time_object_helpers.time_object_helpers.AlarmsHelper;
import com.example.clock.others.others.Time;
import com.example.clock.others.others.repeats.Repeat;
import com.example.clock.others.others.time_objects.Alarm;
import com.example.clock.others.others.time_objects.history.HistoryObjectType;
import com.example.clock.others.others.time_objects.time_object_settings.HistoryObjectSettings;
import com.example.clock.receivers.Receiver;
import com.example.clock.services.services.TriggeringService;
import com.example.clock.utilities.ChangeHandler;

import java.util.ArrayList;
import java.util.List;

public class AlarmTriggeringNotificationCreationReceiver extends Receiver {
    public static final String ALARM_TRIGGERING_ACTION = "ALARM_TRIGGERING_ACTION",
            DELAYED_ALARM_TRIGGERING_ACTION = "DELAYED_ALARM_TRIGGERING_ACTION";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        if (isActionFalse(action)) return;

        ArrayList<Alarm> alarms = FileHelper.getAlarms(context);
        if (alarms == null) return;

        int alarmPosition = intent.getIntExtra(Alarm.ALARM_POSITION_ACCESS, -1);
        if (alarmPosition == -1) return;

        Alarm alarm = alarms.get(alarmPosition);

        if (action.equals(ALARM_TRIGGERING_ACTION)) {
            alarm.createPendingIntent(context, alarmPosition);
            alarm.cancelPendingIntent();

            new Handler().postDelayed(() -> {
                ArrayList<String> changeActions = new ArrayList<>();

                if (alarm.alarmSettings.repeat.isOnce()) changeActions.add(ChangeHandler.ChangeActionHelper.ALARMS_CHANGE_ACTION);
                else alarm.createAndStart(context, alarmPosition);

                AlarmsHelper.updateAlarmNotifications(context, alarms);
                ChangeHandler.sendChangeActions(changeActions);

                startTriggering(context, HistoryObjectType.ALARM, alarm.alarmSettings.repeat, alarm);
            }, alarm.alarmSettings.repeat.isOnce() ? 0 : 1000);
        } else {
            alarm.delayedAlarm.createPendingIntent(context, alarmPosition);
            alarm.delayedAlarm.cancelPendingIntent();

            DelayedAlarmInfoNotificationHelper.updateNotification(context, null, alarmPosition);
            NextAlarmInfoNotificationHelper.scheduleNotification(context, alarms);

            alarm.delayedAlarm.time = null;

            FileHelper.saveAlarms(context, alarms);
            ChangeHandler.sendChangeActions(List.of(ChangeHandler.ChangeActionHelper.ALARMS_CHANGE_ACTION));

            startTriggering(context, HistoryObjectType.DELAYED_ALARM, null, alarm);
        }
    }

    private void startTriggering(Context context, HistoryObjectType historyObjectType, Repeat repeat, Alarm alarm) {
        TriggeringService.start(context, new TriggeringService.InitialTriggeringData(
                new HistoryObjectSettings(
                        historyObjectType, Time.getCurrentTime(), repeat, alarm.alarmSettings.ringtone, alarm.alarmSettings.isVibration,
                        alarm.alarmSettings.isRemovingAfterTriggering, alarm.alarmSettings.description
                ),
                alarm.alarmSettings.time,
                FileHelper.getDefaultAlarmSettings(context).triggeringAutoStopTime,
                FileHelper.getDefaultAlarmSettings(context).volumeIncreaseDuration
        ));
    }

    @Override
    protected boolean isActionFalse(String action) {
        return !action.equals(ALARM_TRIGGERING_ACTION) && !action.equals(DELAYED_ALARM_TRIGGERING_ACTION);
    }
}