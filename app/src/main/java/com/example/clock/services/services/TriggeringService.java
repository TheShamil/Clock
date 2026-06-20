package com.example.clock.services.services;

import android.app.AlarmManager;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.PowerManager;
import android.os.VibrationEffect;
import android.os.Vibrator;

import androidx.core.content.ContextCompat;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ProcessLifecycleOwner;

import com.example.clock.activities.other_activities.other_activities.TriggeringActivity;
import com.example.clock.helpers.DelayHelper;
import com.example.clock.helpers.PendingIntentHelper;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.notification_helpers.NotificationIdHelper;
import com.example.clock.helpers.notification_helpers.alarm.DelayedAlarmInfoNotificationHelper;
import com.example.clock.helpers.notification_helpers.alarm.NextAlarmInfoNotificationHelper;
import com.example.clock.helpers.other_helpers.time_object_helpers.time_object_helpers.AlarmsHelper;
import com.example.clock.helpers.other_helpers.time_object_helpers.time_object_helpers.HistoryHelper;
import com.example.clock.others.others.Time;
import com.example.clock.others.others.Triggering;
import com.example.clock.others.others.ringtones.Ringtone;
import com.example.clock.others.others.time_objects.Alarm;
import com.example.clock.others.others.time_objects.history.HistoryObject;
import com.example.clock.others.others.time_objects.time_object_settings.HistoryObjectSettings;
import com.example.clock.services.Service;
import com.example.clock.utilities.ChangeHandler;
import com.example.clock.utilities.WakeLocker;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

public class TriggeringService extends Service {
    private static final String INITIAL_TRIGGERING_DATA_ACCESS = "INITIAL_TRIGGERING_DATA",
            INDEX_OF_REQUEST_CODE_STARTING_SERVICE_ACCESS = "INDEX_OF_REQUEST_CODE_STARTING_SERVICE";
    private static final ArrayList<Integer> requestCodesStartingService = new ArrayList<>();

    public static Time actualAlarmTime;
    private static Triggering lastRawTriggering;
    private static WakeLocker wakeLocker;

