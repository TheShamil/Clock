package com.example.clock.activities.items_activities.alarm_trash;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.example.clock.R;
import com.example.clock.activities.items_activities.RestoringActivity;
import com.example.clock.helpers.animation_helpers.ViewAnimationHelper;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.popup_helpers.alarm_trash.AlarmTrashPopupHelper;
import com.example.clock.lists.action_listeners.combinations.SelectionAndLongClickAndClickListener;
import com.example.clock.lists.adapters.alarm_trash.alarm_trash.AlarmTrashAdapter;
import com.example.clock.lists.edge_effect_factories.BounceEdgeEffectFactory;
import com.example.clock.lists.view_holders.alarm_trash.AlarmTrashViewHolder;
import com.example.clock.others.others.time_objects.Alarm;
import com.example.clock.others.others.time_objects.time_object_settings.AlarmSettings;
import com.example.clock.utilities.ChangeHandler;

import java.util.ArrayList;

public class AlarmTrashActivity extends RestoringActivity<AlarmSettings, AlarmTrashAdapter> {
    public static final String RESTORED_ALARMS_ACCESS = "RESTORED_ALARMS";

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
    protected String getActivityTitle() {
        return getString(R.string.trash);
    }

    @Override
    protected AlarmTrashAdapter getItemsAdapter() {
        return new AlarmTrashAdapter(this, new SelectionAndLongClickAndClickListener<>() {
            // Show more information about alarm in trash.
            @Override
            public void onClick(AlarmTrashViewHolder alarmTrashViewHolder, int position) {
                if (isTherePopup()) return;

                ArrayList<AlarmSettings> items = getItemsWithChecking();
                if (items == null) return;

                AlarmSettings item = items.get(position);

                AlarmTrashPopupHelper.showAlarmTrashPopup(AlarmTrashActivity.this, alarmTrashViewHolder.itemView, item,
                        item.isSelectedForRestoring);
            }

            // Launch alarm trash removing activity.
            @Override
            public void onLongClick(int position) {
                launchRemovingActivity(position, AlarmTrashRemovingActivity.class);
            }

            // Select or unselect alarm in trash for restoring.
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
    protected View.OnClickListener getActionButtonClickListener() {
        return v -> {
            ViewAnimationHelper.animateBounceClick(this, v);

            ArrayList<AlarmSettings> items = getItemsWithChecking();
            if (items == null) return;

            ArrayList<AlarmSettings> restoredItems = new ArrayList<>();
            for (int i = 0; i < items.size(); i++) {
                AlarmSettings item = items.get(i);
                if (item.isSelectedForRestoring) {
                    restoredItems.add(item);
                    items.remove(i);
                    i--;
                }
            }

            if (restoredItems.size() > 0) {
                ArrayList<Alarm> alarms = FileHelper.getAlarms(this);

                if (alarms != null && alarms.size() + restoredItems.size() > 99)
                    Toast.makeText(this, getString(R.string.alarm_limit_was_reached), Toast.LENGTH_SHORT).show();
                else {
                    saveItems(items);
                    setResult(RESULT_OK, new Intent().putExtra(RESTORED_ALARMS_ACCESS, restoredItems));
                    finish();
                }
            } else Toast.makeText(this, getString(R.string.select_object_to_restore), Toast.LENGTH_SHORT).show();
        };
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