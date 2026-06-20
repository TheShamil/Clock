package com.example.clock.activities.items_activities.history;

import com.example.clock.R;
import com.example.clock.activities.items_activities.LaunchingRemovingItemsActivity;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.popup_helpers.history.HistoryPopupHelper;
import com.example.clock.lists.action_listeners.combinations.LongClickAndClickListener;
import com.example.clock.lists.adapters.history.history.HistoryAdapter;
import com.example.clock.lists.view_holders.history.HistoryCommonViewHolder;
import com.example.clock.others.others.time_objects.history.HistoryObject;
import com.example.clock.utilities.ChangeHandler;

import java.util.ArrayList;

public class HistoryActivity extends LaunchingRemovingItemsActivity<HistoryObject, HistoryAdapter> {
    @Override
    protected ChangeHandler getChangeHandler() {
        return new ChangeHandler(this, action -> {
            if (!action.equals(ChangeHandler.ChangeActionHelper.HISTORY_CHANGE_ACTION)) return;

            update(getItems());
        });
    }

    @Override
    protected int getShowingAbsenceOfItemsForegroundIconResource() {
        return R.drawable.absence_of_history_foreground;
    }

    @Override
    protected int getShowingAbsenceOfItemsBackgroundIconResource() {
        return R.drawable.absence_of_history_background;
    }

    @Override
    protected String getShowingAbsenceOfItemsText() {
        return getString(R.string.absence_of_history);
    }

    @Override
    protected String getActivityTitle() {
        return getString(R.string.history);
    }

    @Override
    protected HistoryAdapter getItemsAdapter() {
        return new HistoryAdapter(this, new LongClickAndClickListener<>() {
            // Show more information about history utility.
            @Override
            public void onClick(HistoryCommonViewHolder historyCommonViewHolder, int position) {
                if (isTherePopup()) return;

                ArrayList<HistoryObject> items = getItemsWithChecking();
                if (items == null) return;

                HistoryPopupHelper.showHistoryPopup(HistoryActivity.this, historyCommonViewHolder.itemView, items.get(position));
            }

            // Launch history removing activity.
            @Override
            public void onLongClick(int position) {
                launchRemovingActivity(position, HistoryRemovingActivity.class);
            }
        });
    }

    @Override
    protected ArrayList<HistoryObject> getItems() {
        return FileHelper.getHistory(this);
    }

    @Override
    protected void saveItems(ArrayList<HistoryObject> items) {
        FileHelper.saveHistory(this, items);
    }
}