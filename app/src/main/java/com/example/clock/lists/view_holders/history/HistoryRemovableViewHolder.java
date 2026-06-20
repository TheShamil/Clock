package com.example.clock.lists.view_holders.history;

import android.view.View;
import android.widget.FrameLayout;

import com.example.clock.R;

public class HistoryRemovableViewHolder extends HistoryCommonViewHolder {
    public final FrameLayout root;

    public HistoryRemovableViewHolder(View view) {
        super(view);
        root = view.findViewById(R.id.root);
    }
}