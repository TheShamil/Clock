package com.example.clock.lists.view_holders.alarm;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clock.R;
import com.example.clock.helpers.animation_helpers.ImageViewAnimationHelper;
import com.example.clock.utilities.AlarmTimer;

public abstract class AlarmCommonViewHolder extends RecyclerView.ViewHolder {
    public final TextView alarmTimeText, alarmTimeOfDayText, descriptionText, repeatText, remainingTimeText;
    public final AppCompatImageView delayedAlarmIcon;
    public final View delayedAlarmMargin;
    public final AlarmTimer alarmTimer = new AlarmTimer();

    public AlarmCommonViewHolder(@NonNull View itemView) {
        super(itemView);
        alarmTimeText = itemView.findViewById(R.id.triggering_time_text);
        alarmTimeOfDayText = itemView.findViewById(R.id.alarm_time_of_day_text);
        descriptionText = itemView.findViewById(R.id.description_text);
        repeatText = itemView.findViewById(R.id.repeat_text);
        remainingTimeText = itemView.findViewById(R.id.remaining_time_text);
        delayedAlarmIcon = itemView.findViewById(R.id.delayed_alarm_icon);
        delayedAlarmMargin = itemView.findViewById(R.id.delayed_alarm_margin);
    }

    public void setColor(int alarmTimeColor, int remainingTimeColor, int othersColor) {
        alarmTimeText.setTextColor(alarmTimeColor);
        alarmTimeOfDayText.setTextColor(alarmTimeColor);
        remainingTimeText.setTextColor(remainingTimeColor);
        descriptionText.setTextColor(othersColor);
        repeatText.setTextColor(othersColor);

        delayedAlarmIcon.setColorFilter(othersColor);
        delayedAlarmIcon.setTag(ImageViewAnimationHelper.IMAGE_COLOR_TAG_KEY, othersColor);
    }

    public void cancelAlarmTimer() {
        if (!remainingTimeText.getText().toString().isEmpty()) alarmTimer.cancel();
    }
}