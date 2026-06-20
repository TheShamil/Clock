package com.example.clock.lists.adapters.alarm_trash.alarm_trash;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.lists.action_listeners.combinations.SelectionAndLongClickAndClickListener;
import com.example.clock.lists.adapters.alarm_trash.AlarmTrashCommonAdapter;
import com.example.clock.lists.view_holders.alarm_trash.AlarmTrashViewHolder;
import com.example.clock.others.others.time_objects.time_object_settings.AlarmSettings;

import java.util.ArrayList;

public class AlarmTrashAdapter extends AlarmTrashCommonAdapter<SelectionAndLongClickAndClickListener<AlarmTrashViewHolder>> {
    public AlarmTrashAdapter(Context context, SelectionAndLongClickAndClickListener<AlarmTrashViewHolder> actionListener) {
        super(context, actionListener);
    }

    @Override
    public void onBindViewHolder(@NonNull AlarmTrashViewHolder holder, int position) {
        ArrayList<AlarmSettings> alarmsTrash = FileHelper.getAlarmTrash(context);
        if (alarmsTrash == null) return;

        holder.itemView.setOnLongClickListener(v -> {
            actionListener.onLongClick(position);
            return true;
        });

        AlarmSettings alarmSettings = alarmsTrash.get(position);
        onBindViewHolderFinished(holder, position, alarmSettings, alarmSettings.isSelectedForRestoring);
    }
}