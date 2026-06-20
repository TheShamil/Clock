package com.example.clock.lists.adapters.history.history;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.example.clock.R;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.view_holder_binding_helpers.history.HistoryRemovableViewHolderBindingHelper;
import com.example.clock.lists.action_listeners.combinations.SelectionAndClickListener;
import com.example.clock.lists.adapters.history.HistoryCommonAdapter;
import com.example.clock.lists.view_holders.history.HistoryRemovableViewHolder;
import com.example.clock.others.others.time_objects.history.HistoryObject;

import java.util.ArrayList;

public class HistoryRemovableAdapter extends HistoryCommonAdapter<HistoryRemovableViewHolder, SelectionAndClickListener<HistoryRemovableViewHolder>> {
    public HistoryRemovableAdapter(Context context, SelectionAndClickListener<HistoryRemovableViewHolder> actionListener) {
        super(context, actionListener);
    }

    @NonNull
    @Override
    public HistoryRemovableViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new HistoryRemovableViewHolder(LayoutInflater.from(context).inflate(R.layout.history_object_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryRemovableViewHolder holder, int position) {
        ArrayList<HistoryObject> history = FileHelper.getHistory(context);
        if (history == null) return;

        HistoryObject historyObject = history.get(position);

        holder.isVibrationIconOrSelectButton.setOnClickListener(v -> actionListener.onSelect(holder, position));

        HistoryRemovableViewHolderBindingHelper.bindHistoryRemovableViewHolder(context, holder, historyObject, true,
                false);

        onBindViewHolderFinished(holder, position, historyObject);
    }
}