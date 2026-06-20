package com.example.clock.helpers.view_holder_binding_helpers.alarm_trash;

import android.content.Context;
import android.text.format.DateFormat;

import com.example.clock.helpers.view_holder_binding_helpers.SelectableViewHolderBindingHelper;
import com.example.clock.helpers.view_holder_binding_helpers.ViewHolderBindingHelper;
import com.example.clock.lists.view_holders.alarm_trash.AlarmTrashViewHolder;
import com.example.clock.others.others.time_objects.time_object_settings.AlarmSettings;

public class AlarmTrashViewHolderBindingHelper {
    public static void bindAlarmTrashViewHolder(Context context, AlarmTrashViewHolder alarmTrashViewHolder, AlarmSettings alarmSettings,
                                                boolean isSelected) {
        boolean is24HourFormat = DateFormat.is24HourFormat(context);
        alarmTrashViewHolder.alarmTimeText.setText(alarmSettings.time.getTimeInString1(is24HourFormat));

        ViewHolderBindingHelper.bindViewHolderWithDisappearingTextView(alarmTrashViewHolder.alarmTimeOfDayText,
                alarmSettings.time.getTimeOfDayInString(context, is24HourFormat));

        alarmTrashViewHolder.descriptionText.setText(alarmSettings.description);
        alarmTrashViewHolder.repeatText.setText(alarmSettings.repeat.getInString(context));

        SelectableViewHolderBindingHelper.bindSelectableViewHolder(context, isSelected, alarmTrashViewHolder.root, alarmTrashViewHolder.selectButton,
                false, true);
    }
}