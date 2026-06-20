package com.example.clock.lists.views.settings.settings;

import com.example.clock.lists.view_holders.settings.settings.SettingsDividerViewHolder;
import com.example.clock.lists.views.View;

public class SettingsDividerView extends View<SettingsDividerViewHolder> {
    public static final int SETTINGS_VIEW_DIVIDER_TYPE = 0;

    @Override
    public int getItemViewType() {
        return SETTINGS_VIEW_DIVIDER_TYPE;
    }

    @Override
    public void onBindViewHolder(SettingsDividerViewHolder viewHolder) {
    }
}