package com.example.clock.lists.view_holders.alarm.alarm;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SwitchCompat;

import com.example.clock.R;
import com.example.clock.helpers.animation_helpers.ImageViewAnimationHelper;
import com.example.clock.helpers.animation_helpers.TextViewAnimationHelper;
import com.example.clock.lists.view_holders.alarm.AlarmCommonViewHolder;

public class AlarmViewHolder extends AlarmCommonViewHolder {
    public final SwitchCompat switchCompat;

    public AlarmViewHolder(@NonNull View itemView) {
        super(itemView);
        switchCompat = itemView.findViewById(R.id.switch_compat);
    }

    public void setColorWithAnimation(int alarmTimeColor, int remainingTimeColor, int othersColor) {
        TextViewAnimationHelper.animateTextColor(alarmTimeText, alarmTimeColor);
        TextViewAnimationHelper.animateTextColor(alarmTimeOfDayText, alarmTimeColor);
        TextViewAnimationHelper.animateTextColor(remainingTimeText, remainingTimeColor);
        TextViewAnimationHelper.animateTextColor(descriptionText, othersColor);
        TextViewAnimationHelper.animateTextColor(repeatText, othersColor);

        ImageViewAnimationHelper.animateImageColor(delayedAlarmIcon, othersColor);
    }
}