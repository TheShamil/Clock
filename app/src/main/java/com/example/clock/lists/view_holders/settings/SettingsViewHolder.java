package com.example.clock.lists.view_holders.settings;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import com.example.clock.R;
import com.example.clock.lists.view_holders.settings.settings.SettingsButtonViewHolder;
import com.example.clock.lists.view_holders.settings.settings.SettingsDividerViewHolder;
import com.example.clock.lists.view_holders.settings.settings.SettingsGroupViewHolder;
import com.example.clock.lists.view_holders.settings.settings.SettingsSwitchViewHolder;
import com.example.clock.lists.views.settings.settings.SettingsButtonView;
import com.example.clock.lists.views.settings.settings.SettingsDividerView;
import com.example.clock.lists.views.settings.settings.SettingsGroupView;
import com.example.clock.lists.views.settings.settings.SettingsSwitchView;

public abstract class SettingsViewHolder extends RecyclerView.ViewHolder {
    public SettingsViewHolder(View itemView) {
        super(itemView);
    }

    public static SettingsViewHolder create(LayoutInflater layoutInflater, ViewGroup parent, int viewType) {
        switch (viewType) {
            case SettingsDividerView.SETTINGS_VIEW_DIVIDER_TYPE:
                return new SettingsDividerViewHolder(layoutInflater.inflate(R.layout.settings_recycler_view_divider_item, parent, false));
            case SettingsGroupView.SETTINGS_VIEW_GROUP_TYPE:
                return new SettingsGroupViewHolder(layoutInflater.inflate(R.layout.settings_recycler_view_group_item, parent, false));
            case SettingsButtonView.SETTINGS_VIEW_WITH_BUTTON_TYPE:
                return new SettingsButtonViewHolder(layoutInflater.inflate(R.layout.settings_recycler_view_item_with_button, parent, false));
            case SettingsSwitchView.SETTINGS_VIEW_WITH_SWITCH_TYPE:
                return new SettingsSwitchViewHolder(layoutInflater.inflate(R.layout.settings_recycler_view_item_with_switch, parent, false));
            default:
                return null;
        }
    }
}