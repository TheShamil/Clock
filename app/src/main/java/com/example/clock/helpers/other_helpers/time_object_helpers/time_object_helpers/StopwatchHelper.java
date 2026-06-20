package com.example.clock.helpers.other_helpers.time_object_helpers.time_object_helpers;

import android.content.Context;
import android.os.Build;

import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.notification_helpers.stopwatch.StopwatchInfoNotificationHelper;
import com.example.clock.others.State;
import com.example.clock.others.others.time_objects.Stopwatch;
import com.example.clock.services.services.StopwatchService;

public class StopwatchHelper {
    public static void startStopwatch(Context context, Stopwatch stopwatch) {
        stopwatch.state = State.STARTED;
        FileHelper.saveStopwatch(context, stopwatch);
        FileHelper.unlockStopwatchLock();
        StopwatchInfoNotificationHelper.updateNotification(context, null, true);
        StopwatchService.start(context);
    }

    public static void pauseStopwatch(Context context, Stopwatch stopwatch) {
        stopwatch.state = State.PAUSED;
        FileHelper.saveStopwatch(context, stopwatch);
        FileHelper.unlockStopwatchLock();
        StopwatchService.stop(context);
        StopwatchInfoNotificationHelper.updateNotification(context, stopwatch, true);
    }

    public static void stopStopwatch(Context context, Stopwatch stopwatch) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && stopwatch.state == State.PAUSED)
            StopwatchInfoNotificationHelper.updateNotification(context, null, true);
        stopwatch.state = State.STOPPED;
        FileHelper.saveStopwatch(context, stopwatch);
        FileHelper.unlockStopwatchLock();
        StopwatchService.stop(context);
    }
}