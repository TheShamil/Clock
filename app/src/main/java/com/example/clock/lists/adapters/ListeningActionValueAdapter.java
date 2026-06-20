package com.example.clock.lists.adapters;

import android.content.Context;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public abstract class ListeningActionValueAdapter
        <ViewHolder extends RecyclerView.ViewHolder, Value, ActionListener extends com.example.clock.lists.action_listeners.ActionListener>
        extends ValueAdapter<ViewHolder, Value> {
    protected final ActionListener actionListener;

    public ListeningActionValueAdapter(Context context, List<Value> values, ActionListener actionListener) {
        super(context, values);
        this.actionListener = actionListener;
    }
}