package com.example.clock.helpers.popup_helpers.alarm;

import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.widget.AppCompatButton;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.example.clock.R;
import com.example.clock.activities.PopupActivity;
import com.example.clock.activities.other_activities.other_activities.AlarmSettingsActivity;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.notification_helpers.alarm.DelayedAlarmInfoNotificationHelper;
import com.example.clock.helpers.notification_helpers.alarm.NextAlarmInfoNotificationHelper;
import com.example.clock.helpers.notification_helpers.alarm.StartedAlarmsInfoNotificationHelper;
import com.example.clock.helpers.other_helpers.time_object_helpers.TimeObjectInfoHelper;
import com.example.clock.helpers.other_helpers.time_object_helpers.time_object_helpers.AlarmsHelper;
import com.example.clock.helpers.popup_helpers.TimeObjectPopupHelper;
import com.example.clock.helpers.view_holder_binding_helpers.alarm.AlarmCommonViewHolderBindingHelper;
import com.example.clock.lists.view_holders.alarm.AlarmCommonViewHolder;
import com.example.clock.others.others.time_objects.Alarm;
import com.example.clock.utilities.ChangeHandler;

import java.util.ArrayList;
import java.util.List;

public class AlarmCommonPopupHelper {
    protected static void showAlarmCommonPopup(PopupActivity popupActivity, View anchor, View popupView, Alarm alarm, int alarmPosition,
                                               AlarmCommonViewHolder alarmCommonPopupWindowHolder,
                                               ActivityResultLauncher<Intent> settingExistingAlarm) {
        AlarmCommonViewHolderBindingHelper.bindAlarmCommonViewHolder(popupActivity, alarmCommonPopupWindowHolder, alarm, alarmPosition);

        if (alarm.delayedAlarm.isStarted(popupActivity, alarmPosition)) {
            ConstraintLayout delayedAlarmInfoLayout = popupView.findViewById(R.id.delayed_alarm_info_layout);
            delayedAlarmInfoLayout.setVisibility(View.VISIBLE);
            ((TextView) popupView.findViewById(R.id.delayed_alarm_info_text)).setText(TimeObjectInfoHelper.getDelayTimeInString(popupActivity,
                    alarm.delayedAlarm.time));
            popupView.findViewById(R.id.delayed_alarm_turning_off_button).setOnClickListener(v -> {
                ArrayList<Alarm> alarms = FileHelper.getAlarms(popupActivity);
                if (alarms != null)
                    for (int i = 0; i < alarms.size(); i++) {
                        Alarm alarm1 = alarms.get(i);
                        if (alarm.alarmSettings.time.equals(alarm1.alarmSettings.time)) if (alarm1.delayedAlarm.isStarted(popupActivity, i)) {
                            if (alarm1.alarmSettings.isRemovingAfterTriggering) {
                                AlarmsHelper.removeAlarmAndSaveItInTrash(popupActivity, alarms, alarm1, alarmPosition);
                                StartedAlarmsInfoNotificationHelper.updateNotification(popupActivity, alarms, 0);
                            } else {
                                alarm1.delayedAlarm.createAndCancel(popupActivity, alarmPosition);
                                DelayedAlarmInfoNotificationHelper.updateNotification(popupActivity, null, alarmPosition);
                                alarm1.delayedAlarm.annulDelayedAlarmData();
                            }

                            NextAlarmInfoNotificationHelper.scheduleNotification(popupActivity, alarms);
                            FileHelper.saveAlarms(popupActivity, alarms);
                            ChangeHandler.sendChangeActions(List.of(ChangeHandler.ChangeActionHelper.ALARMS_CHANGE_ACTION));
                        }
                    }
                alarmCommonPopupWindowHolder.delayedAlarmIcon.setVisibility(View.GONE);
                delayedAlarmInfoLayout.setVisibility(View.GONE);
            });
        }

        AppCompatButton settingButton = popupView.findViewById(R.id.setting_button);
        settingButton.setVisibility(View.VISIBLE);
        settingButton.setOnClickListener(v -> settingExistingAlarm.launch(
                new Intent(popupActivity, AlarmSettingsActivity.class).putExtra(AlarmSettingsActivity.ALARM_SETTINGS_ACCESS, alarm.alarmSettings)
        ));

        TimeObjectPopupHelper.showTimeObjectInfoPopup(popupActivity, anchor, popupView, alarmCommonPopupWindowHolder::cancelAlarmTimer,
                alarm.alarmSettings.ringtone, alarm.alarmSettings.isVibration, alarm.alarmSettings.isRemovingAfterTriggering);
    }
}