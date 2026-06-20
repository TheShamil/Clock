package com.example.clock.activities.other_activities;

import com.example.clock.lists.view_holders.settings.settings.SettingsButtonViewHolder;
import com.example.clock.lists.views.settings.settings.SettingsButtonView;

public abstract class ActivityHavingSettings extends DialogActivity {
    protected final void updateSettingsChoice(SettingsButtonView settingsViewWithButton, SettingsButtonViewHolder settingsButtonViewHolder,
                                              String choice) {
        settingsViewWithButton.choice = choice;
        settingsButtonViewHolder.choiceText.setText(choice);
    }
}