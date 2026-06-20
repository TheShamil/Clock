package com.example.clock.lists.adapters.alarm.alarm;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.example.clock.R;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.view_holder_binding_helpers.alarm.AlarmViewHolderBindingHelper;
import com.example.clock.lists.action_listeners.combinations.CheckAndLongClickAndClickListener;
import com.example.clock.lists.adapters.alarm.AlarmCommonAdapter;
import com.example.clock.lists.view_holders.alarm.alarm.AlarmViewHolder;
import com.example.clock.others.others.time_objects.Alarm;

import java.util.ArrayList;

public class AlarmAdapter extends AlarmCommonAdapter<AlarmViewHolder, CheckAndLongClickAndClickListener<AlarmViewHolder>> {
    public AlarmAdapter(Context context, CheckAndLongClickAndClickListener<AlarmViewHolder> actionListener) {
        super(context, actionListener);
    }

    @NonNull
    @Override
    public AlarmViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new AlarmViewHolder(LayoutInflater.from(context).inflate(R.layout.alarm_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull AlarmViewHolder holder, int position) {
        ArrayList<Alarm> alarms = FileHelper.getAlarms(context);
        if (alarms == null) return;

        Alarm alarm = alarms.get(position);

        holder.itemView.setOnLongClickListener(v -> {
            actionListener.onLongClick(position);
            return true;
        });

        holder.switchCompat.setOnCheckedChangeListener(null);
        AlarmViewHolderBindingHelper.bindAlarmViewHolder(context, holder, alarm, position);
        holder.switchCompat.setOnCheckedChangeListener((buttonView, isChecked) -> actionListener.onCheck(holder, position));

        onBindViewHolderFinished(holder, position, alarm);
    }
}