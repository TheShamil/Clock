package com.example.clock.lists.views.settings;

import com.example.clock.lists.view_holders.settings.SettingsTitleViewHolder;
import com.example.clock.lists.views.View;

public abstract class SettingsTitleView<ViewHolder extends SettingsTitleViewHolder> extends View<ViewHolder> {
    public final String title;

    public SettingsTitleView(String title) {
        this.title = title;
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder) {
        viewHolder.titleText.setText(title);
    }
}