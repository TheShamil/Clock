package com.example.clock.helpers.view_holder_binding_helpers.history;

import android.content.Context;

import com.example.clock.helpers.view_holder_binding_helpers.SelectableViewHolderBindingHelper;
import com.example.clock.lists.view_holders.history.HistoryRemovableViewHolder;
import com.example.clock.others.others.time_objects.history.HistoryObject;

public class HistoryRemovableViewHolderBindingHelper {
    public static void bindHistoryRemovableViewHolder(Context context, HistoryRemovableViewHolder historyRemovableViewHolder,
                                                      HistoryObject historyObject, boolean isItemSelectButtonDarkened,
                                                      boolean isDimSelectorDarkened) {
        SelectableViewHolderBindingHelper.bindSelectableViewHolder(context, historyObject.isSelectedForRemoving, historyRemovableViewHolder.root,
                historyRemovableViewHolder.isVibrationIconOrSelectButton, isItemSelectButtonDarkened, isDimSelectorDarkened);
    }
}