package com.example.clock.activities.other_activities.other_activities;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clock.R;
import com.example.clock.activities.other_activities.MediaActivity;
import com.example.clock.helpers.TransitionDrawableHelper;
import com.example.clock.helpers.animation_helpers.TextViewAnimationHelper;
import com.example.clock.helpers.animation_helpers.ViewAnimationHelper;
import com.example.clock.helpers.file_helpers.FileCheckHelper;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.file_helpers.PathHelper;
import com.example.clock.helpers.other_helpers.time_object_helpers.time_object_helpers.AlarmsHelper;
import com.example.clock.helpers.view_helpers.NumberPickerHelper;
import com.example.clock.lists.adapters.settings.SettingsAdapter;
import com.example.clock.lists.view_holders.settings.settings.SettingsButtonViewHolder;
import com.example.clock.lists.views.settings.settings.SettingsButtonView;
import com.example.clock.lists.views.settings.settings.SettingsSwitchView;
import com.example.clock.others.State;
import com.example.clock.others.others.Time;
import com.example.clock.others.others.repeats.DayOfWeek;
import com.example.clock.others.others.ringtones.Ringtone;
import com.example.clock.others.others.ringtones.ringtones.CustomRingtone;
import com.example.clock.others.others.ringtones.ringtones.DreamsRingtone;
import com.example.clock.others.others.ringtones.ringtones.NatureRingtone;
import com.example.clock.others.others.ringtones.ringtones.SeaRingtone;
import com.example.clock.others.others.ringtones.ringtones.WeatherRingtone;
import com.example.clock.others.others.time_objects.Alarm;
import com.example.clock.others.others.time_objects.time_object_settings.AlarmSettings;
import com.example.clock.utilities.AlarmTimer;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AlarmSettingsActivity extends MediaActivity {
    public static final String ALARM_SETTINGS_ACCESS = "ALARM_SETTINGS", PREVIOUS_ALARM_TIME_ACCESS = "PREVIOUS_ALARM_TIME";

    private static final int READ_EXTERNAL_STORAGE_PERMISSION_CODE_FOR_CHOOSING_ALARM_RINGTONE = 0;

    private AlarmSettings alarmSettings;
    private Time previousAlarmTime;

    private AlarmTimer alarmTimer;

    private TextView remainingTimeText, alarmTimeText;
    private NumberPicker timeOfDayPicker, hourPicker, minutePicker;

    private boolean is24HourFormat;

    private ActivityResultLauncher<Intent> choosingAlarmRingtone;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.alarm_settings_activity);

        initializeFields();
        findViewsById();

        getData(savedInstanceState);

        setAlarmTimePicker(DateFormat.is24HourFormat(this));
        setAlarmDayPicker();
        setAlarmSettingsRecyclerView();

        setOnCancelButtonClickListener();
        setOnCompleteButtonClickListener();

        registerChoosingAlarmRingtoneLauncher();
    }

    private void initializeFields() {
        alarmTimer = new AlarmTimer();
    }

    private void findViewsById() {
        remainingTimeText = findViewById(R.id.remaining_time_text);
        alarmTimeText = findViewById(R.id.triggering_time_text);
        timeOfDayPicker = findViewById(R.id.time_of_day_picker);
        hourPicker = findViewById(R.id.hour_picker);
        minutePicker = findViewById(R.id.minute_picker);
    }

    private void getData(Bundle savedInstanceState) {
        if (savedInstanceState == null) {
            Intent intent = getIntent();
            if (intent == null) return;

            AlarmSettings alarmSettings = (AlarmSettings) intent.getSerializableExtra(ALARM_SETTINGS_ACCESS);

            if (alarmSettings == null) {
                Time currentTime = Time.getCurrentTime();
                currentTime.dayOfWeek = -1;
                currentTime.second = 0;
                currentTime.millisecond = 0;

                this.alarmSettings = FileHelper.getDefaultAlarmSettings(this).alarmSettings;
                this.alarmSettings.time = currentTime;

                ((TextView) findViewById(R.id.title_text)).setText(R.string.new_alarm);
            } else {
                this.alarmSettings = alarmSettings;
                previousAlarmTime = new Time(alarmSettings.time);

                ((TextView) findViewById(R.id.title_text)).setText(R.string.setting_alarm);
            }
        } else {
            alarmSettings = (AlarmSettings) savedInstanceState.getSerializable(ALARM_SETTINGS_ACCESS);
            previousAlarmTime = (Time) savedInstanceState.getSerializable(PREVIOUS_ALARM_TIME_ACCESS);

            if (previousAlarmTime == null) ((TextView) findViewById(R.id.title_text)).setText(R.string.new_alarm);
            else ((TextView) findViewById(R.id.title_text)).setText(R.string.setting_alarm);
        }
    }

    private void setAlarmTimePicker(boolean is24HourFormat) {
        this.is24HourFormat = is24HourFormat;

        alarmTimeText.setText(alarmSettings.time.getTimeInString2(this, is24HourFormat));

        int startHour, endHour;

        if (is24HourFormat) {
            startHour = 0;
            endHour = 23;

            timeOfDayPicker.setVisibility(View.GONE);
        } else {
            startHour = 1;
            endHour = 12;

            timeOfDayPicker.setVisibility(View.VISIBLE);

            NumberPickerHelper.setNumberPicker(timeOfDayPicker, new String[]{getString(R.string.am), getString(R.string.pm)},
                    alarmSettings.time.isPM() ? 1 : 0);
            timeOfDayPicker.setOnValueChangedListener((picker, oldVal, newVal) -> {
                if (newVal == 0) alarmSettings.time.hour -= 12;
                else alarmSettings.time.hour += 12;

                updateAlarmTime(alarmTimeText, false);
            });
        }

        NumberPickerHelper.setTimeNumberPicker(hourPicker, startHour, endHour, alarmSettings.time.getHourDependingOnTimeOfDay(is24HourFormat));
        hourPicker.setOnValueChangedListener((picker, oldVal, newVal) -> {
            if (is24HourFormat) alarmSettings.time.hour = newVal;
            else alarmSettings.time.setHourDependingOnTimeOfDay(newVal + 1, false);

            updateAlarmTime(alarmTimeText, is24HourFormat);
        });

        NumberPickerHelper.setTimeNumberPicker(minutePicker, 0, 59, alarmSettings.time.minute);
        minutePicker.setOnValueChangedListener((picker, oldVal, newVal) -> {
            alarmSettings.time.minute = newVal;
            updateAlarmTime(alarmTimeText, is24HourFormat);
        });
    }

    private void updateAlarmTime(TextView alarmTimeText, boolean is24HourFormat) {
        alarmTimeText.setText(alarmSettings.time.getTimeInString2(this, is24HourFormat));
        restartRunningTimer();
    }

    private void setAlarmDayPicker() {
        TextView repeatText = findViewById(R.id.repeat_text);
        TextView[] dayPickingTexts = {findViewById(R.id.monday_picking_text), findViewById(R.id.tuesday_picking_text),
                findViewById(R.id.wednesday_picking_text), findViewById(R.id.thursday_picking_text), findViewById(R.id.friday_picking_text),
                findViewById(R.id.saturday_picking_text), findViewById(R.id.sunday_picking_text)};
        CardView[] dayPickingCards = {findViewById(R.id.monday_picking_card), findViewById(R.id.tuesday_picking_card),
                findViewById(R.id.wednesday_picking_card), findViewById(R.id.thursday_picking_card), findViewById(R.id.friday_picking_card),
                findViewById(R.id.saturday_picking_card), findViewById(R.id.sunday_picking_card)};

        repeatText.setText(alarmSettings.repeat.getInString(this));

        Drawable selectedBackgroundDrawable = AppCompatResources.getDrawable(this, R.color.blue),
                unselectedBackgroundDrawable = AppCompatResources.getDrawable(this, R.color.white);
        Resources resources = getResources();
        int selectedTextColor = resources.getColor(android.R.color.white), unselectedTextColor = resources.getColor(R.color.dark_gray);

        DayOfWeek[] daysOfWeek = DayOfWeek.values();

        for (int i = 0; i < daysOfWeek.length; i++) {
            if (alarmSettings.repeat.contains(daysOfWeek[i])) {
                dayPickingTexts[i].setBackground(TransitionDrawableHelper.getTransitionDrawable(selectedBackgroundDrawable,
                        selectedBackgroundDrawable));
                dayPickingTexts[i].setTextColor(selectedTextColor);
            } else {
                dayPickingTexts[i].setBackground(TransitionDrawableHelper.getTransitionDrawable(unselectedBackgroundDrawable,
                        unselectedBackgroundDrawable));
                dayPickingTexts[i].setTextColor(unselectedTextColor);
            }

            int i1 = i;
            dayPickingCards[i].setOnClickListener(v -> {
                if (alarmSettings.repeat.contains(daysOfWeek[i1])) {
                    ViewAnimationHelper.animateBackgroundDrawable(dayPickingTexts[i1], unselectedBackgroundDrawable);
                    TextViewAnimationHelper.animateTextColor(dayPickingTexts[i1], unselectedTextColor);
                    alarmSettings.repeat.remove(daysOfWeek[i1]);
                } else {
                    ViewAnimationHelper.animateBackgroundDrawable(dayPickingTexts[i1], selectedBackgroundDrawable);
                    TextViewAnimationHelper.animateTextColor(dayPickingTexts[i1], selectedTextColor);
                    alarmSettings.repeat.add(daysOfWeek[i1]);
                }

                repeatText.setText(alarmSettings.repeat.getInString(this));
                restartRunningTimer();
            });
        }
    }

    private void setAlarmSettingsRecyclerView() {
        ((RecyclerView) findViewById(R.id.alarm_settings_recycler_view)).setAdapter(new SettingsAdapter(this, List.of(
                new SettingsButtonView(
                        getString(R.string.ringtone),
                        "",
                        alarmSettings.ringtone.getInString(this),
                        this::createAlarmRingtoneChoiceDialog
                ),
                new SettingsButtonView(getString(R.string.description), "", alarmSettings.description, this::createDescriptionWritingDialog),
                new SettingsSwitchView(
                        getString(R.string.is_vibration),
                        "",
                        alarmSettings.isVibration,
                        () -> alarmSettings.isVibration = !alarmSettings.isVibration
                ),
                new SettingsSwitchView(
                        getString(R.string.is_removing_after_triggering),
                        "",
                        alarmSettings.isRemovingAfterTriggering,
                        () -> alarmSettings.isRemovingAfterTriggering = !alarmSettings.isRemovingAfterTriggering
                )
        )));
    }

    private void createAlarmRingtoneChoiceDialog(SettingsButtonView settingsButtonView, SettingsButtonViewHolder settingsButtonViewHolder) {
        if (isThereDialog()) return;

        Ringtone[] ringtones = new Ringtone[]{new WeatherRingtone(), new NatureRingtone(), new SeaRingtone(), new DreamsRingtone(),
                alarmSettings.ringtone instanceof CustomRingtone ? (CustomRingtone) alarmSettings.ringtone : new CustomRingtone(null)};

        setMediaData(ringtones, alarmSettings.ringtone, false);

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
                        alarmSettings.ringtone = ringtones[selectedMediaPlayerPosition];
                        updateSettingsChoice(settingsButtonView, settingsButtonViewHolder, alarmSettings.ringtone.getInString(this));
                    }
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .setOnDismissListener(dialog -> {
                    resetMediaData();
                    annulDialog();
                })
        );
    }

    private void restartRunningTimer() {
        alarmTimer.cancel();
        alarmTimer.start(this, alarmSettings, remainingTimeText);
    }

    private void createDescriptionWritingDialog(SettingsButtonView settingsViewWithButton, SettingsButtonViewHolder settingsButtonViewHolder) {
        if (isThereDialog()) return;

        // Setting max length to editText programmatically: editText.setFilters(new InputFilter[]{new InputFilter.LengthFilter(35)});.
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_text, null);

        ((TextInputLayout) view.findViewById(R.id.dialog_edit_text_layout)).setHint(getString(R.string.label_text));

        TextInputEditText descriptionEditText = view.findViewById(R.id.dialog_edit_text);
        descriptionEditText.setText(alarmSettings.description);

        setAndShowDialog(new AlertDialog.Builder(this, R.style.Dialog)
                .setTitle(alarmSettings.description.isEmpty() ? getString(R.string.add_alarm_label) : getString(R.string.change_alarm_label))
                .setView(view)
                .setPositiveButton(getString(R.string.OK), (dialog, which) -> {
                    alarmSettings.description = Objects.requireNonNull(descriptionEditText.getText()).toString().trim();
                    updateSettingsChoice(settingsViewWithButton, settingsButtonViewHolder, alarmSettings.description);
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .setOnDismissListener(dialog -> annulDialog())
        );
    }

    private void setOnCancelButtonClickListener() {
        findViewById(R.id.back_button).setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    private void setOnCompleteButtonClickListener() {
        findViewById(R.id.complete_button).setOnClickListener(v -> {
            ArrayList<Alarm> alarms = FileHelper.getAlarms(this);

            if (previousAlarmTime == null) {
                // If it is an addition of new alarm, check for max size of alarms.
                if (alarms != null && alarms.size() == AlarmsHelper.MAX_COUNT_OF_ALARMS) {
                    Toast.makeText(this, getString(R.string.alarm_limit_was_reached), Toast.LENGTH_SHORT).show();
                    return;
                }
            } else {
                // If it is an setting of existing alarm, check if it has been removed.
                boolean isAlarmWasRemoved = true;

                if (alarms != null) for (Alarm alarm : alarms)
                    if (alarm.alarmSettings.time.equals(previousAlarmTime)) {
                        isAlarmWasRemoved = false;
                        break;
                    }

                if (isAlarmWasRemoved) {
                    Toast.makeText(this, getString(R.string.settings_alarm_has_been_removed), Toast.LENGTH_SHORT).show();
                    setResult(RESULT_CANCELED);
                    finish();
                    return;
                }
            }

            if (!alarmSettings.time.equals(previousAlarmTime)) {
                // If it is an setting of existing alarm, it has not been removed and it has different time from the past,
                // check if it has the same time with another alarm.
                if (alarms != null) for (Alarm alarm : alarms)
                    if (alarm.alarmSettings.time.equals(alarmSettings.time)) {
                        Toast.makeText(this, getString(R.string.alarm_incorrect_time), Toast.LENGTH_SHORT).show();
                        return;
                    }
                // If it is an setting of existing alarm, it has not been removed, has different time from the past and has not the same time with
                // another alarm, check if it has the same time with another alarm from trash of alarms. If it has, remove another alarm from trash
                // of alarms.
                ArrayList<AlarmSettings> alarmsTrash = FileHelper.getAlarmTrash(this);
                if (alarmsTrash != null) {
                    for (int i = 0; i < alarmsTrash.size(); i++)
                        if (alarmsTrash.get(i).time.equals(alarmSettings.time)) {
                            alarmsTrash.remove(i);
                            break;
                        }

                    FileHelper.saveAlarmTrash(this, alarmsTrash);
                }
            }

            setResult(RESULT_OK, new Intent().putExtra(ALARM_SETTINGS_ACCESS, alarmSettings).putExtra(PREVIOUS_ALARM_TIME_ACCESS, previousAlarmTime));
            finish();
        });
    }

    private void registerChoosingAlarmRingtoneLauncher() {
        choosingAlarmRingtone = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result != null) if (result.getResultCode() == Activity.RESULT_OK) {
                Intent data = result.getData();
                if (data != null) {
                    Ringtone ringtone = new CustomRingtone(PathHelper.getPath(this, data.getData()));

                    if (FileCheckHelper.isRingtoneUriAMediaFile(this, ringtone)) {
                        alarmSettings.ringtone = ringtone;

                        if (ringtoneChoiceSettingsView != null && ringtoneChoiceSettingsViewHolder != null)
                            updateSettingsChoice(ringtoneChoiceSettingsView, ringtoneChoiceSettingsViewHolder,
                                    alarmSettings.ringtone.getInString(this));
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

        if (requestCode == READ_EXTERNAL_STORAGE_PERMISSION_CODE_FOR_CHOOSING_ALARM_RINGTONE
                && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED)
            choosingAlarmRingtone.launch(new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Audio.Media.EXTERNAL_CONTENT_URI));
    }

    @Override
    protected void onResume() {
        super.onResume();
        alarmTimer.start(this, alarmSettings, remainingTimeText);

        boolean is24HourFormat = DateFormat.is24HourFormat(this);
        if (is24HourFormat != this.is24HourFormat) setAlarmTimePicker(is24HourFormat);
    }

    @Override
    protected void onPause() {
        super.onPause();
        alarmTimer.cancel();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putSerializable(ALARM_SETTINGS_ACCESS, alarmSettings);
        outState.putSerializable(PREVIOUS_ALARM_TIME_ACCESS, previousAlarmTime);
        super.onSaveInstanceState(outState);
    }
}