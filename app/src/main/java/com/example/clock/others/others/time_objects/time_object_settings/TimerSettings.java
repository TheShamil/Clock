package com.example.clock.others.others.time_objects.time_object_settings;

import com.example.clock.others.others.Time;
import com.example.clock.others.others.ringtones.Ringtone;

import java.io.Serializable;

public class TimerSettings implements Serializable {
    public Time totalTime;
    public Ringtone ringtone;
    public boolean isVibration;

    public TimerSettings(Time totalTime, Ringtone ringtone, boolean isVibration) {
        this.totalTime = totalTime;
        this.ringtone = ringtone;
        this.isVibration = isVibration;
    }
}