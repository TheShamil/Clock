package com.example.clock.services;

import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

import androidx.annotation.Nullable;

import com.example.clock.helpers.notification_helpers.stub.StubNotificationHelper;

public abstract class Service extends android.app.Service {
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    protected synchronized void startAndStopStubForeground() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForeground(getStubNotificationId(), StubNotificationHelper.updateNotification(this));
            stopForeground(true);
        }
        stopSelf();
    }

    protected abstract int getStubNotificationId();
}