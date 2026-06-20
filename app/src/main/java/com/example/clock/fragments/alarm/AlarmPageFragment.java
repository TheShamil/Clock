package com.example.clock.fragments.alarm;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clock.R;
import com.example.clock.activities.PopupActivity;
import com.example.clock.activities.items_activities.alarm.AlarmRemovingActivity;
import com.example.clock.activities.items_activities.alarm_trash.AlarmTrashActivity;
import com.example.clock.activities.other_activities.other_activities.AlarmSettingsActivity;
import com.example.clock.fragments.CommonPageFragment;
import com.example.clock.fragments.PageFragment;
import com.example.clock.helpers.AbsenceOfItemsHelper;
import com.example.clock.helpers.animation_helpers.ViewAnimationHelper;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.helpers.other_helpers.time_object_helpers.time_object_helpers.AlarmsHelper;
import com.example.clock.helpers.popup_helpers.alarm.AlarmPopupHelper;
import com.example.clock.helpers.selectable_item_helpers.RemovableItemsHelper;
import com.example.clock.helpers.selectable_item_helpers.RestorableItemsHelper;
import com.example.clock.helpers.view_helpers.RecyclerViewHelper;
import com.example.clock.helpers.view_holder_helpers.AlarmCommonViewHolderHelper;
import com.example.clock.lists.action_listeners.combinations.CheckAndLongClickAndClickListener;
import com.example.clock.lists.adapters.alarm.alarm.AlarmAdapter;
import com.example.clock.lists.edge_effect_factories.BounceEdgeEffectFactory;
import com.example.clock.lists.view_holders.alarm.alarm.AlarmViewHolder;
import com.example.clock.others.others.Time;
import com.example.clock.others.others.time_objects.Alarm;
import com.example.clock.others.others.time_objects.time_object_settings.AlarmSettings;
import com.example.clock.utilities.ChangeHandler;

import java.util.ArrayList;
import java.util.Collections;

public class AlarmPageFragment extends CommonPageFragment {
    private RecyclerView alarmRecyclerView;
    private LinearLayoutManager alarmLayoutManager;
    private AlarmAdapter alarmAdapter;

    private ViewGroup showingAbsenceOfItemsLayout;

    private ActivityResultLauncher<Intent> addingNewAlarm, settingExistingAlarm, removingAlarms;

    public AlarmPageFragment() {
        super(11);
    }

    public static void prepareBeforeRestoringAlarms(Context context) {
        ArrayList<AlarmSettings> alarmTrash = FileHelper.getAlarmTrash(context);
        if (alarmTrash != null) {
            RestorableItemsHelper.prepareBeforeRestoringItems(alarmTrash);
            FileHelper.saveAlarmTrash(context, alarmTrash);
        }
    }

    @SuppressWarnings("unchecked")
    public static void restoreAlarms(Context context, ActivityResult result) {
        if (result != null) if (result.getResultCode() == Activity.RESULT_OK) {
            Intent data = result.getData();
            if (data != null) {
                ArrayList<AlarmSettings> restoredAlarms =
                        (ArrayList<AlarmSettings>) data.getSerializableExtra(AlarmTrashActivity.RESTORED_ALARMS_ACCESS);
                if (restoredAlarms == null) return;

                AlarmsHelper.addAlarms(context, restoredAlarms);
            }
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.alarm_page_fragment, container, false);

        Context context = requireContext();

        getActionButtons(context);
        initializeFields();
        findViewsById(view);

        setShowingAbsenceOfItemsLayout();

        setOnAlarmAddButtonClickListener();

        setAlarmRecyclerView(context);

        registerAddingNewAlarmLauncher();
        registerSettingExistingAlarmLauncher();
        registerRemovingAlarmsLauncher();

        AbsenceOfItemsHelper.showAbsenceOfItems(showingAbsenceOfItemsLayout, FileHelper.getAlarms(context));

        return view;
    }

    private void initializeFields() {
        setChangeHandler(new ChangeHandler(this, action -> {
            if (!action.equals(ChangeHandler.ChangeActionHelper.ALARMS_CHANGE_ACTION)) return;

            update(FileHelper.getAlarms(requireContext()));
        }));
    }

    private void findViewsById(View view) {
        alarmRecyclerView = view.findViewById(R.id.alarm_recycler_view);
        showingAbsenceOfItemsLayout = view.findViewById(R.id.showing_absence_of_items_layout);
    }

    private void setShowingAbsenceOfItemsLayout() {
        ((AppCompatImageView) showingAbsenceOfItemsLayout.findViewById(R.id.showing_absence_of_items_foreground_icon))
                .setImageResource(R.drawable.absence_of_alarms_foreground);
        ((AppCompatImageView) showingAbsenceOfItemsLayout.findViewById(R.id.showing_absence_of_items_background_icon))
                .setImageResource(R.drawable.absence_of_alarms_background);
        ((TextView) showingAbsenceOfItemsLayout.findViewById(R.id.showing_absence_of_items_text)).setText(getString(R.string.absence_of_alarms));
    }

    private void setOnAlarmAddButtonClickListener() {
        // Launch setting activity for new alarm.
        actionButtons[0].setOnClickListener(v -> {
            Context context = requireContext();

            ViewAnimationHelper.animateBounceClick(context, v);

            addingNewAlarm.launch(new Intent(context, AlarmSettingsActivity.class));
        });
    }

