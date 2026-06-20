package com.example.clock.lists.views.settings;

import com.example.clock.lists.view_holders.settings.SettingsDescriptionViewHolder;
import com.example.clock.helpers.view_holder_binding_helpers.ViewHolderBindingHelper;

public abstract class SettingsDescriptionView<ViewHolder extends SettingsDescriptionViewHolder> extends SettingsTitleView<ViewHolder> {
    public final String description;

    public SettingsDescriptionView(String title, String description) {
        super(title);
        this.description = description;
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder) {
        super.onBindViewHolder(viewHolder);
        ViewHolderBindingHelper.bindViewHolderWithDisappearingTextView(viewHolder.descriptionText, description);
    }
}