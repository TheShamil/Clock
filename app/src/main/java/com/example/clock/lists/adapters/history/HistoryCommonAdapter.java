package com.example.clock.lists.adapters.history;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.view_holder_binding_helpers.history.HistoryCommonViewHolderBindingHelper;
import com.example.clock.lists.action_listeners.ClickListener;
import com.example.clock.lists.adapters.ListeningActionAdapter;
import com.example.clock.lists.view_holders.history.HistoryCommonViewHolder;
import com.example.clock.others.others.time_objects.history.HistoryObject;

public abstract class HistoryCommonAdapter<ViewHolder extends HistoryCommonViewHolder, ActionListener extends ClickListener<ViewHolder>>
        extends ListeningActionAdapter<ViewHolder, ActionListener> {
    public HistoryCommonAdapter(Context context, ActionListener actionListener) {
        super(context, actionListener);
    }

    protected void onBindViewHolderFinished(@NonNull ViewHolder holder, int position, HistoryObject historyObject) {
        holder.itemView.setOnClickListener(v -> actionListener.onClick(holder, position));
        HistoryCommonViewHolderBindingHelper.bindHistoryCommonViewHolder(context, holder, historyObject);
    }

    @Override
    public int getItemCount() {
        return getItemCount(FileHelper.getHistory(context));
    }
}