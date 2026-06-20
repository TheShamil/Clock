package com.example.clock.helpers.view_holder_binding_helpers.alarm;

import android.content.Context;

import com.example.clock.helpers.view_holder_binding_helpers.SelectableViewHolderBindingHelper;
import com.example.clock.lists.view_holders.alarm.alarm.AlarmRemovableViewHolder;
import com.example.clock.others.others.time_objects.Alarm;

public class AlarmRemovableViewHolderBindingHelper {
    public static void bindAlarmRemovableViewHolder(Context context, AlarmRemovableViewHolder alarmRemovableViewHolder, Alarm alarm) {
        SelectableViewHolderBindingHelper.bindSelectableViewHolder(context, alarm.isSelectedForRemoving, alarmRemovableViewHolder.root,
                alarmRemovableViewHolder.selectButton, false, true);
    }
}