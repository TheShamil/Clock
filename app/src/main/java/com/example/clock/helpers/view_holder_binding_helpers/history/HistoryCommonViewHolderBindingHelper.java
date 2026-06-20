package com.example.clock.helpers.view_holder_binding_helpers.history;

import android.content.Context;
import android.text.format.DateFormat;

import androidx.appcompat.content.res.AppCompatResources;

import com.example.clock.R;
import com.example.clock.lists.view_holders.history.HistoryCommonViewHolder;
import com.example.clock.others.others.time_objects.history.HistoryObject;

public class HistoryCommonViewHolderBindingHelper {
    public static void bindHistoryCommonViewHolder(Context context, HistoryCommonViewHolder historyCommonViewHolder, HistoryObject historyObject) {
        historyCommonViewHolder.historyObjectIcon.setImageResource(historyObject.historyObjectSettings.historyObjectType.getIconResource());

        if (historyObject.isTriggeringMissed) {
            historyCommonViewHolder.isTriggeringMissedIcon.setImageResource(R.drawable.arrow_missed);
            historyCommonViewHolder.timeText.setTextColor(AppCompatResources.getColorStateList(context, R.color.red));
        } else {
            historyCommonViewHolder.isTriggeringMissedIcon.setImageResource(R.drawable.arrow_received);
            historyCommonViewHolder.timeText.setTextColor(AppCompatResources.getColorStateList(context, R.color.green));
        }

        historyCommonViewHolder.timeText.setText(historyObject.historyObjectSettings.historyObjectType.getTimeInString(
                context, DateFormat.is24HourFormat(context), historyObject.historyObjectSettings.time
        ));
    }
}