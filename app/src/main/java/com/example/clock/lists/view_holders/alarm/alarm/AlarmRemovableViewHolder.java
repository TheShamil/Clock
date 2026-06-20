package com.example.clock.lists.view_holders.alarm.alarm;

import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;

import com.example.clock.R;
import com.example.clock.lists.view_holders.alarm.AlarmCommonViewHolder;

public class AlarmRemovableViewHolder extends AlarmCommonViewHolder {
    public final FrameLayout root;
    public final AppCompatImageView selectButton;

    public AlarmRemovableViewHolder(@NonNull View itemView) {
        super(itemView);
        root = itemView.findViewById(R.id.root);
        selectButton = itemView.findViewById(R.id.select_button);
    }
}