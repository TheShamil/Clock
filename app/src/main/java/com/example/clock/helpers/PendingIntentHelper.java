package com.example.clock.helpers;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.annotation.RequiresApi;

import java.io.Serializable;
import java.util.Map;

public class PendingIntentHelper {
    public static PendingIntent getActivity(Context context, int requestCode, Class<?> cls, String action, int pendingIntentFlags,
                                            Map<String, Serializable> extras) {
        return PendingIntent.getActivity(
                context,
                requestCode,
                getIntent(context, cls, action, extras),
                pendingIntentFlags | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? PendingIntent.FLAG_IMMUTABLE : 0)
        );
    }

    public static PendingIntent getBroadcastReceiver(Context context, int requestCode, Class<?> cls, String action,
                                                     Map<String, Serializable> extras) {
        return getBroadcastReceiver(context, requestCode, cls, action, 0, extras);
    }

    public static PendingIntent getAndUpdateBroadcastReceiver(Context context, int requestCode, Class<?> cls, String action,
                                                              Map<String, Serializable> extras) {
        return getBroadcastReceiver(context, requestCode, cls, action, PendingIntent.FLAG_UPDATE_CURRENT, extras);
    }

    public static PendingIntent getExistingBroadcastReceiver(Context context, int requestCode, Class<?> cls, String action) {
        return getBroadcastReceiver(context, requestCode, cls, action, PendingIntent.FLAG_NO_CREATE, null);
    }

    private static PendingIntent getBroadcastReceiver(Context context, int requestCode, Class<?> cls, String action, int pendingIntentFlags,
                                                      Map<String, Serializable> extras) {
        return PendingIntent.getBroadcast(
                context,
                requestCode,
                getIntent(context, cls, action, extras),
                pendingIntentFlags | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? PendingIntent.FLAG_IMMUTABLE : 0)
        );
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public static PendingIntent getForegroundService(Context context, int requestCode, Class<?> cls, String action,
                                                     Map<String, Serializable> extras) {
        return PendingIntent.getForegroundService(
                context,
                requestCode,
                getIntent(context, cls, action, extras),
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? PendingIntent.FLAG_IMMUTABLE : 0
        );
    }

    private static Intent getIntent(Context context, Class<?> cls, String action, Map<String, Serializable> extras) {
        Intent intent = new Intent(context, cls);
        if (action != null) intent.setAction(action);
        if (extras != null) for (String extraName : extras.keySet()) intent.putExtra(extraName, extras.get(extraName));

        return intent;
    }
}