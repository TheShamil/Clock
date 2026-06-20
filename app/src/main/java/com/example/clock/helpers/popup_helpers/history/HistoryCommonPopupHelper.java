package com.example.clock.helpers.popup_helpers.history;

import android.view.View;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatImageView;

import com.example.clock.R;
import com.example.clock.activities.PopupActivity;
import com.example.clock.helpers.other_helpers.time_object_helpers.TimeObjectInfoHelper;
import com.example.clock.helpers.popup_helpers.TimeObjectPopupHelper;
import com.example.clock.helpers.view_holder_binding_helpers.history.HistoryCommonViewHolderBindingHelper;
import com.example.clock.lists.view_holders.history.HistoryCommonViewHolder;
import com.example.clock.others.others.time_objects.history.HistoryObject;

public class HistoryCommonPopupHelper {
    protected static void showHistoryCommonPopup(PopupActivity popupActivity, View anchor, View popupView, HistoryObject historyObject,
                                                 HistoryCommonViewHolder historyCommonPopupWindowHolder) {
        HistoryCommonViewHolderBindingHelper.bindHistoryCommonViewHolder(popupActivity, historyCommonPopupWindowHolder, historyObject);

        ((TextView) popupView.findViewById(R.id.triggering_time_object_info_text)).setText(TimeObjectInfoHelper.getTriggeringTimeObjectInString(
                popupActivity, historyObject.historyObjectSettings.historyObjectType
        ));
        ((AppCompatImageView) popupView.findViewById(R.id.triggering_time_object_info_icon)).setImageResource(
                historyObject.historyObjectSettings.historyObjectType.getIconResource()
        );

        ((TextView) popupView.findViewById(R.id.is_triggering_missed_info_text)).setText(TimeObjectInfoHelper.isTriggeringMissedInString(
                popupActivity, historyObject.isTriggeringMissed
        ));
        if (historyObject.isTriggeringMissed)
            ((AppCompatImageView) popupView.findViewById(R.id.is_triggering_missed_info_icon)).setImageResource(R.drawable.arrow_missed);
        else ((AppCompatImageView) popupView.findViewById(R.id.is_triggering_missed_info_icon)).setImageResource(R.drawable.arrow_received);

        ((TextView) popupView.findViewById(R.id.time_info_text)).setText(TimeObjectInfoHelper.getTimeInString(popupActivity,
                historyObject.historyObjectSettings.time, historyObject.historyObjectSettings.historyObjectType));

        ((TextView) popupView.findViewById(R.id.triggering_duration_info_text)).setText(TimeObjectInfoHelper.getTriggeringDurationInString(
                popupActivity, historyObject.triggeringDuration
        ));

        if (historyObject.historyObjectSettings.repeat == null) popupView.findViewById(R.id.repeat_info_layout).setVisibility(View.GONE);
        else ((TextView) popupView.findViewById(R.id.repeat_info_text)).setText(TimeObjectInfoHelper.getRepeatInString(popupActivity,
                historyObject.historyObjectSettings.repeat));

        if (historyObject.historyObjectSettings.description == null || historyObject.historyObjectSettings.description.isEmpty())
            popupView.findViewById(R.id.description_info_layout).setVisibility(View.GONE);
        else ((TextView) popupView.findViewById(R.id.description_info_text)).setText(TimeObjectInfoHelper.getDescriptionInString(popupActivity,
                historyObject.historyObjectSettings.description));

        if (historyObject.delayTime == null) popupView.findViewById(R.id.delay_time_info_layout).setVisibility(View.GONE);
        else ((TextView) popupView.findViewById(R.id.delay_time_info_text)).setText(TimeObjectInfoHelper.getDelayTimeInString(popupActivity,
                historyObject.delayTime));

        TimeObjectPopupHelper.showTimeObjectInfoPopup(popupActivity, anchor, popupView, () -> {
                }, historyObject.historyObjectSettings.ringtone, historyObject.historyObjectSettings.isVibration,
                historyObject.historyObjectSettings.isRemovingAfterTriggering);
    }
}