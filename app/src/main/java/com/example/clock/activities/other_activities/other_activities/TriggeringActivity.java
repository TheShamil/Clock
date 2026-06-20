package com.example.clock.activities.other_activities.other_activities;

import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.clock.R;
import com.example.clock.others.others.Triggering;
import com.example.clock.others.others.time_objects.time_object_settings.HistoryObjectSettings;
import com.example.clock.services.services.TriggeringService;

public class TriggeringActivity extends AppCompatActivity {
    public static final String HISTORY_OBJECT_SETTINGS_ACCESS = "HISTORY_OBJECT_SETTINGS";

    public static boolean isNeedToFinish;
    private static TriggeringActivity instance;

    public static void finishActivityAndTask() {
        if (instance == null) isNeedToFinish = true;
        else {
            instance.finishAndRemoveTask();
            instance = null;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        showWhenLockedAndTurnScreenOn();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.triggering_activity);

        if (isNeedToFinish) {
            finishAndRemoveTask();
            return;
        }

        Intent intent = getIntent();
        if (intent == null) {
            finishAndRemoveTask();
            return;
        }

        HistoryObjectSettings historyObjectSettings = (HistoryObjectSettings) intent.getSerializableExtra(HISTORY_OBJECT_SETTINGS_ACCESS);
        if (historyObjectSettings == null) {
            finishAndRemoveTask();
            return;
        }

        ((TextView) findViewById(R.id.triggering_time_text)).setText(historyObjectSettings.historyObjectType.getTimeInString(
                this, DateFormat.is24HourFormat(this), historyObjectSettings.time)
        );
        findViewById(R.id.stop_button).setOnClickListener(v -> TriggeringService.stop(this, Triggering.STOPPED));
        if (historyObjectSettings.historyObjectType.isDelayable())
            findViewById(R.id.delay_button).setOnClickListener(v -> TriggeringService.stop(this, Triggering.DELAYED));
        else findViewById(R.id.delay_button).setVisibility(View.GONE);

        instance = this;
    }

    private void showWhenLockedAndTurnScreenOn() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
            ((KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE)).requestDismissKeyguard(this, null);
        } else getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
                | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_ALLOW_LOCK_WHILE_SCREEN_ON);
    }

    public static class RequestCodeHelper {
        public static final int ALARM_TRIGGERING_NOTIFICATION_HELPER_REQUEST_CODE = 0,
                TIMER_TRIGGERING_NOTIFICATION_HELPER_REQUEST_CODE = 1;
    }
}