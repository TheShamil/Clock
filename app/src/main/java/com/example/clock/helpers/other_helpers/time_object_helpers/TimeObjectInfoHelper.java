package com.example.clock.helpers.other_helpers.time_object_helpers;

import android.content.Context;
import android.text.format.DateFormat;

import com.example.clock.R;
import com.example.clock.others.others.Time;
import com.example.clock.others.others.ringtones.Ringtone;
import com.example.clock.others.others.repeats.Repeat;
import com.example.clock.others.others.time_objects.history.HistoryObjectType;

public class TimeObjectInfoHelper {
    public static String getTriggeringTimeObjectInString(Context context, HistoryObjectType historyObjectType) {
        return context.getString(R.string.triggering_time_object_info, historyObjectType.getNameInString(context));
    }

    public static String isTriggeringMissedInString(Context context, boolean isTriggeringMissed) {
        return context.getString(R.string.is_triggering_missed_info,
                isTriggeringMissed ? context.getString(R.string.triggering_is_missed) : context.getString(R.string.triggering_is_accepted));
    }

    public static String getTimeInString(Context context, Time time, HistoryObjectType historyObjectType) {
        return context.getString(R.string.time_info, historyObjectType.getTimeInString(context, DateFormat.is24HourFormat(context), time));
    }

    public static String getTriggeringDurationInString(Context context, Time triggeringDuration) {
        return context.getString(R.string.triggering_duration_info, triggeringDuration.getTimeInString7(context));
    }

    public static String getRepeatInString(Context context, Repeat repeat) {
        return context.getString(R.string.repeat_info, repeat.getInString(context));
    }

    public static String getRingtoneInString(Context context, Ringtone ringtone) {
        return context.getString(R.string.ringtone_info, ringtone.getInString(context));
    }

    public static String isVibrationInString(Context context, boolean isVibration) {
        return context.getString(R.string.is_vibration_info,
                isVibration ? context.getString(R.string.turned_on_feminine) : context.getString(R.string.turned_off_feminine));
    }

    public static String isRemovingAfterTriggeringInString(Context context, boolean isRemovingAfterTriggering) {
        return context.getString(R.string.is_removing_after_triggering_info,
                isRemovingAfterTriggering ? context.getString(R.string.turned_on_neuter) : context.getString(R.string.turned_off_neuter));
    }

    public static String getDescriptionInString(Context context, String description) {
        return context.getString(R.string.description_info, description);
    }

    public static String getDelayTimeInString(Context context, Time delayTime) {
        return context.getString(R.string.delay_time_info, delayTime.getTimeInString3(context, DateFormat.is24HourFormat(context)));
    }
}