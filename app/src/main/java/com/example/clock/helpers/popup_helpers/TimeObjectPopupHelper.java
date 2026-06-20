package com.example.clock.helpers.popup_helpers;

import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatImageView;

import com.example.clock.R;
import com.example.clock.activities.PopupActivity;
import com.example.clock.helpers.other_helpers.time_object_helpers.TimeObjectInfoHelper;
import com.example.clock.others.others.ringtones.Ringtone;

public class TimeObjectPopupHelper {
    public static void showTimeObjectInfoPopup(PopupActivity popupActivity, View anchor, View popupView,
                                               PopupWindow.OnDismissListener onDismissListener, Ringtone ringtone, boolean isVibration,
                                               Boolean isRemovingAfterTriggering) {
        ((TextView) popupView.findViewById(R.id.ringtone_info_text)).setText(TimeObjectInfoHelper.getRingtoneInString(popupActivity, ringtone));

        ((TextView) popupView.findViewById(R.id.is_vibration_info_text)).setText(TimeObjectInfoHelper.isVibrationInString(popupActivity,
                isVibration));
        if (isVibration) ((AppCompatImageView) popupView.findViewById(R.id.is_vibration_info_icon)).setImageResource(R.drawable.vibration);
        else ((AppCompatImageView) popupView.findViewById(R.id.is_vibration_info_icon)).setImageResource(R.drawable.vibration_off);

        if (isRemovingAfterTriggering == null) popupView.findViewById(R.id.is_removing_after_triggering_info_layout).setVisibility(View.GONE);
        else {
            ((TextView) popupView.findViewById(R.id.is_removing_after_triggering_info_text)).setText(
                    TimeObjectInfoHelper.isRemovingAfterTriggeringInString(popupActivity, isRemovingAfterTriggering)
            );
            if (isRemovingAfterTriggering)
                ((AppCompatImageView) popupView.findViewById(R.id.is_removing_after_triggering_info_icon)).setImageResource(R.drawable.removing);
            else ((AppCompatImageView) popupView.findViewById(R.id.is_removing_after_triggering_info_icon)).setImageResource(R.drawable.removing_off);
        }

        PopupWindow popup = new PopupWindow(popupView, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setAnimationStyle(R.style.PopupAnimation);
        popupActivity.setPopup(popup, onDismissListener);
        popupActivity.showPopupAtCenterOfView(popupView, anchor);
    }
}