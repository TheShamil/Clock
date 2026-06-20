package com.example.clock.lists.views.settings.settings;

import com.example.clock.lists.view_holders.settings.settings.SettingsGroupViewHolder;
import com.example.clock.lists.views.settings.SettingsTitleView;

public class SettingsGroupView extends SettingsTitleView<SettingsGroupViewHolder> {
    public static final int SETTINGS_VIEW_GROUP_TYPE = 1;

    public SettingsGroupView(String title) {
        super(title);
    }

    @Override
    public int getItemViewType() {
        return SETTINGS_VIEW_GROUP_TYPE;
    }
}