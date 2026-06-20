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
import com.example.clock.helpers.notification_helpers.timer.TimerInfoNotificationHelper;
import com.example.clock.others.State;
import com.example.clock.others.others.default_settings.DefaultTimerSettings;
import com.example.clock.others.others.time_objects.Timer;
import com.example.clock.others.others.time_objects.history.HistoryObjectType;
import com.example.clock.others.others.time_objects.time_object_settings.HistoryObjectSettings;
import com.example.clock.others.others.time_objects.time_object_settings.TimerSettings;
import com.example.clock.services.Service;
import com.example.clock.utilities.ChangeHandler;
import com.example.clock.utilities.WakeLocker;

import java.util.List;
import java.util.concurrent.locks.LockSupport;

public class TimerService extends Service {
    private static final byte TIMER_DELAY_MILLIS = 40;
    private static final List<String>
            TIMER_REMAINING_TIME_CHANGED_ACTION = List.of(ChangeHandler.ChangeActionHelper.TIMER_REMAINING_TIME_CHANGE_ACTION),
            TIMER_STATE_CHANGED_ACTION = List.of(ChangeHandler.ChangeActionHelper.TIMER_STATE_CHANGE_ACTION);
    private static final Object lockForCalculatingExactDelay = new Object();

    private static boolean isStartingForeground, isNeedToStop;
    private static WakeLocker wakeLocker;
    private static long previousExactDelay, previousEndTime;
    private static Thread timerThread;

    public static void start(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            if (isStartingForeground) isNeedToStop = false;
            else {
                isStartingForeground = true;
                ContextCompat.startForegroundService(context, new Intent(context, TimerService.class));
            }
        else context.startService(new Intent(context, TimerService.class));
    }

    public static void stop(Context context) {
        timerThread = null;

        if (isStartingForeground) isNeedToStop = true;
        else context.stopService(new Intent(context, TimerService.class));

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) TimerInfoNotificationHelper.updateNotification(context, null, true);
    }

    private static void stopTimer() {
        if (timerThread != null) timerThread = null;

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
        stopTimer();
        super.onDestroy();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Timer timer = FileHelper.getTimer(this, true);
        if (timer == null || timer.state == State.PAUSED || timer.state == State.STOPPED) {
            startAndStopStubForeground();

            isStartingForeground = false;
            isNeedToStop = false;

            return START_NOT_STICKY;
        }

        startForeground(timer);

        isStartingForeground = false;
        if (isNeedToStop) {
            stopServiceInsideIt();
            isNeedToStop = false;

            return START_NOT_STICKY;
        } else {
            if ((flags & START_FLAG_REDELIVERY) != START_FLAG_REDELIVERY) stopTimer();
            initializeFields();

            return START_REDELIVER_INTENT;
        }
    }

    private void initializeFields() {
        wakeLocker = new WakeLocker();
        wakeLocker.acquire(this);

        previousExactDelay = -1;
        previousEndTime = -1;

        timerThread = new Thread(() -> {
            while (timerThread != null) {
                Timer timer = FileHelper.getTimer(this, false);
                if (timer == null || timer.state == State.PAUSED || timer.state == State.STOPPED) {
                    FileHelper.unlockTimerLock();
                    stopServiceInsideIt();
                    return;
                }

                if (timer.remainingTime.millisecond == 0 && timer.remainingTime.second == 0 && timer.remainingTime.minute == 0
                        && timer.remainingTime.hour == 0) {
                    timer.state = State.STOPPED;
                    FileHelper.saveTimer(this, timer);
                    FileHelper.unlockTimerLock();

                    new Handler(Looper.getMainLooper()).post(() -> ChangeHandler.sendChangeActions(TIMER_STATE_CHANGED_ACTION));

                    DefaultTimerSettings defaultTimerSettings = FileHelper.getDefaultTimerSettings(this);

                    TimerSettings timerSettings = defaultTimerSettings.timerSettings;
                    timerSettings.totalTime = timer.totalTime;

                    TriggeringService.start(
                            this,
                            new TriggeringService.InitialTriggeringData(
                                    new HistoryObjectSettings(
                                            HistoryObjectType.TIMER, timerSettings.totalTime, null, timerSettings.ringtone,
                                            timerSettings.isVibration, null, null
                                    ),
                                    null,
                                    defaultTimerSettings.triggeringAutoStopTime,
                                    defaultTimerSettings.volumeIncreaseDuration
                            )
                    );

                    stopServiceInsideIt();
                    return;
                }

                if (timer.remainingTime.millisecond - TIMER_DELAY_MILLIS < 0) {
                    timer.remainingTime.millisecond = timer.remainingTime.millisecond + 1000 - TIMER_DELAY_MILLIS;
                    if (timer.remainingTime.second - 1 < 0) {
                        timer.remainingTime.second = 59;
                        if (timer.remainingTime.minute - 1 < 0) {
                            timer.remainingTime.minute = 59;
                            timer.remainingTime.hour--;
                        } else timer.remainingTime.minute--;
                    } else timer.remainingTime.second--;
                } else timer.remainingTime.millisecond -= TIMER_DELAY_MILLIS;

                FileHelper.saveTimer(this, timer);
                FileHelper.unlockTimerLock();

                new Handler(Looper.getMainLooper()).post(() -> ChangeHandler.sendChangeActions(TIMER_REMAINING_TIME_CHANGED_ACTION));

                if (timer.remainingTime.millisecond == 0) TimerInfoNotificationHelper.updateNotification(this, timer, true);

                synchronized (lockForCalculatingExactDelay) {
                    if (previousEndTime == -2 && previousExactDelay == -2) return;

                    long previousEndTime = TimerService.previousEndTime;
                    TimerService.previousEndTime = System.nanoTime();

                    previousExactDelay = DelayHelper.calculateExactDelayDependingOnElapsedTimeInNanos(TIMER_DELAY_MILLIS * 1_000_000,
                            previousExactDelay, previousEndTime);
                    LockSupport.parkNanos(previousExactDelay);
                }
            }
        });
        timerThread.start();
    }

    private void startForeground(Timer timer) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForeground(NotificationIdHelper.TIMER_INFO_NOTIFICATION_ID,
                TimerInfoNotificationHelper.updateNotification(this, timer, false));
        else TimerInfoNotificationHelper.updateNotification(this, timer, true);
    }

    private void stopServiceInsideIt() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) stopForeground(true);
        stopSelf();
        stop(this);
    }

    @Override
    protected int getStubNotificationId() {
        return NotificationIdHelper.TIMER_SERVICE_STUB_NOTIFICATION_ID;
    }
}