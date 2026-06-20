package com.example.clock.activities.items_activities.history;

import com.example.clock.R;
import com.example.clock.activities.items_activities.RemovingActivity;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.popup_helpers.history.HistoryRemovablePopupHelper;
import com.example.clock.lists.action_listeners.combinations.SelectionAndClickListener;
import com.example.clock.lists.adapters.history.history.HistoryRemovableAdapter;
import com.example.clock.lists.view_holders.history.HistoryRemovableViewHolder;
import com.example.clock.others.others.time_objects.history.HistoryObject;
import com.example.clock.utilities.ChangeHandler;

import java.util.ArrayList;

public class HistoryRemovingActivity extends RemovingActivity<HistoryObject, HistoryRemovableAdapter> {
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
    protected HistoryRemovableAdapter getItemsAdapter() {
        return new HistoryRemovableAdapter(this, new SelectionAndClickListener<>() {
            // Show more information about history utility.
            @Override
            public void onClick(HistoryRemovableViewHolder historyRemovableViewHolder, int position) {
                if (isTherePopup()) return;

                ArrayList<HistoryObject> items = getItemsWithChecking();
                if (items == null) return;

                HistoryRemovablePopupHelper.showHistoryRemovablePopup(HistoryRemovingActivity.this, historyRemovableViewHolder.itemView,
                        items.get(position));
            }

            // Select or unselect history utility for removing.
            @Override
            public void onSelect(HistoryRemovableViewHolder viewHolder, int position) {
                selectOrUnselectItem(position, viewHolder.root, viewHolder.isVibrationIconOrSelectButton);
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

    @Override
    protected boolean isItemSelectButtonDarkened() {
        return true;
    }

    @Override
    protected boolean isDimSelectorDarkened() {
        return false;
    }
}