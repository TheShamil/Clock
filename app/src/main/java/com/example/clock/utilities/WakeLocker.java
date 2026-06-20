package com.example.clock.utilities;

import android.content.Context;
import android.os.PowerManager;

public class WakeLocker {
    private static final String WAKE_LOCK_TAG = "Watch:wakeLock";

    private PowerManager.WakeLock wakeLock;

    @SuppressWarnings("WakelockTimeout")
    public void acquire(Context context) {
        if (wakeLock == null)
            wakeLock = ((PowerManager) context.getSystemService(Context.POWER_SERVICE)).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, WAKE_LOCK_TAG);
        if (!wakeLock.isHeld()) wakeLock.acquire();
    }

    public void release() {
        if (wakeLock != null) {
            if (wakeLock.isHeld()) wakeLock.release();
            wakeLock = null;
        }
    }
}