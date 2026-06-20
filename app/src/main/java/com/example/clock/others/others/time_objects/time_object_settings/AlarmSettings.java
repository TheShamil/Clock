package com.example.clock.others.others.time_objects.time_object_settings;

import com.example.clock.others.Restorable;
import com.example.clock.others.others.Time;
import com.example.clock.others.others.ringtones.Ringtone;
import com.example.clock.others.others.repeats.Repeat;

import java.io.Serializable;

public class AlarmSettings extends Restorable implements Serializable {
    public Time time;
    public Ringtone ringtone;
    public Repeat repeat;
    public String description;
    public boolean isVibration, isRemovingAfterTriggering;

    public AlarmSettings(Time time, Ringtone ringtone, Repeat repeat, String description, boolean isVibration, boolean isRemovingAfterTriggering) {
        this.time = time;
        this.ringtone = ringtone;
        this.repeat = repeat;
        this.description = description;
        this.isVibration = isVibration;
        this.isRemovingAfterTriggering = isRemovingAfterTriggering;
    }
}