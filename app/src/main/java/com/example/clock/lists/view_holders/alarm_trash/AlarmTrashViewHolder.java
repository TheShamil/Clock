package com.example.clock.lists.view_holders.alarm_trash;

import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clock.R;

public class AlarmTrashViewHolder extends RecyclerView.ViewHolder {
    public final TextView alarmTimeText, alarmTimeOfDayText, descriptionText, repeatText;
    public final FrameLayout root;
    public final AppCompatImageView selectButton;

    public AlarmTrashViewHolder(@NonNull View itemView) {
        super(itemView);
        alarmTimeText = itemView.findViewById(R.id.triggering_time_text);
        alarmTimeOfDayText = itemView.findViewById(R.id.alarm_time_of_day_text);
        descriptionText = itemView.findViewById(R.id.description_text);
        repeatText = itemView.findViewById(R.id.repeat_text);
        root = itemView.findViewById(R.id.root);
        selectButton = itemView.findViewById(R.id.select_button);
    }
}