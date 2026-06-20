package com.example.clock.activities.items_activities.alarm_trash;

import android.os.Bundle;

import com.example.clock.lists.edge_effect_factories.BounceEdgeEffectFactory;
import com.example.clock.utilities.ChangeHandler;
import com.example.clock.R;
import com.example.clock.activities.items_activities.RemovingActivity;
import com.example.clock.lists.action_listeners.combinations.SelectionAndClickListener;
import com.example.clock.lists.adapters.alarm_trash.alarm_trash.AlarmTrashRemovableAdapter;
import com.example.clock.lists.view_holders.alarm_trash.AlarmTrashViewHolder;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.popup_helpers.alarm_trash.AlarmTrashPopupHelper;
import com.example.clock.others.others.time_objects.time_object_settings.AlarmSettings;

import java.util.ArrayList;

public class AlarmTrashRemovingActivity extends RemovingActivity<AlarmSettings, AlarmTrashRemovableAdapter> {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        itemsRecyclerView.setEdgeEffectFactory(new BounceEdgeEffectFactory());
    }

    @Override
    protected ChangeHandler getChangeHandler() {
        return new ChangeHandler(this, action -> {
            if (!action.equals(ChangeHandler.ChangeActionHelper.ALARM_TRASH_CHANGE_ACTION)) return;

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
        return getString(R.string.absence_of_alarms_in_trash);
    }

    @Override
    protected AlarmTrashRemovableAdapter getItemsAdapter() {
        return new AlarmTrashRemovableAdapter(this, new SelectionAndClickListener<>() {
            // Show more information about alarm in trash.
            @Override
            public void onClick(AlarmTrashViewHolder alarmTrashViewHolder, int position) {
                if (isTherePopup()) return;

                ArrayList<AlarmSettings> items = getItemsWithChecking();
                if (items == null) return;

                AlarmSettings item = items.get(position);

                AlarmTrashPopupHelper.showAlarmTrashPopup(AlarmTrashRemovingActivity.this, alarmTrashViewHolder.itemView, item,
                        item.isSelectedForRemoving);
            }

            // Select or unselect alarm in trash for removing.
            @Override
            public void onSelect(AlarmTrashViewHolder viewHolder, int position) {
                selectOrUnselectItem(position, viewHolder.root, viewHolder.selectButton);
            }
        });
    }

    @Override
    protected ArrayList<AlarmSettings> getItems() {
        return FileHelper.getAlarmTrash(this);
    }

    @Override
    protected void saveItems(ArrayList<AlarmSettings> items) {
        FileHelper.saveAlarmTrash(this, items);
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