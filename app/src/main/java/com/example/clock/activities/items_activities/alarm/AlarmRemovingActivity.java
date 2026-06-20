package com.example.clock.activities.items_activities.alarm;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clock.R;
import com.example.clock.activities.items_activities.RemovingActivity;
import com.example.clock.activities.other_activities.other_activities.AlarmSettingsActivity;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.other_helpers.time_object_helpers.time_object_helpers.AlarmsHelper;
import com.example.clock.helpers.popup_helpers.alarm.AlarmRemovablePopupHelper;
import com.example.clock.helpers.view_holder_helpers.AlarmCommonViewHolderHelper;
import com.example.clock.lists.action_listeners.combinations.SelectionAndClickListener;
import com.example.clock.lists.adapters.alarm.alarm.AlarmRemovableAdapter;
import com.example.clock.lists.edge_effect_factories.BounceEdgeEffectFactory;
import com.example.clock.lists.view_holders.alarm.alarm.AlarmRemovableViewHolder;
import com.example.clock.others.others.Time;
import com.example.clock.others.others.time_objects.Alarm;
import com.example.clock.others.others.time_objects.time_object_settings.AlarmSettings;
import com.example.clock.utilities.ChangeHandler;

import java.util.ArrayList;

public class AlarmRemovingActivity extends RemovingActivity<Alarm, AlarmRemovableAdapter> {
    protected LinearLayoutManager itemsLayoutManager;

    private ActivityResultLauncher<Intent> settingExistingAlarm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initializeFields();
        itemsRecyclerView.setEdgeEffectFactory(new BounceEdgeEffectFactory());
        registerSettingExistingAlarmLauncher();
    }

    private void initializeFields() {
        itemsLayoutManager = (LinearLayoutManager) itemsRecyclerView.getLayoutManager();
    }

    private void registerSettingExistingAlarmLauncher() {
        settingExistingAlarm = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result != null) if (result.getResultCode() == Activity.RESULT_OK) {
                Intent data = result.getData();
                if (data != null) {
                    AlarmSettings alarmSettings = (AlarmSettings) data.getSerializableExtra(AlarmSettingsActivity.ALARM_SETTINGS_ACCESS);
                    if (alarmSettings == null) return;

                    Time previousAlarmTime = (Time) data.getSerializableExtra(AlarmSettingsActivity.PREVIOUS_ALARM_TIME_ACCESS);
                    if (previousAlarmTime == null) return;

                    AlarmsHelper.settingAlarm(this, alarmSettings, previousAlarmTime);
                }
            }
        });
    }

    @Override
    public void onPause() {
        super.onPause();
        AlarmCommonViewHolderHelper.cancelAlarmTimersOfVisibleHolders(itemsLayoutManager, itemsRecyclerView);
    }

    @Override
    protected ChangeHandler getChangeHandler() {
        return new ChangeHandler(this, action -> {
            if (!action.equals(ChangeHandler.ChangeActionHelper.ALARMS_CHANGE_ACTION)) return;

            update(getItems());
        });
    }

    @Override
    protected int getShowingAbsenceOfItemsForegroundIconResource() {
        return R.drawable.absence_of_alarms_foreground;
    }

    @Override
    protected int getShowingAbsenceOfItemsBackgroundIconResource() {
        return R.drawable.absence_of_alarms_background;
    }

    @Override
    protected String getShowingAbsenceOfItemsText() {
        return getString(R.string.absence_of_alarms);
    }

    @Override
    protected AlarmRemovableAdapter getItemsAdapter() {
        return new AlarmRemovableAdapter(this, new SelectionAndClickListener<>() {
            // Show more information about alarm.
            @Override
            public void onClick(AlarmRemovableViewHolder alarmRemovableViewHolder, int position) {
                if (isTherePopup()) return;

                ArrayList<Alarm> items = getItemsWithChecking();
                if (items == null) return;

                AlarmRemovablePopupHelper.showAlarmRemovablePopup(AlarmRemovingActivity.this, alarmRemovableViewHolder.itemView, items,
                        position, settingExistingAlarm);
            }

            // Select or unselect alarm for removing.
            @Override
            public void onSelect(AlarmRemovableViewHolder viewHolder, int position) {
                selectOrUnselectItem(position, viewHolder.root, viewHolder.selectButton);
            }
        });
    }

    @Override
    protected ArrayList<Alarm> getItems() {
        return FileHelper.getAlarms(this);
    }

    @Override
    protected void saveItems(ArrayList<Alarm> items) {
        FileHelper.saveAlarms(this, items);
    }

    @Override
    protected boolean isItemSelectButtonDarkened() {
        return false;
    }

    @Override
    protected boolean isDimSelectorDarkened() {
        return true;
    }
}