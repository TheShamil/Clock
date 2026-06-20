package com.example.clock.lists.view_holders.history;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clock.R;

public class HistoryCommonViewHolder extends RecyclerView.ViewHolder {
    public final AppCompatImageView historyObjectIcon, isTriggeringMissedIcon, isVibrationIconOrSelectButton;
    public final TextView timeText;

    public HistoryCommonViewHolder(@NonNull View itemView) {
        super(itemView);
        historyObjectIcon = itemView.findViewById(R.id.history_object_icon);
        isTriggeringMissedIcon = itemView.findViewById(R.id.is_triggering_missed_icon);
        isVibrationIconOrSelectButton = itemView.findViewById(R.id.is_vibration_icon_or_select_button);
        timeText = itemView.findViewById(R.id.time_text);
    }
}