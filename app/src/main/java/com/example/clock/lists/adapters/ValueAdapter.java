package com.example.clock.lists.adapters;

import android.content.Context;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public abstract class ValueAdapter<ViewHolder extends RecyclerView.ViewHolder, Value> extends Adapter<ViewHolder> {
    protected final List<Value> values;

    public ValueAdapter(Context context, List<Value> values) {
        super(context);
        this.values = values;
    }

    @Override
    public int getItemCount() {
        return values.size();
    }
}