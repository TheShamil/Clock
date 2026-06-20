package com.example.clock.lists.adapters.alarm;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.view_holder_binding_helpers.alarm.AlarmCommonViewHolderBindingHelper;
import com.example.clock.lists.action_listeners.ClickListener;
import com.example.clock.lists.adapters.ListeningActionAdapter;
import com.example.clock.lists.view_holders.alarm.AlarmCommonViewHolder;
import com.example.clock.others.others.time_objects.Alarm;

public abstract class AlarmCommonAdapter<ViewHolder extends AlarmCommonViewHolder, ActionListener extends ClickListener<ViewHolder>>
        extends ListeningActionAdapter<ViewHolder, ActionListener> {
    public AlarmCommonAdapter(Context context, ActionListener actionListener) {
        super(context, actionListener);
    }

    protected void onBindViewHolderFinished(@NonNull ViewHolder holder, int position, Alarm alarm) {
        holder.itemView.setOnClickListener(v -> actionListener.onClick(holder, position));
        AlarmCommonViewHolderBindingHelper.bindAlarmCommonViewHolder(context, holder, alarm, position);
    }

    @Override
    public int getItemCount() {
        return getItemCount(FileHelper.getAlarms(context));
    }

    @Override
    public void onViewRecycled(@NonNull ViewHolder holder) {
        super.onViewRecycled(holder);
        holder.alarmTimer.cancel();
    }
}