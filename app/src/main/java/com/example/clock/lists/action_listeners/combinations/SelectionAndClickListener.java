package com.example.clock.lists.action_listeners.combinations;

import androidx.recyclerview.widget.RecyclerView;

import com.example.clock.lists.action_listeners.SelectionListener;
import com.example.clock.lists.action_listeners.ClickListener;

public interface SelectionAndClickListener<ViewHolder extends RecyclerView.ViewHolder>
        extends SelectionListener<ViewHolder>, ClickListener<ViewHolder> {
}