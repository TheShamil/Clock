package com.example.clock.helpers.view_holder_binding_helpers.alarm;

import android.content.Context;

import com.example.clock.lists.view_holders.alarm.alarm.AlarmViewHolder;
import com.example.clock.others.others.time_objects.Alarm;

public class AlarmViewHolderBindingHelper {
    public static void bindAlarmViewHolder(Context context, AlarmViewHolder alarmViewHolder, Alarm alarm, int alarmPosition) {
        alarmViewHolder.switchCompat.setChecked(alarm.isStarted(context, alarmPosition));
    }
}