package com.example.clock.helpers.other_helpers.time_object_helpers.time_object_helpers;

import android.content.Context;
import android.os.Build;

import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.notification_helpers.timer.TimerInfoNotificationHelper;
import com.example.clock.others.State;
import com.example.clock.others.others.time_objects.Timer;
import com.example.clock.services.services.TimerService;

public class TimerHelper {
    public static void startTimer(Context context, Timer timer) {
        timer.state = State.STARTED;
        FileHelper.saveTimer(context, timer);
        FileHelper.unlockTimerLock();
        TimerInfoNotificationHelper.updateNotification(context, null, true);
        TimerService.start(context);
    }

    public static void pauseTimer(Context context, Timer timer) {
        timer.state = State.PAUSED;
        FileHelper.saveTimer(context, timer);
        FileHelper.unlockTimerLock();
        TimerService.stop(context);
        TimerInfoNotificationHelper.updateNotification(context, timer, true);
    }

    public static void stopTimer(Context context, Timer timer) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && timer.state == State.PAUSED)
            TimerInfoNotificationHelper.updateNotification(context, null, true);
        timer.state = State.STOPPED;
        FileHelper.saveTimer(context, timer);
        FileHelper.unlockTimerLock();
        TimerService.stop(context);
    }
}