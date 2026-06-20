package com.example.clock.helpers.popup_helpers.history;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;

import com.example.clock.R;
import com.example.clock.activities.PopupActivity;
import com.example.clock.helpers.view_holder_binding_helpers.history.HistoryViewHolderBindingHelper;
import com.example.clock.lists.view_holders.history.HistoryCommonViewHolder;
import com.example.clock.others.others.time_objects.history.HistoryObject;

public class HistoryPopupHelper {
    public static void showHistoryPopup(PopupActivity popupActivity, View anchor, HistoryObject historyObject) {
        @SuppressLint("InflateParams") View popupView = LayoutInflater.from(popupActivity).inflate(R.layout.history_object_popup, null);

        HistoryCommonViewHolder historyCommonPopupWindowHolder = new HistoryCommonViewHolder(popupView);

        HistoryViewHolderBindingHelper.bindHistoryViewHolder(historyCommonPopupWindowHolder, historyObject);

        HistoryCommonPopupHelper.showHistoryCommonPopup(popupActivity, anchor, popupView, historyObject, historyCommonPopupWindowHolder);
    }
}