    public static synchronized void start(Context context, InitialTriggeringData initialTriggeringData) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && ProcessLifecycleOwner.get().getLifecycle().getCurrentState() == Lifecycle.State.CREATED
                && !((PowerManager) context.getSystemService(Context.POWER_SERVICE)).isIgnoringBatteryOptimizations(context.getPackageName())) {
            int requestCodeStartingService = getRequestCodeStartingService();
            ((AlarmManager) context.getSystemService(Context.ALARM_SERVICE)).setExactAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    0,
                    PendingIntentHelper.getForegroundService(context, requestCodeStartingService, TriggeringService.class, null,
                            new HashMap<>() {{
                                put(INDEX_OF_REQUEST_CODE_STARTING_SERVICE_ACCESS, requestCodeStartingService);
                                put(INITIAL_TRIGGERING_DATA_ACCESS, initialTriggeringData);
                            }})
            );
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) ContextCompat.startForegroundService(context,
                new Intent(context, TriggeringService.class).putExtra(INITIAL_TRIGGERING_DATA_ACCESS, initialTriggeringData));
        else context.startService(new Intent(context, TriggeringService.class).putExtra(INITIAL_TRIGGERING_DATA_ACCESS, initialTriggeringData));
    }

    private static int getRequestCodeStartingService() {
        for (int i = 0; i < requestCodesStartingService.size(); i++)
            if (requestCodesStartingService.get(i) == -1) {
                requestCodesStartingService.set(i, i);
                return i;
            }

        int lastIndexOfRequestCodesStartingService = requestCodesStartingService.size();
        requestCodesStartingService.add(lastIndexOfRequestCodesStartingService);
        return lastIndexOfRequestCodesStartingService;
    }

    public static void stop(Context context, Triggering triggering) {
        stopTriggering(context, triggering);
        context.stopService(new Intent(context, TriggeringService.class));
    }

    private static void stopTriggering(Context context, Triggering triggering) {
        MediaHelper.stopMedia();
        VibrationHelper.stopVibration();
        TriggeringAutoStopHelper.stopTriggeringAutoStopTimer();
        TriggeringStopHandler.handleStopOfTriggering(context, triggering);

        actualAlarmTime = null;
        if (wakeLocker != null) {
            wakeLocker.release();
            wakeLocker = null;
        }
    }

    @Override
    public void onDestroy() {
        if (lastRawTriggering != null) stopTriggering(this, lastRawTriggering);
        super.onDestroy();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) {
            startAndStopStubForeground();
            return START_NOT_STICKY;
        }
        InitialTriggeringData initialTriggeringData = (InitialTriggeringData) intent.getSerializableExtra(INITIAL_TRIGGERING_DATA_ACCESS);
        if (initialTriggeringData == null) {
            startAndStopStubForeground();
            return START_NOT_STICKY;
        }

        if ((flags & START_FLAG_REDELIVERY) != START_FLAG_REDELIVERY) {
            int indexOfRequestCodeStartingService = intent.getIntExtra(INDEX_OF_REQUEST_CODE_STARTING_SERVICE_ACCESS, -1);
            if (indexOfRequestCodeStartingService != -1) requestCodesStartingService.set(indexOfRequestCodeStartingService, -1);

            stopTriggering(this, Triggering.INTERRUPTED);
        }

        initializeFields(initialTriggeringData);

        startService();

        return START_REDELIVER_INTENT;
    }

    private void initializeFields(InitialTriggeringData initialTriggeringData) {
        wakeLocker = new WakeLocker();
        wakeLocker.acquire(this);

        TriggeringActivity.isNeedToFinish = false;

        actualAlarmTime = initialTriggeringData.actualAlarmTime;

        MediaHelper.startMedia(this, initialTriggeringData.historyObjectSettings.ringtone, initialTriggeringData.volumeIncreaseDuration);
        if (initialTriggeringData.historyObjectSettings.isVibration) VibrationHelper.startVibration(this);
        TriggeringStopHandler.setTriggeringData(initialTriggeringData.historyObjectSettings);
        TriggeringAutoStopHelper.startTriggeringAutoStopTimer(this, initialTriggeringData.triggeringAutoStopTime);
    }

    private void startService() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            startForeground(
                    TriggeringStopHandler.historyObjectSettings.historyObjectType.getTriggeringNotificationId(),
                    TriggeringStopHandler.historyObjectSettings.historyObjectType.updateTriggeringNotification(
                            this, TriggeringStopHandler.historyObjectSettings, false
                    )
            );
        else TriggeringStopHandler.historyObjectSettings.historyObjectType.updateTriggeringNotification(this,
                TriggeringStopHandler.historyObjectSettings, true);
    }

    @Override
    protected int getStubNotificationId() {
        return NotificationIdHelper.TRIGGERING_SERVICE_STUB_NOTIFICATION_ID;
    }

    public static class InitialTriggeringData implements Serializable {
        private final HistoryObjectSettings historyObjectSettings;
        private final Time actualAlarmTime;
        private final Time triggeringAutoStopTime, volumeIncreaseDuration;

        public InitialTriggeringData(HistoryObjectSettings historyObjectSettings, Time actualAlarmTime, Time triggeringAutoStopTime,
                                     Time volumeIncreaseDuration) {
            this.historyObjectSettings = historyObjectSettings;
            this.triggeringAutoStopTime = triggeringAutoStopTime;
            this.actualAlarmTime = actualAlarmTime;
            this.volumeIncreaseDuration = volumeIncreaseDuration;
        }
    }

    private static class MediaHelper {
        private static long previousExactDelay = -1, previousEndTime = -1;
        private static MediaPlayer mediaPlayer;

        private static void startMedia(Context context, Ringtone ringtone, Time volumeIncreaseDuration) {
            mediaPlayer = new MediaPlayer();
            try {
                Uri ringtoneResourceUri = ringtone.getRingtoneResourceUri(context);
                if (ringtoneResourceUri != null) {
                    mediaPlayer.setDataSource(context, ringtoneResourceUri);
                    mediaPlayer.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
                    mediaPlayer.setOnCompletionListener(mp -> {
                        mp.stop();
                        try {
                            mp.prepare();
                            mp.seekTo(0);
                            mp.start();
                        } catch (IOException ignored) {
                        }
                    });
                    mediaPlayer.prepare();
                    mediaPlayer.start();
                    startMediaVolumeIncrease(volumeIncreaseDuration, 0, 1);
                } else {
                    mediaPlayer.reset();
                    mediaPlayer.release();
                    mediaPlayer = null;
                }
            } catch (IOException exception) {
                mediaPlayer.reset();
                mediaPlayer.release();
                mediaPlayer = null;
            }
        }

        @SuppressWarnings("SameParameterValue")
        private static void startMediaVolumeIncrease(final Time volumeIncreaseDuration, final float startVolume, final float endVolume) {
            final long durationMillis = volumeIncreaseDuration.getTimeInMillis();
            if (durationMillis == 0) return;

            final float[] volume = new float[]{0};

            final int fadeSpeedCoefficient = 25;

            final long durationIntervalMillis = durationMillis / fadeSpeedCoefficient;

            final Handler fadeTimerHandler = new Handler();

            if (startVolume > endVolume) {
                final float volumeDifference = startVolume - endVolume, volumeInterval = volumeDifference / fadeSpeedCoefficient;

                final Runnable fadeTimerRunnable = new Runnable() {
                    @Override
                    public void run() {
                        if (mediaPlayer != null) {
                            volume[0] -= volumeInterval;
                            if (volume[0] > endVolume) {
                                mediaPlayer.setVolume(volume[0], volume[0]);

                                long previousEndTime = MediaHelper.previousEndTime;
                                MediaHelper.previousEndTime = System.currentTimeMillis();

                                previousExactDelay = DelayHelper.calculateExactDelayDependingOnElapsedTimeInMillis(durationIntervalMillis,
                                        previousExactDelay, previousEndTime);
                                fadeTimerHandler.postDelayed(this, previousExactDelay);
                            } else if (volume[0] == endVolume) mediaPlayer.setVolume(volume[0], volume[0]);
                            else mediaPlayer.setVolume(endVolume, endVolume);
                        }
                    }
                };

                fadeTimerHandler.post(fadeTimerRunnable);
            } else if (startVolume < endVolume) {
                final float volumeDifference = endVolume - startVolume, volumeInterval = volumeDifference / fadeSpeedCoefficient;

                final Runnable fadeTimerRunnable = new Runnable() {
                    @Override
                    public void run() {
                        if (mediaPlayer != null) {
                            volume[0] += volumeInterval;
                            if (volume[0] < endVolume) {
                                mediaPlayer.setVolume(volume[0], volume[0]);

                                long previousEndTime = MediaHelper.previousEndTime;
                                MediaHelper.previousEndTime = System.currentTimeMillis();

                                previousExactDelay = DelayHelper.calculateExactDelayDependingOnElapsedTimeInMillis(durationIntervalMillis,
                                        previousExactDelay, previousEndTime);
                                fadeTimerHandler.postDelayed(this, previousExactDelay);
                            } else if (volume[0] == endVolume) mediaPlayer.setVolume(volume[0], volume[0]);
                            else mediaPlayer.setVolume(endVolume, endVolume);
                        }
                    }
                };

                fadeTimerHandler.post(fadeTimerRunnable);
            }
        }

        private static void stopMedia() {
            if (mediaPlayer != null) {
                if (mediaPlayer.isPlaying()) mediaPlayer.stop();
                mediaPlayer.reset();
                mediaPlayer.release();
                mediaPlayer = null;
            }
            previousExactDelay = -1;
            previousEndTime = -1;
        }
    }

    private static class VibrationHelper {
        private static final int VIBRATION_DELAY_MILLIS = 3000;

        private static long previousExactDelay = -1, previousEndTime = -1;
        private static Vibrator vibrator;
        private static Handler vibrateHandler;
        private static Runnable vibrateRunnable;

        private static void startVibration(Context context) {
            vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);

            vibrateHandler = new Handler();

            vibrateRunnable = () -> {
                if (vibrator != null) {
                    createVibration();

                    long previousEndTime = VibrationHelper.previousEndTime;
                    VibrationHelper.previousEndTime = System.currentTimeMillis();

                    previousExactDelay = DelayHelper.calculateExactDelayDependingOnElapsedTimeInMillis(VIBRATION_DELAY_MILLIS, previousExactDelay,
                            previousEndTime);
                    vibrateHandler.postDelayed(vibrateRunnable, previousExactDelay);
                }
            };

            vibrateHandler.post(vibrateRunnable);
        }

        private static void createVibration() {
            vibrator.cancel();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) vibrator.vibrate(VibrationEffect.createWaveform(new long[]{1000, 2000}, -1),
                    new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
            else vibrator.vibrate(new long[]{1000, 2000}, -1);
        }

        private static void stopVibration() {
            if (vibrateHandler != null && vibrateRunnable != null) {
                vibrateHandler.removeCallbacks(vibrateRunnable);
                vibrateHandler = null;
                vibrateRunnable = null;
            }
            if (vibrator != null) {
                vibrator.cancel();
                vibrator = null;
            }
            previousExactDelay = -1;
            previousEndTime = -1;
        }
    }

    private static class TriggeringAutoStopHelper {
        private static Handler triggeringAutoStopTimerHandler;
        private static Runnable triggeringAutoStopTimerRunnable;

        private static void startTriggeringAutoStopTimer(Context context, Time triggeringAutoStopTime) {
            long triggeringAutoStopTimeInMillis = triggeringAutoStopTime.getTimeInMillis();
            if (triggeringAutoStopTimeInMillis != 0) {
                triggeringAutoStopTimerRunnable = () -> stop(context, Triggering.AUTO_STOPPED);
                triggeringAutoStopTimerHandler = new Handler();
                triggeringAutoStopTimerHandler.postDelayed(triggeringAutoStopTimerRunnable, triggeringAutoStopTimeInMillis);
            }
        }

        private static void stopTriggeringAutoStopTimer() {
            if (triggeringAutoStopTimerHandler != null && triggeringAutoStopTimerRunnable != null) {
                triggeringAutoStopTimerHandler.removeCallbacks(triggeringAutoStopTimerRunnable);
                triggeringAutoStopTimerHandler = null;
                triggeringAutoStopTimerRunnable = null;
            }
        }
    }

    private static class TriggeringStopHandler {
        private static HistoryObjectSettings historyObjectSettings;
        private static long startTimeOfTriggeringInMillis = -1;

        private static void setTriggeringData(HistoryObjectSettings historyObjectSettings) {
            TriggeringStopHandler.historyObjectSettings = historyObjectSettings;
            startTimeOfTriggeringInMillis = System.currentTimeMillis();
        }

        private static void handleStopOfTriggering(Context context, Triggering triggering) {
            if (historyObjectSettings == null || startTimeOfTriggeringInMillis == -1) lastRawTriggering = triggering;
            else {
                TriggeringActivity.finishActivityAndTask();

                ArrayList<String> changeActions = new ArrayList<>();

                Time delayTime = null;

                if (actualAlarmTime != null) {
                    ArrayList<Alarm> alarms = FileHelper.getAlarms(context);
                    if (alarms != null)
                        for (int i = 0; i < alarms.size(); i++) {
                            Alarm alarm = alarms.get(i);
                            if (actualAlarmTime.equals(alarm.alarmSettings.time)) {
                                if (triggering == Triggering.DELAYED || triggering == Triggering.AUTO_STOPPED) {
                                    if (alarm.delayedAlarm.isStarted(context, i)) {
                                        alarm.delayedAlarm.createAndCancel(context, i);
                                        alarm.delayedAlarm.numberOfCompletedRepeats = -1;
                                    }

                                    if (triggering == Triggering.AUTO_STOPPED) {
                                        alarm.delayedAlarm.numberOfCompletedRepeats++;
                                        if (alarm.delayedAlarm.numberOfCompletedRepeats
                                                >= FileHelper.getDefaultAlarmSettings(context).maxNumberOfRepeats) {
                                            alarm.delayedAlarm.numberOfCompletedRepeats = -1;
                                            FileHelper.saveAlarms(context, alarms);
                                            break;
                                        }
                                    }

                                    Calendar delayedAlarmTime = Calendar.getInstance();
                                    delayedAlarmTime.setTimeInMillis(delayedAlarmTime.getTimeInMillis()
                                            + FileHelper.getDefaultAlarmSettings(context).intervalBetweenDelaysAndRepeats.getTimeInMillis());

                                    alarm.delayedAlarm.time = Time.getTimeFromCalendar(delayedAlarmTime);
                                    alarm.delayedAlarm.time.millisecond = 0;
                                    alarm.delayedAlarm.time.second = 0;

                                    delayTime = alarm.delayedAlarm.time;

                                    alarm.delayedAlarm.createAndStart(context, i);

                                    changeActions.add(ChangeHandler.ChangeActionHelper.ALARMS_CHANGE_ACTION);

                                    DelayedAlarmInfoNotificationHelper.updateNotification(context, alarms, i);
                                    NextAlarmInfoNotificationHelper.scheduleNotification(context, alarms);
                                    FileHelper.saveAlarms(context, alarms);
                                } else {
                                    if (alarm.alarmSettings.isRemovingAfterTriggering) {
                                        changeActions.add(ChangeHandler.ChangeActionHelper.ALARMS_CHANGE_ACTION);
                                        if (AlarmsHelper.removeAlarmAndSaveItInTrash(context, alarms, alarm, i))
                                            changeActions.add(ChangeHandler.ChangeActionHelper.ALARM_TRASH_CHANGE_ACTION);
                                    } else alarm.delayedAlarm.numberOfCompletedRepeats = -1;
                                    AlarmsHelper.updateAlarms(context, alarms);
                                }
                                break;
                            }
                        }
                }

                if (HistoryHelper.saveObjectInHistory(context, new HistoryObject(
                        historyObjectSettings,
                        triggering == Triggering.INTERRUPTED || triggering == Triggering.AUTO_STOPPED,
                        Time.getTimeFromMillis(System.currentTimeMillis() - startTimeOfTriggeringInMillis),
                        delayTime
                ))) changeActions.add(ChangeHandler.ChangeActionHelper.HISTORY_CHANGE_ACTION);

                ChangeHandler.sendChangeActions(changeActions);

                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O)
                    historyObjectSettings.historyObjectType.updateTriggeringNotification(context, null, true);

                lastRawTriggering = null;
                historyObjectSettings = null;
                startTimeOfTriggeringInMillis = -1;
            }
        }
    }
}