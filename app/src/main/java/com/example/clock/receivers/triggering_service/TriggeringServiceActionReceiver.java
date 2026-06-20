package com.example.clock.receivers.triggering_service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.clock.others.others.Triggering;
import com.example.clock.services.services.TriggeringService;

public class TriggeringServiceActionReceiver extends BroadcastReceiver {
    public static final String STOP_TRIGGERING_ACTION = "STOP_TRIGGERING_ACTION", DELAY_TRIGGERING_ACTION = "DELAY_TRIGGERING_ACTION";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction().equals(STOP_TRIGGERING_ACTION)) TriggeringService.stop(context, Triggering.STOPPED);
        else if (intent.getAction().equals(DELAY_TRIGGERING_ACTION)) TriggeringService.stop(context, Triggering.DELAYED);
    }
}