package com.example.clock.helpers.popup_helpers.history;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;

import com.example.clock.R;
import com.example.clock.activities.PopupActivity;
import com.example.clock.helpers.view_holder_binding_helpers.history.HistoryRemovableViewHolderBindingHelper;
import com.example.clock.lists.view_holders.history.HistoryRemovableViewHolder;
import com.example.clock.others.others.time_objects.history.HistoryObject;

public class HistoryRemovablePopupHelper {
    public static void showHistoryRemovablePopup(PopupActivity popupActivity, View anchor, HistoryObject historyObject) {
        @SuppressLint("InflateParams") View popupView = LayoutInflater.from(popupActivity).inflate(R.layout.history_object_popup, null);

        HistoryRemovableViewHolder historyRemovableViewHolder = new HistoryRemovableViewHolder(popupView);

        HistoryRemovableViewHolderBindingHelper.bindHistoryRemovableViewHolder(popupActivity, historyRemovableViewHolder, historyObject,
                false, true);

        HistoryCommonPopupHelper.showHistoryCommonPopup(popupActivity, anchor, popupView, historyObject, historyRemovableViewHolder);
    }
}