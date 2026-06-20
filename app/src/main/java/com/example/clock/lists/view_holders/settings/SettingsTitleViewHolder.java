package com.example.clock.lists.view_holders.settings;

import android.view.View;
import android.widget.TextView;

import com.example.clock.R;

public abstract class SettingsTitleViewHolder extends SettingsViewHolder {
    public final TextView titleText;

    public SettingsTitleViewHolder(View itemView) {
        super(itemView);
        titleText = itemView.findViewById(R.id.title_text);
    }
}