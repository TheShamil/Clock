package com.example.clock.lists.action_listeners.combinations;

import androidx.recyclerview.widget.RecyclerView;

import com.example.clock.lists.action_listeners.ClickListener;
import com.example.clock.lists.action_listeners.LongClickListener;

public interface LongClickAndClickListener<ViewHolder extends RecyclerView.ViewHolder> extends LongClickListener, ClickListener<ViewHolder> {
}