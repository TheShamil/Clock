package com.example.clock.lists.views.settings.settings;

import android.widget.CompoundButton;

import com.example.clock.lists.view_holders.settings.settings.SettingsSwitchViewHolder;
import com.example.clock.lists.views.settings.SettingsDescriptionView;

public class SettingsSwitchView extends SettingsDescriptionView<SettingsSwitchViewHolder> {
    public static final int SETTINGS_VIEW_WITH_SWITCH_TYPE = 3;
    public final OnSwitchCheckedListener onSwitchCheckedListener;
    public boolean isSwitchChecked;

    public SettingsSwitchView(String title, String description, boolean isSwitchChecked, OnSwitchCheckedListener onSwitchCheckedListener) {
        super(title, description);
        this.isSwitchChecked = isSwitchChecked;
        this.onSwitchCheckedListener = onSwitchCheckedListener;
    }

    @Override
    public int getItemViewType() {
        return SETTINGS_VIEW_WITH_SWITCH_TYPE;
    }

    @Override
    public void onBindViewHolder(SettingsSwitchViewHolder viewHolder) {
        super.onBindViewHolder(viewHolder);

        viewHolder.itemView.setOnClickListener(v -> {
            viewHolder.settingSwitch.setOnCheckedChangeListener(null);
            viewHolder.settingSwitch.setChecked(!viewHolder.settingSwitch.isChecked());

            CompoundButton.OnCheckedChangeListener onCheckedChangeListener = (buttonView, isChecked) ->
                    isSwitchChecked = onSwitchCheckedListener.onSwitchCheck();
            onCheckedChangeListener.onCheckedChanged(viewHolder.settingSwitch, viewHolder.settingSwitch.isChecked());

            viewHolder.settingSwitch.setOnCheckedChangeListener(onCheckedChangeListener);
        });

        viewHolder.settingSwitch.setOnCheckedChangeListener(null);
        viewHolder.settingSwitch.setChecked(isSwitchChecked);
        viewHolder.settingSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> isSwitchChecked = onSwitchCheckedListener.onSwitchCheck());
    }

    public interface OnSwitchCheckedListener {
        boolean onSwitchCheck();
    }
}