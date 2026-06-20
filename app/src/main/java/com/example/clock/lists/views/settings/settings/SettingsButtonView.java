package com.example.clock.lists.views.settings.settings;

import com.example.clock.lists.view_holders.settings.settings.SettingsButtonViewHolder;
import com.example.clock.lists.views.settings.SettingsDescriptionView;

public class SettingsButtonView extends SettingsDescriptionView<SettingsButtonViewHolder> {
    public static final int SETTINGS_VIEW_WITH_BUTTON_TYPE = 2;
    public final OnButtonClickListener onButtonClickListener;
    public String choice;

    public SettingsButtonView(String title, String description, String choice, OnButtonClickListener onButtonClickListener) {
        super(title, description);
        this.choice = choice;
        this.onButtonClickListener = onButtonClickListener;
    }

    @Override
    public int getItemViewType() {
        return SETTINGS_VIEW_WITH_BUTTON_TYPE;
    }

    @Override
    public void onBindViewHolder(SettingsButtonViewHolder viewHolder) {
        super.onBindViewHolder(viewHolder);

        viewHolder.choiceText.setText(choice);

        viewHolder.itemView.setOnClickListener(v -> onButtonClickListener.onButtonClick(this, viewHolder));

        viewHolder.settingButton.setOnClickListener(v -> onButtonClickListener.onButtonClick(this, viewHolder));
    }

    public interface OnButtonClickListener {
        void onButtonClick(SettingsButtonView settingsButtonView, SettingsButtonViewHolder settingsButtonViewHolder);
    }
}