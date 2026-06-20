package com.example.clock.lists.adapters;

import android.content.Context;

import androidx.recyclerview.widget.RecyclerView;

public abstract class ListeningActionAdapter
        <ViewHolder extends RecyclerView.ViewHolder, ActionListener extends com.example.clock.lists.action_listeners.ActionListener>
        extends Adapter<ViewHolder> {
    protected final ActionListener actionListener;

    public ListeningActionAdapter(Context context, ActionListener actionListener) {
        super(context);
        this.actionListener = actionListener;
    }
}