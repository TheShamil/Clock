package com.example.clock.lists.view_holders.settings;

import android.view.View;
import android.widget.TextView;

import com.example.clock.R;

public abstract class SettingsDescriptionViewHolder extends SettingsTitleViewHolder {
    public final TextView descriptionText;

    public SettingsDescriptionViewHolder(View itemView) {
        super(itemView);
        descriptionText = itemView.findViewById(R.id.description_text);
    }
}