package com.example.clock.helpers.view_holder_binding_helpers.alarm;

import android.content.Context;
import android.content.res.Resources;
import android.text.format.DateFormat;
import android.view.View;

import com.example.clock.R;
import com.example.clock.helpers.view_holder_binding_helpers.ViewHolderBindingHelper;
import com.example.clock.lists.view_holders.alarm.AlarmCommonViewHolder;
import com.example.clock.others.others.time_objects.Alarm;

public class AlarmCommonViewHolderBindingHelper {
    public static void bindAlarmCommonViewHolder(Context context, AlarmCommonViewHolder alarmCommonViewHolder, Alarm alarm, int alarmPosition) {
        boolean is24HourFormat = DateFormat.is24HourFormat(context);
        alarmCommonViewHolder.alarmTimeText.setText(alarm.alarmSettings.time.getTimeInString1(is24HourFormat));

        if (alarm.delayedAlarm.isStarted(context, alarmPosition)) {
            alarmCommonViewHolder.delayedAlarmIcon.setVisibility(View.VISIBLE);
            alarmCommonViewHolder.delayedAlarmMargin.setVisibility(View.VISIBLE);
        } else {
            alarmCommonViewHolder.delayedAlarmIcon.setVisibility(View.GONE);
            alarmCommonViewHolder.delayedAlarmMargin.setVisibility(View.GONE);
        }

        ViewHolderBindingHelper.bindViewHolderWithDisappearingTextView(alarmCommonViewHolder.alarmTimeOfDayText,
                alarm.alarmSettings.time.getTimeOfDayInString(context, is24HourFormat));

        alarmCommonViewHolder.descriptionText.setText(alarm.alarmSettings.description);
        alarmCommonViewHolder.repeatText.setText(alarm.alarmSettings.repeat.getInString(context));

        Resources resources = context.getResources();
        int darkGrayColor = resources.getColor(R.color.dark_gray);

        if (alarm.isStarted(context, alarmPosition)) {
            alarmCommonViewHolder.alarmTimer.start(context, alarm.alarmSettings, alarmCommonViewHolder.remainingTimeText);
            alarmCommonViewHolder.setColor(resources.getColor(R.color.black), darkGrayColor, darkGrayColor);
        } else alarmCommonViewHolder.setColor(darkGrayColor, resources.getColor(android.R.color.transparent), resources.getColor(R.color.light_gray));
    }
}