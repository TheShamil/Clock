package com.example.clock.lists.adapters.alarm.alarm;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.example.clock.R;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.view_holder_binding_helpers.alarm.AlarmRemovableViewHolderBindingHelper;
import com.example.clock.lists.action_listeners.combinations.SelectionAndClickListener;
import com.example.clock.lists.adapters.alarm.AlarmCommonAdapter;
import com.example.clock.lists.view_holders.alarm.alarm.AlarmRemovableViewHolder;
import com.example.clock.others.others.time_objects.Alarm;

import java.util.ArrayList;

public class AlarmRemovableAdapter extends AlarmCommonAdapter<AlarmRemovableViewHolder, SelectionAndClickListener<AlarmRemovableViewHolder>> {
    public AlarmRemovableAdapter(Context context, SelectionAndClickListener<AlarmRemovableViewHolder> actionListener) {
        super(context, actionListener);
    }

    @NonNull
    @Override
    public AlarmRemovableViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new AlarmRemovableViewHolder(LayoutInflater.from(context).inflate(R.layout.alarm_selectable_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull AlarmRemovableViewHolder holder, int position) {
        ArrayList<Alarm> alarms = FileHelper.getAlarms(context);
        if (alarms == null) return;

        Alarm alarm = alarms.get(position);

        holder.selectButton.setOnClickListener(v -> actionListener.onSelect(holder, position));
        AlarmRemovableViewHolderBindingHelper.bindAlarmRemovableViewHolder(context, holder, alarm);

        onBindViewHolderFinished(holder, position, alarm);
    }
}