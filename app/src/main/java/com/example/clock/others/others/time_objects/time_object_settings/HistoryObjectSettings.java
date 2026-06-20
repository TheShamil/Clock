package com.example.clock.others.others.time_objects.time_object_settings;

import androidx.annotation.NonNull;

import com.example.clock.others.others.Time;
import com.example.clock.others.others.ringtones.Ringtone;
import com.example.clock.others.others.repeats.Repeat;
import com.example.clock.others.others.time_objects.history.HistoryObjectType;

import java.io.Serializable;

public class HistoryObjectSettings implements Serializable {
    public final HistoryObjectType historyObjectType;
    public final Time time;
    public final Repeat repeat;
    public final Ringtone ringtone;
    public final boolean isVibration;
    public final Boolean isRemovingAfterTriggering;
    public final String description;

    public HistoryObjectSettings(@NonNull HistoryObjectType historyObjectType, @NonNull Time time, Repeat repeat, @NonNull Ringtone ringtone,
                                 boolean isVibration, Boolean isRemovingAfterTriggering, String description) {
        this.historyObjectType = historyObjectType;
        this.time = time;
        this.repeat = repeat;
        this.ringtone = ringtone;
        this.isVibration = isVibration;
        this.isRemovingAfterTriggering = isRemovingAfterTriggering;
        this.description = description;
    }
}