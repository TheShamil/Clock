package com.example.clock.helpers.view_holder_helpers;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clock.lists.view_holders.alarm.AlarmCommonViewHolder;

public class AlarmCommonViewHolderHelper {
    public static void cancelAlarmTimersOfVisibleHolders(LinearLayoutManager layoutManager, RecyclerView recyclerView) {
        for (int i = layoutManager.findFirstVisibleItemPosition(); i <= layoutManager.findLastVisibleItemPosition(); i++) {
            AlarmCommonViewHolder holder = (AlarmCommonViewHolder) recyclerView.findViewHolderForAdapterPosition(i);
            if (holder != null) holder.cancelAlarmTimer();
        }
    }
}