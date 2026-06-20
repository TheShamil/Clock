package com.example.clock.helpers.notification_helpers.stub;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;

import com.example.clock.R;
import com.example.clock.helpers.notification_helpers.NotificationHelper;

public class StubNotificationHelper extends NotificationHelper {
    private static final String STUB_NOTIFICATION_CHANNEL_ID = "STUB_NOTIFICATION_CHANNEL";

    @RequiresApi(api = Build.VERSION_CODES.O)
    public static void createNotificationChannel(Context context, NotificationManager notificationManager) {
        createNotificationChannel(
                notificationManager,
                STUB_NOTIFICATION_CHANNEL_ID,
                context.getString(R.string.stub_notification_channel_description),
                NotificationManager.IMPORTANCE_LOW,
                null,
                null
        );
    }

    public static synchronized Notification updateNotification(Context context) {
        createAllNotificationChannels(context);

        return new NotificationCompat.Builder(context, STUB_NOTIFICATION_CHANNEL_ID).build();
    }
}