package com.example.clock.lists.action_listeners;

import androidx.recyclerview.widget.RecyclerView;

public interface SelectionListener<ViewHolder extends RecyclerView.ViewHolder> extends ActionListener {
    void onSelect(ViewHolder viewHolder, int position);
}