package com.example.clock.lists.action_listeners;

import androidx.recyclerview.widget.RecyclerView;

public interface CheckListener<ViewHolder extends RecyclerView.ViewHolder> extends ActionListener {
    void onCheck(ViewHolder viewHolder, int position);
}