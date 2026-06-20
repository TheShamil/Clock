package com.example.clock.lists.adapters.alarm_trash;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.example.clock.R;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.view_holder_binding_helpers.alarm_trash.AlarmTrashViewHolderBindingHelper;
import com.example.clock.lists.action_listeners.ClickListener;
import com.example.clock.lists.action_listeners.SelectionListener;
import com.example.clock.lists.adapters.ListeningActionAdapter;
import com.example.clock.lists.view_holders.alarm_trash.AlarmTrashViewHolder;
import com.example.clock.others.others.time_objects.time_object_settings.AlarmSettings;

public abstract class AlarmTrashCommonAdapter<ActionListener extends SelectionListener<AlarmTrashViewHolder> & ClickListener<AlarmTrashViewHolder>>
        extends ListeningActionAdapter<AlarmTrashViewHolder, ActionListener> {
    public AlarmTrashCommonAdapter(Context context, ActionListener actionListener) {
        super(context, actionListener);
    }

    @NonNull
    @Override
    public AlarmTrashViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new AlarmTrashViewHolder(LayoutInflater.from(context).inflate(R.layout.alarm_selectable_item, parent, false));
    }

    protected void onBindViewHolderFinished(@NonNull AlarmTrashViewHolder holder, int position, AlarmSettings alarmSettings, boolean isSelected) {
        holder.itemView.setOnClickListener(v -> actionListener.onClick(holder, position));
        holder.selectButton.setOnClickListener(v -> actionListener.onSelect(holder, position));
        AlarmTrashViewHolderBindingHelper.bindAlarmTrashViewHolder(context, holder, alarmSettings, isSelected);
    }

    @Override
    public int getItemCount() {
        return getItemCount(FileHelper.getAlarmTrash(context));
    }
}