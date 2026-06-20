package com.example.clock.activities.other_activities.other_activities;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clock.R;
import com.example.clock.activities.other_activities.MediaActivity;
import com.example.clock.helpers.permission_helpers.AutoStartHelper;
import com.example.clock.helpers.StringHelper;
import com.example.clock.helpers.file_helpers.FileCheckHelper;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.file_helpers.PathHelper;
import com.example.clock.helpers.notification_helpers.alarm.NextAlarmInfoNotificationHelper;
import com.example.clock.helpers.notification_helpers.alarm.StartedAlarmsInfoNotificationHelper;
import com.example.clock.helpers.permission_helpers.DisplayOnLockScreenHelper;
import com.example.clock.helpers.view_helpers.SeekBarHelper;
import com.example.clock.lists.adapters.settings.SettingsAdapter;
import com.example.clock.lists.view_holders.settings.SettingsViewHolder;
import com.example.clock.lists.view_holders.settings.settings.SettingsButtonViewHolder;
import com.example.clock.lists.views.View;
import com.example.clock.lists.views.settings.settings.SettingsButtonView;
import com.example.clock.lists.views.settings.settings.SettingsDividerView;
import com.example.clock.lists.views.settings.settings.SettingsGroupView;
import com.example.clock.lists.views.settings.settings.SettingsSwitchView;
import com.example.clock.others.State;
import com.example.clock.others.others.Time;
import com.example.clock.others.others.default_settings.DefaultAlarmSettings;
import com.example.clock.others.others.default_settings.DefaultMainSettings;
import com.example.clock.others.others.default_settings.DefaultTimerSettings;
import com.example.clock.others.others.ringtones.Ringtone;
import com.example.clock.others.others.ringtones.ringtones.CustomRingtone;
import com.example.clock.others.others.ringtones.ringtones.DreamsRingtone;
import com.example.clock.others.others.ringtones.ringtones.NatureRingtone;
import com.example.clock.others.others.ringtones.ringtones.SeaRingtone;
import com.example.clock.others.others.ringtones.ringtones.TimerRingtone;
import com.example.clock.others.others.ringtones.ringtones.WeatherRingtone;
import com.example.clock.others.others.repeats.DayOfWeek;
import com.example.clock.others.others.repeats.Repeat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class SettingsActivity extends MediaActivity {
    private static final int READ_EXTERNAL_STORAGE_PERMISSION_CODE_FOR_CHOOSING_ALARM_RINGTONE = 0,
            READ_EXTERNAL_STORAGE_PERMISSION_CODE_FOR_CHOOSING_TIMER_RINGTONE = 1;

    private DefaultMainSettings defaultMainSettings;
    private DefaultAlarmSettings defaultAlarmSettings;
    private DefaultTimerSettings defaultTimerSettings;

    private ActivityResultLauncher<Intent> choosingAlarmRingtone, choosingTimerRingtone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.items_activity);

        initializeFields();

        setTitleTextView();

        setOnBackButtonClickListener();

        setSettingsRecyclerView();

        registerChoosingAlarmRingtoneLauncher();
        registerChoosingTimerRingtoneLauncher();
    }

    private void initializeFields() {
        defaultMainSettings = FileHelper.getDefaultMainSettings(this);
        defaultAlarmSettings = FileHelper.getDefaultAlarmSettings(this);
        defaultTimerSettings = FileHelper.getDefaultTimerSettings(this);
    }

    private void setTitleTextView() {
        ((TextView) findViewById(R.id.title_text)).setText(getString(R.string.settings));
    }

    private void setOnBackButtonClickListener() {
        findViewById(R.id.back_button).setOnClickListener(v -> finish());
    }

    private void setSettingsRecyclerView() {
        ArrayList<View<? extends SettingsViewHolder>> views = new ArrayList<>();

        if (AutoStartHelper.areThereAutoStartSettingsOnDevice(this))
            views.add(new SettingsButtonView(
                    getString(R.string.autostart),
                    "",
                    getString(R.string.permit),
                    (settingsViewWithButton, settingsViewHolderWithButton) -> createAutostartPermissionDialog()
            ));
        if (DisplayOnLockScreenHelper.isDisplayOnLockScreenPermissionEnable(this) != null)
            views.add(new SettingsButtonView(
                    getString(R.string.display_on_lock_screen_permission),
                    "",
                    getString(R.string.permit),
                    (settingsViewWithButton, settingsViewHolderWithButton) -> createDisplayOnLockScreenPermissionDialog()
            ));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            views.add(new SettingsButtonView(
                    getString(R.string.battery_optimization),
                    "",
                    getString(R.string.turn_off),
                    (settingsViewWithButton, settingsViewHolderWithButton) -> createIgnoringBatteryOptimizationDialog()
            ));
        if (!views.isEmpty()) {
            views.add(0, new SettingsGroupView(getString(R.string.permissions)));
            views.add(new SettingsDividerView());
        }

        views.addAll(List.of(
                new SettingsGroupView(getString(R.string.main_settings)),
                new SettingsSwitchView(
                        getString(R.string.alarm_trash),
                        getString(R.string.is_saving_alarms_in_trash_description),
                        defaultMainSettings.isSavingAlarmTrash,
                        () -> {
                            defaultMainSettings.isSavingAlarmTrash = !defaultMainSettings.isSavingAlarmTrash;
                            FileHelper.saveDefaultMainSettings(this, defaultMainSettings);
                            return defaultMainSettings.isSavingAlarmTrash;
                        }
                ),
                new SettingsSwitchView(
                        getString(R.string.history),
                        getString(R.string.is_saving_history_description),
                        defaultMainSettings.isSavingHistory,
                        () -> {
                            defaultMainSettings.isSavingHistory = !defaultMainSettings.isSavingHistory;
                            FileHelper.saveDefaultMainSettings(this, defaultMainSettings);
                            return defaultMainSettings.isSavingHistory;
                        }
                ),
                new SettingsButtonView(
                        getString(R.string.volume),
                        getString(R.string.volume_description),
                        "",
                        (settingsViewWithButton, settingsViewHolderWithButton) -> createVolumeChoiceDialog()
                ),
                new SettingsDividerView(), new SettingsGroupView(getString(R.string.main_alarm_settings)),
                new SettingsSwitchView(
                        getString(R.string.is_started_alarms_notification),
                        "",
                        defaultAlarmSettings.isStartedAlarmsInfoNotification,
                        () -> {
                            defaultAlarmSettings.isStartedAlarmsInfoNotification = !defaultAlarmSettings.isStartedAlarmsInfoNotification;

                            if (!defaultAlarmSettings.isStartedAlarmsInfoNotification)
                                StartedAlarmsInfoNotificationHelper.updateNotification(this, null, -1);

                            FileHelper.saveDefaultAlarmSettings(this, defaultAlarmSettings);

                            if (defaultAlarmSettings.isStartedAlarmsInfoNotification)
                                StartedAlarmsInfoNotificationHelper.updateNotification(this, FileHelper.getAlarms(this), 0);

                            return defaultAlarmSettings.isStartedAlarmsInfoNotification;
                        }
                ),

                new SettingsButtonView(
                        getString(R.string.triggering_auto_stop_time),
                        getString(R.string.alarm_triggering_auto_stop_time_description),
                        defaultAlarmSettings.triggeringAutoStopTime.getTimeInString9(this),
                        this::createAlarmTriggeringAutoStopTimeChoiceDialog
                ),
                new SettingsButtonView(
                        getString(R.string.volume_increase_duration),
                        getString(R.string.alarm_volume_increase_duration_description),
                        defaultAlarmSettings.volumeIncreaseDuration.getTimeInString9(this),
                        this::createAlarmVolumeIncreaseDurationChoiceDialog
                ),
                new SettingsButtonView(
                        getString(R.string.next_alarm_info_notification),
                        getString(R.string.next_alarm_info_notification_description),
                        defaultAlarmSettings.nextAlarmNotificationTime.getTimeInString9(this),
                        this::createNextAlarmNotificationTimeChoiceDialog
                ),
                new SettingsButtonView(
                        getString(R.string.interval_between_triggering_repeats),
                        "",
                        defaultAlarmSettings.intervalBetweenDelaysAndRepeats.getTimeInString7(this),
                        this::createIntervalBetweenTriggeringRepeatsChoiceDialog
                ),
                new SettingsButtonView(
                        getString(R.string.number_of_triggering_repeats),
                        "",
                        StringHelper.getIntegerInString(defaultAlarmSettings.maxNumberOfRepeats),
                        this::createNumberOfTriggeringRepeatsChoiceDialog
                ),
                new SettingsDividerView(), new SettingsGroupView(getString(R.string.default_alarm_settings)),
                new SettingsButtonView(
                        getString(R.string.ringtone),
                        "",
                        defaultAlarmSettings.alarmSettings.ringtone.getInString(this),
                        this::createAlarmRingtoneChoiceDialog
                ),
                new SettingsButtonView(
                        getString(R.string.repeat),
                        "",
                        defaultAlarmSettings.alarmSettings.repeat.getInString(this),
                        this::createAlarmRepeatChoiceDialog
                ),
                new SettingsSwitchView(
                        getString(R.string.is_vibration),
                        "",
                        defaultAlarmSettings.alarmSettings.isVibration,
                        () -> {
                            defaultAlarmSettings.alarmSettings.isVibration = !defaultAlarmSettings.alarmSettings.isVibration;
                            FileHelper.saveDefaultAlarmSettings(this, defaultAlarmSettings);
                            return defaultAlarmSettings.alarmSettings.isVibration;
                        }
                ),
                new SettingsSwitchView(
                        getString(R.string.is_removing_after_triggering),
                        "",
                        defaultAlarmSettings.alarmSettings.isRemovingAfterTriggering,
                        () -> {
                            defaultAlarmSettings.alarmSettings.isRemovingAfterTriggering =
                                    !defaultAlarmSettings.alarmSettings.isRemovingAfterTriggering;
                            FileHelper.saveDefaultAlarmSettings(this, defaultAlarmSettings);
                            return defaultAlarmSettings.alarmSettings.isRemovingAfterTriggering;
                        }
                ),
                new SettingsDividerView(), new SettingsGroupView(getString(R.string.main_timer_settings)),
                new SettingsButtonView(
                        getString(R.string.triggering_auto_stop_time),
                        getString(R.string.timer_triggering_auto_stop_time_description),
                        defaultTimerSettings.triggeringAutoStopTime.getTimeInString9(this),
                        this::createTimerTriggeringAutoStopTimeChoiceDialog
                ),
                new SettingsButtonView(
                        getString(R.string.volume_increase_duration),
                        getString(R.string.timer_volume_increase_duration_description),
                        defaultTimerSettings.volumeIncreaseDuration.getTimeInString9(this),
                        this::createTimerVolumeIncreaseDurationChoiceDialog
                ),
                new SettingsButtonView(
                        getString(R.string.ringtone),
                        "",
                        defaultTimerSettings.timerSettings.ringtone.getInString(this),
                        this::createTimerRingtoneChoiceDialog
                ),
                new SettingsSwitchView(
                        getString(R.string.is_vibration),
                        "",
                        defaultTimerSettings.timerSettings.isVibration,
                        () -> {
                            defaultTimerSettings.timerSettings.isVibration = !defaultTimerSettings.timerSettings.isVibration;
                            FileHelper.saveDefaultTimerSettings(this, defaultTimerSettings);
                            return defaultTimerSettings.timerSettings.isVibration;
                        }
                )
        ));

        ((RecyclerView) findViewById(R.id.items_recycler_view)).setAdapter(new SettingsAdapter(this, views));
    }

    private void createAutostartPermissionDialog() {
        if (isThereDialog()) return;

        setAndShowDialog(new AlertDialog.Builder(this, R.style.Dialog)
                .setTitle(getString(R.string.autostart))
                .setMessage(getString(R.string.autostart_description))
                .setPositiveButton(getString(R.string.go_to_settings), (dialog, which) -> AutoStartHelper.goToAutoStartSettings(this))
                .setNegativeButton(getString(R.string.cancel), null)
                .setOnDismissListener(dialog -> annulDialog())
        );
    }

    private void createDisplayOnLockScreenPermissionDialog() {
        if (isThereDialog()) return;

        Boolean isPermissionEnable = DisplayOnLockScreenHelper.isDisplayOnLockScreenPermissionEnable(this);

        setAndShowDialog(new AlertDialog.Builder(this, R.style.Dialog)
                .setTitle(getString(R.string.display_on_lock_screen_permission))
                .setMessage((isPermissionEnable == null ? false : isPermissionEnable
                        ? getString(R.string.display_on_lock_screen_permission_granted_description) : "")
                        + getString(R.string.display_on_lock_screen_permission_description))
                .setPositiveButton(getString(R.string.go_to_settings), (dialog, which) -> DisplayOnLockScreenHelper.goToDisplayOnLockScreenPermission(this))
                .setNegativeButton(getString(R.string.cancel), null)
                .setOnDismissListener(dialog -> annulDialog())
        );
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private void createIgnoringBatteryOptimizationDialog() {
        if (isThereDialog()) return;

        setAndShowDialog(new AlertDialog.Builder(this, R.style.Dialog)
                .setTitle(getString(R.string.battery_optimization))
                .setMessage((((PowerManager) getSystemService(Context.POWER_SERVICE)).isIgnoringBatteryOptimizations(getPackageName())
                        ? getString(R.string.battery_optimization_disabled_description) : "")
                        + getString(R.string.battery_optimization_description))
                .setPositiveButton(getString(R.string.go_to_settings),
                        (dialog, which) -> startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)))
                .setNegativeButton(getString(R.string.cancel), null)
                .setOnDismissListener(dialog -> annulDialog())
        );
    }

    private void createVolumeChoiceDialog() {
        if (isThereDialog()) return;

        AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        final int initialVolume = audioManager.getStreamVolume(AudioManager.STREAM_ALARM);

        SeekBar volumeSeekBar = new SeekBar(this);
        SeekBarHelper.setSeekBar(this, volumeSeekBar, audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM), initialVolume);

        WeatherRingtone ringtone = new WeatherRingtone();
        setMediaData(new Ringtone[]{ringtone}, ringtone, true);

        volumeSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (mediaPlayers != null && selectedMediaPlayerPosition != -1 && selectedMediaPlayerState == State.STOPPED) {
                    mediaPlayers[selectedMediaPlayerPosition].start();
                    selectedMediaPlayerState = State.STARTED;
                }
                if (progress != 0) audioManager.setStreamVolume(AudioManager.STREAM_ALARM, progress, 0);
                else seekBar.setProgress(1);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        setAndShowDialog(new AlertDialog.Builder(this, R.style.Dialog)
                .setTitle(getString(R.string.volume))
                .setView(volumeSeekBar)
                .setPositiveButton(getString(R.string.OK), null)
                .setNegativeButton(getString(R.string.cancel), (dialog, which) -> dialog.cancel())
                .setOnCancelListener(dialog -> audioManager.setStreamVolume(AudioManager.STREAM_ALARM, initialVolume, 0))
                .setOnDismissListener(dialog -> {
                    resetMediaData();
                    annulDialog();
                })
        );
    }

    private void createNextAlarmNotificationTimeChoiceDialog(SettingsButtonView settingsButtonView,
                                                             SettingsButtonViewHolder settingsButtonViewHolder) {
        if (isThereDialog()) return;

        final Time[] nextAlarmNotificationTimes = new Time[]{
                new Time(),
                new Time(0, 0, 15, 0, 0),
                new Time(0, 0, 30, 0, 0),
                new Time(0, 1, 0, 0, 0),
                new Time(0, 1, 30, 0, 0),
                new Time(0, 2, 0, 0, 0),
                new Time(0, 2, 30, 0, 0),
                new Time(0, 3, 0, 0, 0)
        };
        final String[] nextAlarmNotificationTimesInString = new String[nextAlarmNotificationTimes.length];
        for (int i = 0; i < nextAlarmNotificationTimesInString.length; i++)
            nextAlarmNotificationTimesInString[i] = nextAlarmNotificationTimes[i].getTimeInString9(this);

        setAndShowDialog(new AlertDialog.Builder(this, R.style.Dialog)
                .setTitle(getString(R.string.next_alarm_info_notification_dialog_title))
                .setItems(nextAlarmNotificationTimesInString, (dialog, which) -> {
                    defaultAlarmSettings.nextAlarmNotificationTime = nextAlarmNotificationTimes[which];
                    updateSettingsChoice(settingsButtonView, settingsButtonViewHolder,
                            defaultAlarmSettings.nextAlarmNotificationTime.getTimeInString9(this));

                    if (defaultAlarmSettings.nextAlarmNotificationTime.getTimeInMillis() == 0)
                        NextAlarmInfoNotificationHelper.scheduleNotification(this, null);

                    FileHelper.saveDefaultAlarmSettings(this, defaultAlarmSettings);

                    if (defaultAlarmSettings.nextAlarmNotificationTime.getTimeInMillis() != 0)
                        NextAlarmInfoNotificationHelper.scheduleNotification(this, FileHelper.getAlarms(this));
                })
                .setOnDismissListener(dialog -> annulDialog())
        );
    }

    private void createAlarmTriggeringAutoStopTimeChoiceDialog(SettingsButtonView settingsButtonView,
                                                               SettingsButtonViewHolder settingsButtonViewHolder) {
        if (isThereDialog()) return;

        final Time[] triggeringAutoStopTimes = new Time[]{
                new Time(),
                new Time(0, 0, 1, 0, 0),
                new Time(0, 0, 5, 0, 0),
                new Time(0, 0, 10, 0, 0),
                new Time(0, 0, 15, 0, 0),
                new Time(0, 0, 20, 0, 0),
                new Time(0, 0, 25, 0, 0),
                new Time(0, 0, 30, 0, 0)
        };
        final String[] triggeringAutoStopTimesInString = new String[triggeringAutoStopTimes.length];
        for (int i = 0; i < triggeringAutoStopTimesInString.length; i++)
            triggeringAutoStopTimesInString[i] = triggeringAutoStopTimes[i].getTimeInString9(this);

        setAndShowDialog(new AlertDialog.Builder(this, R.style.Dialog)
                .setTitle(getString(R.string.triggering_auto_stop_time))
                .setItems(triggeringAutoStopTimesInString, (dialog, which) -> {
                    defaultAlarmSettings.triggeringAutoStopTime = triggeringAutoStopTimes[which];
                    updateSettingsChoice(settingsButtonView, settingsButtonViewHolder,
                            defaultAlarmSettings.triggeringAutoStopTime.getTimeInString9(this));
                    FileHelper.saveDefaultAlarmSettings(this, defaultAlarmSettings);
                })
                .setOnDismissListener(dialog -> annulDialog())
        );
    }

    private void createAlarmVolumeIncreaseDurationChoiceDialog(SettingsButtonView settingsButtonView,
                                                               SettingsButtonViewHolder settingsButtonViewHolder) {
        if (isThereDialog()) return;

        final Time[] volumeIncreaseDurations = new Time[]{
                new Time(),
                new Time(0, 0, 0, 10, 0),
                new Time(0, 0, 0, 20, 0),
                new Time(0, 0, 0, 30, 0),
                new Time(0, 0, 0, 40, 0),
                new Time(0, 0, 0, 50, 0),
                new Time(0, 0, 1, 0, 0)
        };
        final String[] volumeIncreaseDurationsInString = new String[volumeIncreaseDurations.length];
        for (int i = 0; i < volumeIncreaseDurationsInString.length; i++)
            volumeIncreaseDurationsInString[i] = volumeIncreaseDurations[i].getTimeInString9(this);

        setAndShowDialog(new AlertDialog.Builder(this, R.style.Dialog)
                .setTitle(getString(R.string.volume_increase_duration))
                .setItems(volumeIncreaseDurationsInString, (dialog, which) -> {
                    defaultAlarmSettings.volumeIncreaseDuration = volumeIncreaseDurations[which];
                    updateSettingsChoice(settingsButtonView, settingsButtonViewHolder,
                            defaultAlarmSettings.volumeIncreaseDuration.getTimeInString9(this));
                    FileHelper.saveDefaultAlarmSettings(this, defaultAlarmSettings);
                })
                .setOnDismissListener(dialog -> annulDialog())
        );
    }

    private void createIntervalBetweenTriggeringRepeatsChoiceDialog(SettingsButtonView settingsButtonView,
                                                                    SettingsButtonViewHolder settingsButtonViewHolder) {
        if (isThereDialog()) return;

        final Time[] intervalsBetweenTriggeringRepeats = new Time[]{
                new Time(0, 0, 1, 0, 0),
                new Time(0, 0, 5, 0, 0),
                new Time(0, 0, 10, 0, 0),
                new Time(0, 0, 15, 0, 0),
                new Time(0, 0, 20, 0, 0),
                new Time(0, 0, 25, 0, 0),
                new Time(0, 0, 30, 0, 0)
        };
        final String[] intervalsBetweenTriggeringRepeatsInString = new String[intervalsBetweenTriggeringRepeats.length];
        for (int i = 0; i < intervalsBetweenTriggeringRepeatsInString.length; i++)
            intervalsBetweenTriggeringRepeatsInString[i] = intervalsBetweenTriggeringRepeats[i].getTimeInString7(this);

        setAndShowDialog(new AlertDialog.Builder(this, R.style.Dialog)
                .setTitle(getString(R.string.interval_between_triggering_repeats))
                .setItems(intervalsBetweenTriggeringRepeatsInString, (dialog, which) -> {
                    defaultAlarmSettings.intervalBetweenDelaysAndRepeats = intervalsBetweenTriggeringRepeats[which];
                    updateSettingsChoice(settingsButtonView, settingsButtonViewHolder,
                            defaultAlarmSettings.intervalBetweenDelaysAndRepeats.getTimeInString7(this));
                    FileHelper.saveDefaultAlarmSettings(this, defaultAlarmSettings);
                })
                .setOnDismissListener(dialog -> annulDialog())
        );
    }

    private void createNumberOfTriggeringRepeatsChoiceDialog(SettingsButtonView settingsButtonView,
                                                             SettingsButtonViewHolder settingsButtonViewHolder) {
        if (isThereDialog()) return;

        final int[] numberOfTriggeringRepeats = new int[]{1, 2, 3, 5, 10};
        final String[] numberOfTriggeringRepeatsInString = new String[numberOfTriggeringRepeats.length];
        for (int i = 0; i < numberOfTriggeringRepeatsInString.length; i++)
            numberOfTriggeringRepeatsInString[i] = StringHelper.getIntegerInString(numberOfTriggeringRepeats[i]);

        setAndShowDialog(new AlertDialog.Builder(this, R.style.Dialog)
                .setTitle(getString(R.string.number_of_triggering_repeats))
                .setItems(numberOfTriggeringRepeatsInString, (dialog, which) -> {
                    defaultAlarmSettings.maxNumberOfRepeats = numberOfTriggeringRepeats[which];
                    updateSettingsChoice(settingsButtonView, settingsButtonViewHolder,
                            StringHelper.getIntegerInString(defaultAlarmSettings.maxNumberOfRepeats));
                    FileHelper.saveDefaultAlarmSettings(this, defaultAlarmSettings);
                })
                .setOnDismissListener(dialog -> annulDialog())
        );
    }

    private void createAlarmRingtoneChoiceDialog(SettingsButtonView settingsButtonView, SettingsButtonViewHolder settingsButtonViewHolder) {
        if (isThereDialog()) return;

        Ringtone[] ringtones = new Ringtone[]{new WeatherRingtone(), new NatureRingtone(), new SeaRingtone(), new DreamsRingtone(),
                defaultAlarmSettings.alarmSettings.ringtone instanceof CustomRingtone
                        ? (CustomRingtone) defaultAlarmSettings.alarmSettings.ringtone : new CustomRingtone(null)};

        setMediaData(ringtones, defaultAlarmSettings.alarmSettings.ringtone, false);

        setAndShowDialog(new AlertDialog.Builder(this, R.style.Dialog)
                .setTitle(getString(R.string.ringtone))
                .setSingleChoiceItems(getRingtonesInString(ringtones), selectedMediaPlayerPosition, (dialog, item) -> {
                    if (selectedMediaPlayerPosition == item) {
                        if (mediaPlayers[item] != null)
                            if (selectedMediaPlayerState == State.STARTED) {
                                mediaPlayers[item].pause();
                                selectedMediaPlayerState = State.PAUSED;
                            } else {
                                mediaPlayers[item].start();
                                selectedMediaPlayerState = State.STARTED;
                            }
                    } else {
                        if (mediaPlayers[selectedMediaPlayerPosition] != null && selectedMediaPlayerState != State.STOPPED) {
                            mediaPlayers[selectedMediaPlayerPosition].stop();
                            try {
                                mediaPlayers[selectedMediaPlayerPosition].prepare();
                                mediaPlayers[selectedMediaPlayerPosition].seekTo(0);
                            } catch (Throwable ignored) {
                            }
                        }

                        if (mediaPlayers[item] != null) {
                            mediaPlayers[item].start();
                            selectedMediaPlayerState = State.STARTED;
                        }

                        selectedMediaPlayerPosition = item;
                    }
                })
                .setPositiveButton(getString(R.string.OK), (dialog, which) -> {
                    if (ringtones[selectedMediaPlayerPosition] instanceof CustomRingtone) {
                        ringtoneChoiceSettingsView = settingsButtonView;
                        ringtoneChoiceSettingsViewHolder = settingsButtonViewHolder;

                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M)
                            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                                    == PackageManager.PERMISSION_GRANTED)
                                choosingAlarmRingtone.launch(new Intent(Intent.ACTION_PICK,
                                        android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI));
                            else requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                                    READ_EXTERNAL_STORAGE_PERMISSION_CODE_FOR_CHOOSING_ALARM_RINGTONE);
                        else choosingAlarmRingtone.launch(new Intent(Intent.ACTION_PICK,
                                android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI));
                    } else {
                        defaultAlarmSettings.alarmSettings.ringtone = ringtones[selectedMediaPlayerPosition];
                        updateSettingsChoice(settingsButtonView, settingsButtonViewHolder,
                                defaultAlarmSettings.alarmSettings.ringtone.getInString(this));
                        FileHelper.saveDefaultAlarmSettings(this, defaultAlarmSettings);
                    }
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .setOnDismissListener(dialog -> {
                    resetMediaData();
                    annulDialog();
                })
        );
    }

    private void createAlarmRepeatChoiceDialog(SettingsButtonView settingsButtonView, SettingsButtonViewHolder settingsButtonViewHolder) {
        if (isThereDialog()) return;

        final Repeat[] repeats = new Repeat[]{Repeat.getOnce(), Repeat.getDaily(), Repeat.getWeekdays()};

        final String[] items = new String[4];
        for (int i = 0; i < repeats.length; i++) items[i] = repeats[i].getInString(this);

        final int indexOfItemsWithDaysSelection = 3;
        items[indexOfItemsWithDaysSelection] = getString(R.string.select_days);

        final AtomicBoolean isSelectDaysChoice = new AtomicBoolean(false);

        setAndShowDialog(new AlertDialog.Builder(this, R.style.Dialog)
                .setTitle(getString(R.string.repeat))
                .setItems(items, (dialog, which) -> {
                    if (which == indexOfItemsWithDaysSelection) isSelectDaysChoice.set(true);
                    else {
                        defaultAlarmSettings.alarmSettings.repeat = repeats[which];
                        updateSettingsChoice(settingsButtonView, settingsButtonViewHolder,
                                defaultAlarmSettings.alarmSettings.repeat.getInString(this));
                        FileHelper.saveDefaultAlarmSettings(this, defaultAlarmSettings);
                    }
                })
                .setOnDismissListener(dialog -> {
                    if (!isSelectDaysChoice.get()) annulDialog();
                    else {
                        final boolean[] selectedDaysOfWeek = new boolean[7];

                        final DayOfWeek[] daysOfWeek = DayOfWeek.values();

                        for (int i = 0; i < daysOfWeek.length; i++)
                            if (defaultAlarmSettings.alarmSettings.repeat.contains(daysOfWeek[i]))
                                selectedDaysOfWeek[i] = true;

                        setAndShowDialog(new AlertDialog.Builder(this, R.style.Dialog)
                                .setTitle(getString(R.string.repeat))
                                .setMultiChoiceItems(new String[]{
                                        getString(R.string.monday),
                                        getString(R.string.tuesday),
                                        getString(R.string.wednesday),
                                        getString(R.string.thursday),
                                        getString(R.string.friday),
                                        getString(R.string.saturday),
                                        getString(R.string.sunday)
                                }, selectedDaysOfWeek, (dialog1, which1, isChecked) -> {
                                })
                                .setPositiveButton(getString(R.string.OK), (dialog1, which1) -> {
                                    ArrayList<DayOfWeek> needfulDaysOfWeek = new ArrayList<>();
                                    for (int i = 0; i < daysOfWeek.length; i++) if (selectedDaysOfWeek[i]) needfulDaysOfWeek.add(daysOfWeek[i]);

                                    defaultAlarmSettings.alarmSettings.repeat = new Repeat(needfulDaysOfWeek);
                                    updateSettingsChoice(settingsButtonView, settingsButtonViewHolder,
                                            defaultAlarmSettings.alarmSettings.repeat.getInString(this));
                                    FileHelper.saveDefaultAlarmSettings(this, defaultAlarmSettings);
                                })
                                .setNegativeButton(getString(R.string.cancel), null)
                                .setOnDismissListener(dialog1 -> annulDialog())
                        );
                    }
                })
        );
    }

    private void createTimerTriggeringAutoStopTimeChoiceDialog(SettingsButtonView settingsButtonView,
                                                               SettingsButtonViewHolder settingsButtonViewHolder) {
        if (isThereDialog()) return;

        final Time[] triggeringAutoStopTimes = new Time[]{
                new Time(),
                new Time(0, 0, 1, 0, 0),
                new Time(0, 0, 5, 0, 0),
                new Time(0, 0, 10, 0, 0),
                new Time(0, 0, 15, 0, 0),
                new Time(0, 0, 20, 0, 0),
                new Time(0, 0, 25, 0, 0),
                new Time(0, 0, 30, 0, 0)
        };
        final String[] triggeringAutoStopTimesInString = new String[triggeringAutoStopTimes.length];
        for (int i = 0; i < triggeringAutoStopTimesInString.length; i++)
            triggeringAutoStopTimesInString[i] = triggeringAutoStopTimes[i].getTimeInString9(this);

        setAndShowDialog(new AlertDialog.Builder(this, R.style.Dialog)
                .setTitle(getString(R.string.triggering_auto_stop_time))
                .setItems(triggeringAutoStopTimesInString, (dialog, which) -> {
                    defaultTimerSettings.triggeringAutoStopTime = triggeringAutoStopTimes[which];
                    updateSettingsChoice(settingsButtonView, settingsButtonViewHolder,
                            defaultTimerSettings.triggeringAutoStopTime.getTimeInString9(this));
                    FileHelper.saveDefaultTimerSettings(this, defaultTimerSettings);
                })
                .setOnDismissListener(dialog -> annulDialog())
        );
    }

    private void createTimerVolumeIncreaseDurationChoiceDialog(SettingsButtonView settingsButtonView,
                                                               SettingsButtonViewHolder settingsButtonViewHolder) {
        if (isThereDialog()) return;

        final Time[] volumeIncreaseDurations = new Time[]{
                new Time(),
                new Time(0, 0, 0, 10, 0),
                new Time(0, 0, 0, 20, 0),
                new Time(0, 0, 0, 30, 0),
                new Time(0, 0, 0, 40, 0),
                new Time(0, 0, 0, 50, 0),
                new Time(0, 0, 1, 0, 0)
        };
        final String[] volumeIncreaseDurationsInString = new String[volumeIncreaseDurations.length];
        for (int i = 0; i < volumeIncreaseDurationsInString.length; i++)
            volumeIncreaseDurationsInString[i] = volumeIncreaseDurations[i].getTimeInString9(this);

        setAndShowDialog(new AlertDialog.Builder(this, R.style.Dialog)
                .setTitle(getString(R.string.volume_increase_duration))
                .setItems(volumeIncreaseDurationsInString, (dialog, which) -> {
                    defaultTimerSettings.volumeIncreaseDuration = volumeIncreaseDurations[which];
                    updateSettingsChoice(settingsButtonView, settingsButtonViewHolder,
                            defaultTimerSettings.volumeIncreaseDuration.getTimeInString9(this));
                    FileHelper.saveDefaultTimerSettings(this, defaultTimerSettings);
                })
                .setOnDismissListener(dialog -> annulDialog())
        );
    }

    private void createTimerRingtoneChoiceDialog(SettingsButtonView settingsButtonView, SettingsButtonViewHolder settingsButtonViewHolder) {
        if (isThereDialog()) return;

        Ringtone[] ringtones = new Ringtone[]{new TimerRingtone(), defaultTimerSettings.timerSettings.ringtone instanceof CustomRingtone
                ? (CustomRingtone) defaultTimerSettings.timerSettings.ringtone : new CustomRingtone(null)};

        setMediaData(ringtones, defaultTimerSettings.timerSettings.ringtone, false);

        setAndShowDialog(new AlertDialog.Builder(this, R.style.Dialog)
                .setTitle(getString(R.string.ringtone))
                .setSingleChoiceItems(getRingtonesInString(ringtones), selectedMediaPlayerPosition, (dialog, item) -> {
                    if (selectedMediaPlayerPosition == item) {
                        if (mediaPlayers[item] != null)
                            if (selectedMediaPlayerState == State.STARTED) {
                                mediaPlayers[item].pause();
                                selectedMediaPlayerState = State.PAUSED;
                            } else {
                                mediaPlayers[item].start();
                                selectedMediaPlayerState = State.STARTED;
                            }
                    } else {
                        if (mediaPlayers[selectedMediaPlayerPosition] != null && selectedMediaPlayerState != State.STOPPED) {
                            mediaPlayers[selectedMediaPlayerPosition].stop();
                            try {
                                mediaPlayers[selectedMediaPlayerPosition].prepare();
                                mediaPlayers[selectedMediaPlayerPosition].seekTo(0);
                            } catch (Throwable ignored) {
                            }
                        }

                        if (mediaPlayers[item] != null) {
                            mediaPlayers[item].start();
                            selectedMediaPlayerState = State.STARTED;
                        }

                        selectedMediaPlayerPosition = item;
                    }
                })
                .setPositiveButton(getString(R.string.OK), (dialog, which) -> {
                    if (ringtones[selectedMediaPlayerPosition] instanceof CustomRingtone) {
                        ringtoneChoiceSettingsView = settingsButtonView;
                        ringtoneChoiceSettingsViewHolder = settingsButtonViewHolder;

                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M)
                            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                                    == PackageManager.PERMISSION_GRANTED)
                                choosingTimerRingtone.launch(new Intent(Intent.ACTION_PICK,
                                        android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI));
                            else requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                                    READ_EXTERNAL_STORAGE_PERMISSION_CODE_FOR_CHOOSING_ALARM_RINGTONE);
                        else choosingTimerRingtone.launch(new Intent(Intent.ACTION_PICK,
                                android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI));
                    } else {
                        defaultTimerSettings.timerSettings.ringtone = ringtones[selectedMediaPlayerPosition];
                        updateSettingsChoice(settingsButtonView, settingsButtonViewHolder,
                                defaultTimerSettings.timerSettings.ringtone.getInString(this));
                        FileHelper.saveDefaultTimerSettings(this, defaultTimerSettings);
                    }
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .setOnDismissListener(dialog -> {
                    resetMediaData();
                    annulDialog();
                })
        );
    }

    private void registerChoosingAlarmRingtoneLauncher() {
        choosingAlarmRingtone = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result != null) if (result.getResultCode() == Activity.RESULT_OK) {
                Intent data = result.getData();
                if (data != null) {
                    Ringtone ringtone = new CustomRingtone(PathHelper.getPath(this, data.getData()));

                    if (FileCheckHelper.isRingtoneUriAMediaFile(this, ringtone)) {
                        defaultAlarmSettings.alarmSettings.ringtone = ringtone;

                        if (ringtoneChoiceSettingsView != null && ringtoneChoiceSettingsViewHolder != null)
                            updateSettingsChoice(ringtoneChoiceSettingsView, ringtoneChoiceSettingsViewHolder,
                                    defaultAlarmSettings.alarmSettings.ringtone.getInString(this));

                        FileHelper.saveDefaultAlarmSettings(this, defaultAlarmSettings);
                    } else Toast.makeText(this, getString(R.string.wrong_file), Toast.LENGTH_SHORT).show();

                    ringtoneChoiceSettingsView = null;
                    ringtoneChoiceSettingsViewHolder = null;
                }
            }
        });
    }

    private void registerChoosingTimerRingtoneLauncher() {
        choosingTimerRingtone = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result != null) if (result.getResultCode() == Activity.RESULT_OK) {
                Intent data = result.getData();
                if (data != null) {
                    Ringtone ringtone = new CustomRingtone(PathHelper.getPath(this, data.getData()));

                    if (FileCheckHelper.isRingtoneUriAMediaFile(this, ringtone)) {
                        defaultTimerSettings.timerSettings.ringtone = ringtone;

                        if (ringtoneChoiceSettingsView != null && ringtoneChoiceSettingsViewHolder != null)
                            updateSettingsChoice(ringtoneChoiceSettingsView, ringtoneChoiceSettingsViewHolder,
                                    defaultTimerSettings.timerSettings.ringtone.getInString(this));

                        FileHelper.saveDefaultTimerSettings(this, defaultTimerSettings);
                    } else Toast.makeText(this, getString(R.string.wrong_file), Toast.LENGTH_SHORT).show();

                    ringtoneChoiceSettingsView = null;
                    ringtoneChoiceSettingsViewHolder = null;
                }
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED)
            if (requestCode == READ_EXTERNAL_STORAGE_PERMISSION_CODE_FOR_CHOOSING_ALARM_RINGTONE)
                choosingAlarmRingtone.launch(new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI));
            else if (requestCode == READ_EXTERNAL_STORAGE_PERMISSION_CODE_FOR_CHOOSING_TIMER_RINGTONE)
                choosingTimerRingtone.launch(new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI));
    }
}