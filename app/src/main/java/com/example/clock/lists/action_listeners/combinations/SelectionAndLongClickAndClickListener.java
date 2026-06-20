package com.example.clock.lists.action_listeners.combinations;

import androidx.recyclerview.widget.RecyclerView;

import com.example.clock.lists.action_listeners.LongClickListener;

public interface SelectionAndLongClickAndClickListener<ViewHolder extends RecyclerView.ViewHolder>
        extends SelectionAndClickListener<ViewHolder>, LongClickListener {
}