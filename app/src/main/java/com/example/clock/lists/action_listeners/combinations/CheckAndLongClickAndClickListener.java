package com.example.clock.lists.action_listeners.combinations;

import androidx.recyclerview.widget.RecyclerView;

import com.example.clock.lists.action_listeners.CheckListener;

public interface CheckAndLongClickAndClickListener<ViewHolder extends RecyclerView.ViewHolder>
        extends CheckListener<ViewHolder>, LongClickAndClickListener<ViewHolder> {
}