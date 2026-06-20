package com.example.clock.lists.adapters.history.history;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.example.clock.R;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.view_holder_binding_helpers.history.HistoryViewHolderBindingHelper;
import com.example.clock.lists.action_listeners.combinations.LongClickAndClickListener;
import com.example.clock.lists.adapters.history.HistoryCommonAdapter;
import com.example.clock.lists.view_holders.history.HistoryCommonViewHolder;
import com.example.clock.others.others.time_objects.history.HistoryObject;

import java.util.ArrayList;

public class HistoryAdapter extends HistoryCommonAdapter<HistoryCommonViewHolder, LongClickAndClickListener<HistoryCommonViewHolder>> {
    public HistoryAdapter(Context context, LongClickAndClickListener<HistoryCommonViewHolder> actionListener) {
        super(context, actionListener);
    }

    @NonNull
    @Override
    public HistoryCommonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new HistoryCommonViewHolder(LayoutInflater.from(context).inflate(R.layout.history_object_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryCommonViewHolder holder, int position) {
        ArrayList<HistoryObject> history = FileHelper.getHistory(context);
        if (history == null) return;

        HistoryObject historyObject = history.get(position);

        holder.itemView.setOnLongClickListener(v -> {
            actionListener.onLongClick(position);
            return true;
        });

        HistoryViewHolderBindingHelper.bindHistoryViewHolder(holder, historyObject);

        onBindViewHolderFinished(holder, position, historyObject);
    }
}