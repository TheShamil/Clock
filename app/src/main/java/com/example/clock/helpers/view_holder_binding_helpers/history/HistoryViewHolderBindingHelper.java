package com.example.clock.helpers.view_holder_binding_helpers.history;

import com.example.clock.R;
import com.example.clock.lists.view_holders.history.HistoryCommonViewHolder;
import com.example.clock.others.others.time_objects.history.HistoryObject;

public class HistoryViewHolderBindingHelper {
    public static void bindHistoryViewHolder(HistoryCommonViewHolder historyCommonViewHolder, HistoryObject historyObject) {
        if (historyObject.historyObjectSettings.isVibration)
            historyCommonViewHolder.isVibrationIconOrSelectButton.setImageResource(R.drawable.vibration);
        else historyCommonViewHolder.isVibrationIconOrSelectButton.setImageResource(R.drawable.vibration_off);
    }
}