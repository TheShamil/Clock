package com.example.clock.receivers.system_change;

import android.content.Context;
import android.content.Intent;

import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.notification_helpers.alarm.NextAlarmInfoNotificationHelper;
import com.example.clock.others.State;
import com.example.clock.others.others.time_objects.Alarm;
import com.example.clock.others.others.time_objects.Stopwatch;
import com.example.clock.others.others.time_objects.Timer;
import com.example.clock.receivers.Receiver;
import com.example.clock.services.services.StopwatchService;
import com.example.clock.services.services.TimerService;

import java.util.ArrayList;

public class BootCompletedReceiver extends Receiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (isActionFalse(intent.getAction())) return;

        startAlarms(context);
        startStopwatch(context);
        startTimer(context);
    }

    private void startAlarms(Context context) {
        ArrayList<Alarm> alarms = FileHelper.getAlarms(context);
        if (alarms == null) return;

        for (int i = 0; i < alarms.size(); i++) {
            Alarm alarm = alarms.get(i);
            if (alarm.shouldBeStarted()) alarm.createAndStart(context, i);
            alarm.delayedAlarm.annulDelayedAlarmData();
        }

        NextAlarmInfoNotificationHelper.scheduleNotification(context, alarms);
        FileHelper.saveAlarms(context, alarms);
    }

    private void startStopwatch(Context context) {
        Stopwatch stopwatch = FileHelper.getStopwatch(context, true);

        if (stopwatch == null || stopwatch.state == State.PAUSED || stopwatch.state == State.STOPPED)
            return;

        StopwatchService.start(context);
    }

    private void startTimer(Context context) {
        Timer timer = FileHelper.getTimer(context, true);

        if (timer == null || timer.state == State.PAUSED || timer.state == State.STOPPED) return;

        TimerService.start(context);
    }

    @Override
    protected boolean isActionFalse(String action) {
        return !action.equals(Intent.ACTION_BOOT_COMPLETED);
    }
}