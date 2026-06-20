package com.example.clock.others.others.default_settings;

import com.example.clock.others.others.Time;
import com.example.clock.others.others.time_objects.time_object_settings.AlarmSettings;

import java.io.Serializable;

public class DefaultAlarmSettings implements Serializable {
    public final AlarmSettings alarmSettings;
    public boolean isStartedAlarmsInfoNotification;
    public Time nextAlarmNotificationTime, triggeringAutoStopTime, volumeIncreaseDuration, intervalBetweenDelaysAndRepeats;
    public int maxNumberOfRepeats;

    public DefaultAlarmSettings(boolean isStartedAlarmsInfoNotification, Time nextAlarmNotificationTime, Time triggeringAutoStopTime,
                                Time volumeIncreaseDuration, Time intervalBetweenDelaysAndRepeats, int maxNumberOfRepeats,
                                AlarmSettings alarmSettings) {
        this.isStartedAlarmsInfoNotification = isStartedAlarmsInfoNotification;
        this.nextAlarmNotificationTime = nextAlarmNotificationTime;
        this.triggeringAutoStopTime = triggeringAutoStopTime;
        this.volumeIncreaseDuration = volumeIncreaseDuration;
        this.intervalBetweenDelaysAndRepeats = intervalBetweenDelaysAndRepeats;
        this.maxNumberOfRepeats = maxNumberOfRepeats;
        this.alarmSettings = alarmSettings;
    }
}