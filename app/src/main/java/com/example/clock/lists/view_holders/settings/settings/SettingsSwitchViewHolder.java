package com.example.clock.lists.view_holders.settings.settings;

import android.view.View;

import androidx.appcompat.widget.SwitchCompat;

import com.example.clock.R;
import com.example.clock.lists.view_holders.settings.SettingsDescriptionViewHolder;

public class SettingsSwitchViewHolder extends SettingsDescriptionViewHolder {
    public final SwitchCompat settingSwitch;

    public SettingsSwitchViewHolder(View itemView) {
        super(itemView);
        settingSwitch = itemView.findViewById(R.id.setting_switch);
    }
}