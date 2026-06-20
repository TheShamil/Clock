package com.example.clock.helpers.popup_helpers.alarm;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;

import com.example.clock.R;
import com.example.clock.activities.PopupActivity;
import com.example.clock.helpers.view_holder_binding_helpers.alarm.AlarmRemovableViewHolderBindingHelper;
import com.example.clock.lists.view_holders.alarm.alarm.AlarmRemovableViewHolder;
import com.example.clock.others.others.time_objects.Alarm;

import java.util.ArrayList;

public class AlarmRemovablePopupHelper {
    public static void showAlarmRemovablePopup(PopupActivity popupActivity, View anchor, ArrayList<Alarm> alarms, int alarmPosition,
                                               ActivityResultLauncher<Intent> settingExistingAlarm) {
        Alarm alarm = alarms.get(alarmPosition);

        @SuppressLint("InflateParams") View popupView = LayoutInflater.from(popupActivity).inflate(R.layout.alarm_selectable_popup, null);

        AlarmRemovableViewHolder alarmRemovablePopupWindowHolder = new AlarmRemovableViewHolder(popupView);

        AlarmRemovableViewHolderBindingHelper.bindAlarmRemovableViewHolder(popupActivity, alarmRemovablePopupWindowHolder, alarm);

        AlarmCommonPopupHelper.showAlarmCommonPopup(popupActivity, anchor, popupView, alarm, alarmPosition, alarmRemovablePopupWindowHolder,
                settingExistingAlarm);
    }
}