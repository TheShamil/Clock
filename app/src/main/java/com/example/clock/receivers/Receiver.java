package com.example.clock.receivers;

import android.content.BroadcastReceiver;

public abstract class Receiver extends BroadcastReceiver {
    protected abstract boolean isActionFalse(String action);
}