package com.example.clock.lists.views;

import androidx.recyclerview.widget.RecyclerView;

public abstract class View<ViewHolder extends RecyclerView.ViewHolder> {
    public abstract int getItemViewType();

    public abstract void onBindViewHolder(ViewHolder viewHolder);
}