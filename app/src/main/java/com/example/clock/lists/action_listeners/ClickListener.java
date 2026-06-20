package com.example.clock.lists.action_listeners;

import androidx.recyclerview.widget.RecyclerView;

public interface ClickListener<ViewHolder extends RecyclerView.ViewHolder> extends ActionListener {
    void onClick(ViewHolder viewHolder, int position);
}