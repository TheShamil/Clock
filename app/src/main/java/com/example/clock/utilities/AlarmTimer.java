package com.example.clock.utilities;

import android.content.Context;
import android.os.Handler;
import android.widget.TextView;

import com.example.clock.helpers.DelayHelper;
import com.example.clock.others.others.Time;
import com.example.clock.others.others.time_objects.time_object_settings.AlarmSettings;

import java.util.Calendar;

public class AlarmTimer {
    private static final int ALARM_TIMER_DELAY_MILLIS = 1000;

    private final Handler timerHandler = new Handler();
    private long previousExactDelay = -1, previousEndTime = -1;
    private Runnable timerRunnable;

    public void start(Context context, AlarmSettings alarmSettings, TextView remainingTimeTextView) {
        remainingTimeTextView.setText(
                Time.getDurationBetweenTimes(Time.getCurrentTime(), alarmSettings.time, alarmSettings.repeat).getTimeInString8(context)
        );

        timerRunnable = () -> {
            remainingTimeTextView.setText(
                    Time.getDurationBetweenTimes(Time.getCurrentTime(), alarmSettings.time, alarmSettings.repeat).getTimeInString8(context)
            );

            long previousEndTime = this.previousEndTime;
            this.previousEndTime = System.currentTimeMillis();

            previousExactDelay = DelayHelper.calculateExactDelayDependingOnElapsedTimeInMillis(ALARM_TIMER_DELAY_MILLIS, previousExactDelay,
                    previousEndTime);
            timerHandler.postDelayed(timerRunnable, previousExactDelay);
        };

        timerHandler.postDelayed(timerRunnable, 1000 - Calendar.getInstance().get(Calendar.MILLISECOND));
    }

    public void cancel() {
        if (timerRunnable != null) timerHandler.removeCallbacks(timerRunnable);
        previousExactDelay = -1;
        previousEndTime = -1;
    }
}