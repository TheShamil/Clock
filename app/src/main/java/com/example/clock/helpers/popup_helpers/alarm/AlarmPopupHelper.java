package com.example.clock.helpers.popup_helpers.alarm;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;

import com.example.clock.R;
import com.example.clock.activities.PopupActivity;
import com.example.clock.helpers.view_holder_binding_helpers.alarm.AlarmViewHolderBindingHelper;
import com.example.clock.lists.view_holders.alarm.alarm.AlarmViewHolder;
import com.example.clock.others.others.time_objects.Alarm;

import java.util.ArrayList;

public class AlarmPopupHelper {
    public static void showAlarmPopup(PopupActivity popupActivity, View anchor, ArrayList<Alarm> alarms, int alarmPosition,
                                      ActivityResultLauncher<Intent> settingExistingAlarm) {
        Alarm alarm = alarms.get(alarmPosition);

        @SuppressLint("InflateParams") View popupView = LayoutInflater.from(popupActivity).inflate(R.layout.alarm_popup, null);

        AlarmViewHolder alarmPopupWindowHolder = new AlarmViewHolder(popupView);

        AlarmViewHolderBindingHelper.bindAlarmViewHolder(popupActivity, alarmPopupWindowHolder, alarm, alarmPosition);

        alarmPopupWindowHolder.itemView.findViewById(R.id.switch_compat).setEnabled(false);

        AlarmCommonPopupHelper.showAlarmCommonPopup(popupActivity, anchor, popupView, alarm, alarmPosition, alarmPopupWindowHolder,
                settingExistingAlarm);
    }
}