package com.example.clock.others.others.time_objects.history;

import androidx.annotation.NonNull;

import com.example.clock.others.Removable;
import com.example.clock.others.others.Time;
import com.example.clock.others.others.time_objects.time_object_settings.HistoryObjectSettings;

import java.io.Serializable;

public class HistoryObject extends Removable implements Serializable {
    public final HistoryObjectSettings historyObjectSettings;
    public final boolean isTriggeringMissed;
    public final Time triggeringDuration;
    public final Time delayTime;

    public HistoryObject(@NonNull HistoryObjectSettings historyObjectSettings, boolean isTriggeringMissed, Time triggeringDuration, Time delayTime) {
        this.historyObjectSettings = historyObjectSettings;
        this.isTriggeringMissed = isTriggeringMissed;
        this.triggeringDuration = triggeringDuration;
        this.delayTime = delayTime;
    }
}