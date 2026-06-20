package com.example.clock.services.services;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import androidx.core.content.ContextCompat;

import com.example.clock.helpers.DelayHelper;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.notification_helpers.NotificationIdHelper;
import com.example.clock.helpers.notification_helpers.stopwatch.StopwatchInfoNotificationHelper;
import com.example.clock.others.State;
import com.example.clock.others.others.time_objects.Stopwatch;
import com.example.clock.services.Service;
import com.example.clock.utilities.ChangeHandler;
import com.example.clock.utilities.WakeLocker;

import java.util.List;
import java.util.concurrent.locks.LockSupport;

public class StopwatchService extends Service {
    private static final byte STOPWATCH_DELAY_MILLIS = 40;
    private static final List<String>
            STOPWATCH_ELAPSED_TIME_CHANGED_ACTION = List.of(ChangeHandler.ChangeActionHelper.STOPWATCH_ELAPSED_TIME_CHANGE_ACTION),
            STOPWATCH_STATE_CHANGED_ACTION = List.of(ChangeHandler.ChangeActionHelper.STOPWATCH_STATE_CHANGE_ACTION);
    private static final Object lockForCalculatingExactDelay = new Object();

    private static boolean isStartingForeground, isNeedToStop;
    private static WakeLocker wakeLocker;
    private static long previousExactDelay, previousEndTime;
    private static Thread stopwatchThread;

    public static void start(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            if (isStartingForeground) isNeedToStop = false;
            else {
                isStartingForeground = true;
                ContextCompat.startForegroundService(context, new Intent(context, StopwatchService.class));
            }
        else context.startService(new Intent(context, StopwatchService.class));
    }

    public static void stop(Context context) {
        stopwatchThread = null;

        if (isStartingForeground) isNeedToStop = true;
        else context.stopService(new Intent(context, StopwatchService.class));

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) StopwatchInfoNotificationHelper.updateNotification(context, null, true);
    }

    private static void stopStopwatch() {
        if (stopwatchThread != null) stopwatchThread = null;

        synchronized (lockForCalculatingExactDelay) {
            previousExactDelay = -2;
            previousEndTime = -2;
        }

        if (wakeLocker != null) {
            wakeLocker.release();
            wakeLocker = null;
        }
    }

    @Override
    public void onDestroy() {
        stopStopwatch();
        super.onDestroy();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Stopwatch stopwatch = FileHelper.getStopwatch(this, true);
        if (stopwatch == null || stopwatch.state == State.PAUSED || stopwatch.state == State.STOPPED) {
            startAndStopStubForeground();

            isStartingForeground = false;
            isNeedToStop = false;

            return START_NOT_STICKY;
        }

        startForeground(stopwatch);

        isStartingForeground = false;
        if (isNeedToStop) {
            stopServiceInsideIt();
            isNeedToStop = false;

            return START_NOT_STICKY;
        } else {
            if ((flags & START_FLAG_REDELIVERY) != START_FLAG_REDELIVERY) stopStopwatch();
            initializeFields();

            return START_REDELIVER_INTENT;
        }
    }

    private void initializeFields() {
        wakeLocker = new WakeLocker();
        wakeLocker.acquire(this);

        previousExactDelay = -1;
        previousEndTime = -1;

        stopwatchThread = new Thread(() -> {
            while (stopwatchThread != null) {
                Stopwatch stopwatch = FileHelper.getStopwatch(this, false);
                if (stopwatch == null || stopwatch.state == State.PAUSED || stopwatch.state == State.STOPPED) {
                    FileHelper.unlockStopwatchLock();
                    stopServiceInsideIt();
                    return;
                }

                if (stopwatch.elapsedTime.millisecond == 0 && stopwatch.elapsedTime.second == 0 && stopwatch.elapsedTime.minute == 0
                        && stopwatch.elapsedTime.hour == 24) {
                    stopwatch.state = State.STOPPED;
                    FileHelper.saveStopwatch(this, stopwatch);
                    FileHelper.unlockStopwatchLock();

                    new Handler(Looper.getMainLooper()).post(() -> ChangeHandler.sendChangeActions(STOPWATCH_STATE_CHANGED_ACTION));

                    stopServiceInsideIt();
                    return;
                }

                if (stopwatch.elapsedTime.millisecond + STOPWATCH_DELAY_MILLIS >= 1000) {
                    stopwatch.elapsedTime.millisecond = stopwatch.elapsedTime.millisecond + STOPWATCH_DELAY_MILLIS - 1000;
                    if (stopwatch.elapsedTime.second + 1 >= 60) {
                        stopwatch.elapsedTime.second = 0;
                        if (stopwatch.elapsedTime.minute + 1 >= 60) {
                            stopwatch.elapsedTime.minute = 0;
                            stopwatch.elapsedTime.hour++;
                        } else stopwatch.elapsedTime.minute++;
                    } else stopwatch.elapsedTime.second++;
                } else stopwatch.elapsedTime.millisecond += STOPWATCH_DELAY_MILLIS;

                FileHelper.saveStopwatch(this, stopwatch);
                FileHelper.unlockStopwatchLock();

                new Handler(Looper.getMainLooper()).post(() -> ChangeHandler.sendChangeActions(STOPWATCH_ELAPSED_TIME_CHANGED_ACTION));

                if (stopwatch.elapsedTime.millisecond == 0) StopwatchInfoNotificationHelper.updateNotification(this, stopwatch, true);

                synchronized (lockForCalculatingExactDelay) {
                    if (previousEndTime == -2 && previousExactDelay == -2) return;

                    long previousEndTime = StopwatchService.previousEndTime;
                    StopwatchService.previousEndTime = System.nanoTime();

                    previousExactDelay = DelayHelper.calculateExactDelayDependingOnElapsedTimeInNanos(STOPWATCH_DELAY_MILLIS * 1_000_000,
                            previousExactDelay, previousEndTime);
                    LockSupport.parkNanos(previousExactDelay);
                }
            }
        });
        stopwatchThread.start();
    }

    private void startForeground(Stopwatch stopwatch) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForeground(NotificationIdHelper.STOPWATCH_INFO_NOTIFICATION_ID,
                StopwatchInfoNotificationHelper.updateNotification(this, stopwatch, false));
        else StopwatchInfoNotificationHelper.updateNotification(this, stopwatch, true);
    }

    private void stopServiceInsideIt() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) stopForeground(true);
        stopSelf();
        stop(this);
    }

    @Override
    protected int getStubNotificationId() {
        return NotificationIdHelper.STOPWATCH_SERVICE_STUB_NOTIFICATION_ID;
    }
}