    private void setAlarmRecyclerView(Context context) {
        alarmRecyclerView.setEdgeEffectFactory(new BounceEdgeEffectFactory());

        alarmLayoutManager = (LinearLayoutManager) alarmRecyclerView.getLayoutManager();

        alarmAdapter = new AlarmAdapter(context, new CheckAndLongClickAndClickListener<>() {
            // Start or cancel alarm.
            @Override
            public void onCheck(AlarmViewHolder viewHolder, int position) {
                Context context = requireContext();

                ArrayList<Alarm> alarms = getAlarmsWithChecking(context);
                if (alarms == null) return;

                Alarm alarm = alarms.get(position);

                Resources resources = getResources();
                int darkGrayColor = resources.getColor(R.color.dark_gray);

                if (alarm.isStarted(context, position)) {
                    alarm.createAndCancel(context, position);

                    viewHolder.alarmTimer.cancel();
                    viewHolder.setColorWithAnimation(darkGrayColor, resources.getColor(android.R.color.transparent),
                            resources.getColor(R.color.light_gray));
                } else {
                    alarm.createAndStart(context, position);

                    viewHolder.alarmTimer.start(context, alarm.alarmSettings, viewHolder.remainingTimeText);
                    viewHolder.setColorWithAnimation(resources.getColor(R.color.black), darkGrayColor, darkGrayColor);
                }

                AlarmsHelper.updateAlarms(context, alarms);
            }

            // Show more information about alarm.
            @Override
            public void onClick(AlarmViewHolder alarmViewHolder, int position) {
                PopupActivity popupActivity = (PopupActivity) requireActivity();

                if (popupActivity.isTherePopup()) return;

                ArrayList<Alarm> alarms = getAlarmsWithChecking(popupActivity);
                if (alarms == null) return;

                AlarmPopupHelper.showAlarmPopup(popupActivity, alarmViewHolder.itemView, alarms, position, settingExistingAlarm);
            }

            // Launch alarm removing activity.
            @Override
            public void onLongClick(int position) {
                Context context = requireContext();

                ArrayList<Alarm> alarms = getAlarmsWithChecking(context);
                if (alarms == null) return;

                RemovableItemsHelper.prepareBeforeRemovingItems(alarms, position);

                FileHelper.saveAlarms(context, alarms);

                removingAlarms.launch(new Intent(context, AlarmRemovingActivity.class)
                        .putExtra(RecyclerViewHelper.SCROLL_Y_ACCESS, alarmRecyclerView.computeVerticalScrollOffset()));
            }
        });
        alarmRecyclerView.setAdapter(alarmAdapter);
    }

    private void registerAddingNewAlarmLauncher() {
        addingNewAlarm = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result != null) if (result.getResultCode() == Activity.RESULT_OK) {
                Intent data = result.getData();
                if (data != null) {
                    AlarmSettings alarmSettings = (AlarmSettings) data.getSerializableExtra(AlarmSettingsActivity.ALARM_SETTINGS_ACCESS);
                    if (alarmSettings == null) return;

                    AlarmsHelper.addAlarms(requireContext(), Collections.singletonList(alarmSettings));
                }
            }
        });
    }

    private void registerSettingExistingAlarmLauncher() {
        settingExistingAlarm = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result != null) if (result.getResultCode() == Activity.RESULT_OK) {
                Intent data = result.getData();
                if (data != null) {
                    AlarmSettings alarmSettings = (AlarmSettings) data.getSerializableExtra(AlarmSettingsActivity.ALARM_SETTINGS_ACCESS);
                    if (alarmSettings == null) return;

                    Time previousAlarmTime = (Time) data.getSerializableExtra(AlarmSettingsActivity.PREVIOUS_ALARM_TIME_ACCESS);
                    if (previousAlarmTime == null) return;

                    AlarmsHelper.settingAlarm(requireContext(), alarmSettings, previousAlarmTime);
                }
            }
        });
    }

    private void registerRemovingAlarmsLauncher() {
        removingAlarms = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result != null) {
                Intent data = result.getData();
                if (data != null) {
                    int scrollY = data.getIntExtra(RecyclerViewHelper.SCROLL_Y_ACCESS, -1);
                    if (scrollY != -1) RecyclerViewHelper.scrollY(alarmRecyclerView, scrollY);
                }

                if (result.getResultCode() == Activity.RESULT_OK) AlarmsHelper.removeAlarms(requireContext());
            }
        });
    }

    @Override
    public int[] getActionButtonIds() {
        return new int[]{R.id.alarm_add_button};
    }

    @Override
    public PageFragment getNewInstanceToReplaceAnotherFragment() {
        return null;
    }

    @Override
    public void resume() {
        super.resume();

        update(FileHelper.getAlarms(requireContext()));
    }

    @Override
    public void pause() {
        super.pause();

        AlarmCommonViewHolderHelper.cancelAlarmTimersOfVisibleHolders(alarmLayoutManager, alarmRecyclerView);
    }

    private ArrayList<Alarm> getAlarmsWithChecking(Context context) {
        ArrayList<Alarm> alarms = FileHelper.getAlarms(context);
        if (alarms == null) {
            update(null);
            return null;
        } else if (alarms.size() == 0) return null;

        return alarms;
    }

    @SuppressLint("NotifyDataSetChanged")
    private void update(ArrayList<Alarm> alarms) {
        alarmAdapter.notifyDataSetChanged();
        AbsenceOfItemsHelper.showAbsenceOfItems(showingAbsenceOfItemsLayout, alarms);
    }
}