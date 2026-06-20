package com.example.clock.others.others.time_objects.history;

import android.app.Notification;
import android.content.Context;

import com.example.clock.R;
import com.example.clock.helpers.notification_helpers.NotificationIdHelper;
import com.example.clock.helpers.notification_helpers.alarm.AlarmTriggeringNotificationHelper;
import com.example.clock.helpers.notification_helpers.timer.TimerTriggeringNotificationHelper;
import com.example.clock.others.others.Time;
import com.example.clock.others.others.time_objects.time_object_settings.HistoryObjectSettings;

import java.io.Serializable;

public enum HistoryObjectType implements Serializable {
    ALARM() {
        @Override
        public boolean isDelayable() {
            return true;
        }

        @Override
        public int getIconResource() {
            return R.drawable.alarm;
        }

        @Override
        public String getNameInString(Context context) {
            return context.getString(R.string.alarm);
        }

        @Override
        public String getTimeInString(Context context, boolean is24HourFormat, Time time) {
            return time.getTimeInString3(context, is24HourFormat);
        }

        @Override
        public int getTriggeringNotificationId() {
            return NotificationIdHelper.ALARM_TRIGGERING_NOTIFICATION_ID;
        }

        @Override
        public Notification updateTriggeringNotification(Context context, HistoryObjectSettings historyObjectSettings, boolean notify) {
            return AlarmTriggeringNotificationHelper.updateNotification(context, historyObjectSettings, notify);
        }
    }, DELAYED_ALARM() {
        @Override
        public boolean isDelayable() {
            return true;
        }

        @Override
        public int getIconResource() {
            return R.drawable.delayed_alarm;
        }

        @Override
        public String getNameInString(Context context) {
            return context.getString(R.string.delayed_alarm);
        }

        @Override
        public String getTimeInString(Context context, boolean is24HourFormat, Time time) {
            return time.getTimeInString3(context, is24HourFormat);
        }

        @Override
        public int getTriggeringNotificationId() {
            return NotificationIdHelper.ALARM_TRIGGERING_NOTIFICATION_ID;
        }

        @Override
        public Notification updateTriggeringNotification(Context context, HistoryObjectSettings historyObjectSettings, boolean notify) {
            return AlarmTriggeringNotificationHelper.updateNotification(context, historyObjectSettings, notify);
        }
    }, TIMER() {
        @Override
        public boolean isDelayable() {
            return false;
        }

        @Override
        public int getIconResource() {
            return R.drawable.timer;
        }

        @Override
        public String getNameInString(Context context) {
            return context.getString(R.string.timer);
        }

        @Override
        public String getTimeInString(Context context, boolean is24HourFormat, Time time) {
            return time.getTimeInString4();
        }

        @Override
        public int getTriggeringNotificationId() {
            return NotificationIdHelper.TIMER_TRIGGERING_NOTIFICATION_ID;
        }

        @Override
        public Notification updateTriggeringNotification(Context context, HistoryObjectSettings historyObjectSettings, boolean notify) {
            return TimerTriggeringNotificationHelper.updateNotification(context, historyObjectSettings, notify);
        }
    };

    public abstract boolean isDelayable();

    public abstract int getIconResource();

    public abstract String getNameInString(Context context);

    public abstract String getTimeInString(Context context, boolean is24HourFormat, Time time);

    public abstract int getTriggeringNotificationId();

    public abstract Notification updateTriggeringNotification(Context context, HistoryObjectSettings historyObjectSettings, boolean notify);
}