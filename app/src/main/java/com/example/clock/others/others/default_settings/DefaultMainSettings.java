package com.example.clock.others.others.default_settings;

import java.io.Serializable;

public class DefaultMainSettings implements Serializable {
    public boolean isSavingAlarmTrash, isSavingHistory;

    public DefaultMainSettings(boolean isSavingAlarmTrash, boolean isSavingHistory) {
        this.isSavingAlarmTrash = isSavingAlarmTrash;
        this.isSavingHistory = isSavingHistory;
    }
}