package com.example.clock.others.others.default_settings;

import com.example.clock.others.others.Time;
import com.example.clock.others.others.time_objects.time_object_settings.TimerSettings;

import java.io.Serializable;

public class DefaultTimerSettings implements Serializable {
    public final TimerSettings timerSettings;
    public Time triggeringAutoStopTime, volumeIncreaseDuration;

    public DefaultTimerSettings(Time triggeringAutoStopTime, Time volumeIncreaseDuration, TimerSettings timerSettings) {
        this.triggeringAutoStopTime = triggeringAutoStopTime;
        this.volumeIncreaseDuration = volumeIncreaseDuration;
        this.timerSettings = timerSettings;
    }
}