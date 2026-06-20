package com.example.clock.lists.adapters.popup_list;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.example.clock.R;
import com.example.clock.lists.action_listeners.ClickListener;
import com.example.clock.lists.adapters.ListeningActionValueAdapter;
import com.example.clock.lists.view_holders.popup_list.PopupListItemViewHolder;

import java.util.List;

public class PopupListAdapter extends ListeningActionValueAdapter<PopupListItemViewHolder, String, ClickListener<PopupListItemViewHolder>> {
    private final int[] iconResources;

    public PopupListAdapter(Context context, List<String> values, ClickListener<PopupListItemViewHolder> actionListener, int[] iconResources) {
        super(context, values, actionListener);
        this.iconResources = iconResources;
    }

    @NonNull
    @Override
    public PopupListItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new PopupListItemViewHolder(LayoutInflater.from(context).inflate(R.layout.popup_list_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull PopupListItemViewHolder holder, int position) {
        holder.text.setText(values.get(position));
        holder.icon.setImageResource(iconResources[position]);
        holder.itemView.setOnClickListener(v -> actionListener.onClick(holder, position));
    }
}