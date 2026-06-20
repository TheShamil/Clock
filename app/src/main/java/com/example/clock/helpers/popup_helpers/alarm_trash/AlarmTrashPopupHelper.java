package com.example.clock.helpers.popup_helpers.alarm_trash;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;

import com.example.clock.R;
import com.example.clock.activities.PopupActivity;
import com.example.clock.helpers.popup_helpers.TimeObjectPopupHelper;
import com.example.clock.helpers.view_holder_binding_helpers.alarm_trash.AlarmTrashViewHolderBindingHelper;
import com.example.clock.lists.view_holders.alarm_trash.AlarmTrashViewHolder;
import com.example.clock.others.others.time_objects.time_object_settings.AlarmSettings;

public class AlarmTrashPopupHelper {
    public static void showAlarmTrashPopup(PopupActivity popupActivity, View anchor, AlarmSettings alarmSettings, boolean isSelected) {
        @SuppressLint("InflateParams") View popupView = LayoutInflater.from(popupActivity).inflate(R.layout.alarm_selectable_popup, null);

        AlarmTrashViewHolder alarmTrashPopupWindowHolder = new AlarmTrashViewHolder(popupView);

        AlarmTrashViewHolderBindingHelper.bindAlarmTrashViewHolder(popupActivity, alarmTrashPopupWindowHolder, alarmSettings, isSelected);

        TimeObjectPopupHelper.showTimeObjectInfoPopup(popupActivity, anchor, popupView, () -> {
        }, alarmSettings.ringtone, alarmSettings.isVibration, alarmSettings.isRemovingAfterTriggering);
    }
}