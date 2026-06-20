package com.example.clock.lists.view_holders.settings.settings;

import android.view.View;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatImageView;

import com.example.clock.R;
import com.example.clock.lists.view_holders.settings.SettingsDescriptionViewHolder;

public class SettingsButtonViewHolder extends SettingsDescriptionViewHolder {
    public final TextView choiceText;
    public final AppCompatImageView settingButton;

    public SettingsButtonViewHolder(View itemView) {
        super(itemView);
        choiceText = itemView.findViewById(R.id.choice_text);
        settingButton = itemView.findViewById(R.id.setting_button);
    }
}