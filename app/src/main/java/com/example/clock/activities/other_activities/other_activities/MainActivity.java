package com.example.clock.activities.other_activities.other_activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.example.clock.R;
import com.example.clock.activities.items_activities.alarm_trash.AlarmTrashActivity;
import com.example.clock.activities.items_activities.history.HistoryActivity;
import com.example.clock.activities.PopupActivity;
import com.example.clock.fragments.PageFragment;
import com.example.clock.fragments.alarm.AlarmPageFragment;
import com.example.clock.fragments.stopwatch.StopwatchDisabledPageFragment;
import com.example.clock.fragments.stopwatch.StopwatchEnabledPageFragment;
import com.example.clock.fragments.timer.TimerDisabledPageFragment;
import com.example.clock.fragments.timer.TimerEnabledPageFragment;
import com.example.clock.helpers.animation_helpers.ImageViewAnimationHelper;
import com.example.clock.helpers.animation_helpers.ViewAnimationHelper;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.interfaces.ActionButtonsGetter;
import com.example.clock.interfaces.FragmentReplacer;
import com.example.clock.lists.adapters.page_fragment.PagerAdapter;
import com.example.clock.lists.adapters.popup_list.PopupListAdapter;
import com.example.clock.lists.item_animators.MyItemAnimator;
import com.example.clock.others.State;
import com.example.clock.others.others.Time;
import com.example.clock.others.others.time_objects.Stopwatch;
import com.example.clock.others.others.time_objects.Timer;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.List;

public class MainActivity extends PopupActivity implements ActionButtonsGetter, FragmentReplacer {
    public static final String PAGE_FRAGMENT_POSITION_ACCESS = "PAGE_FRAGMENT_POSITION";
    public static final int ALARM_PAGE_FRAGMENT_POSITION = 0, STOPWATCH_PAGE_FRAGMENT_POSITION = 1, TIMER_PAGE_FRAGMENT_POSITION = 2;

    private static final String ALARM_PAGE_FRAGMENT_KEY = "ALARM_PAGE_FRAGMENT", STOPWATCH_PAGE_FRAGMENT_KEY = "STOPWATCH_PAGE_FRAGMENT",
            TIMER_PAGE_FRAGMENT_KEY = "TIMER_PAGE_FRAGMENT", CURRENT_TAB_ACCESS = "CURRENT_TAB";

    private ViewPager2 viewPager2;
    private PagerAdapter pagerAdapter;

    private ActivityResultLauncher<Intent> alarmsTrashActivityLauncher;

    private int currentTab;
    private boolean[] selectTabsWithAnimation, unselectTabsWithAnimation;

    private FloatingActionButton[][] actionButtons;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_activity);

        /*try {
            Class.forName("dalvik.system.CloseGuard")
                    .getMethod("setEnabled", boolean.class)
                    .invoke(null, true);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }*/

        findViewsById();

        registerAlarmsTrashActivityLauncher();

        setOnMenuButtonClickListener();

        setViewPager2(savedInstanceState);

        getData(getIntent(), savedInstanceState);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        getData(intent, null);
    }

    private void findViewsById() {
        viewPager2 = findViewById(R.id.view_pager_2);
    }

    private void registerAlarmsTrashActivityLauncher() {
        alarmsTrashActivityLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                result -> AlarmPageFragment.restoreAlarms(this, result));
    }

    private void setOnMenuButtonClickListener() {
        findViewById(R.id.menu_button).setOnClickListener(v -> {
            if (isTherePopup()) return;

            @SuppressLint("InflateParams") View popupWindowView = LayoutInflater.from(this).inflate(R.layout.popup_list_window, null);
            ((RecyclerView) popupWindowView.findViewById(R.id.popup_recycler_view)).setAdapter(new PopupListAdapter(this,
                            List.of(getString(R.string.alarm_trash), getString(R.string.history), getString(R.string.settings)),
                            (popupListItemViewHolder, position) -> {
                                switch (position) {
                                    case 0:
                                        AlarmPageFragment.prepareBeforeRestoringAlarms(this);
                                        alarmsTrashActivityLauncher.launch(new Intent(this, AlarmTrashActivity.class));
                                        break;
                                    case 1:
                                        startActivity(new Intent(this, HistoryActivity.class));
                                        break;
                                    case 2:
                                        startActivity(new Intent(this, SettingsActivity.class));
                                        break;
                                }
                            },
                            new int[]{R.drawable.removing, R.drawable.history, R.drawable.settings}
                    )
            );

            setPopup(new PopupWindow(popupWindowView, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true), () -> {
            });
            showPopupAsDropDown(v);
        });
    }

    private void setViewPager2(Bundle savedInstanceState) {
        RecyclerView recyclerView = (RecyclerView) viewPager2.getChildAt(0);

        recyclerView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        recyclerView.setItemAnimator(new MyItemAnimator());

        createFragments(savedInstanceState);
        setUpTabs(savedInstanceState);
    }

    private void createFragments(Bundle savedInstanceState) {
        FragmentManager fragmentManager = getSupportFragmentManager();

        PageFragment alarmPageFragment;
        PageFragment stopwatchPageFragment;
        PageFragment timerPageFragment;

        if (savedInstanceState == null) {
            alarmPageFragment = new AlarmPageFragment();
            stopwatchPageFragment = createStopwatchPageFragment();
            timerPageFragment = createTimerPageFragment();
        } else {
            alarmPageFragment = (PageFragment) fragmentManager.getFragment(savedInstanceState, ALARM_PAGE_FRAGMENT_KEY);
            if (alarmPageFragment == null) alarmPageFragment = new AlarmPageFragment();

            stopwatchPageFragment = (PageFragment) fragmentManager.getFragment(savedInstanceState, STOPWATCH_PAGE_FRAGMENT_KEY);
            if (stopwatchPageFragment == null) stopwatchPageFragment = createStopwatchPageFragment();

            timerPageFragment = (PageFragment) fragmentManager.getFragment(savedInstanceState, TIMER_PAGE_FRAGMENT_KEY);
            if (timerPageFragment == null) timerPageFragment = createTimerPageFragment();
        }

        pagerAdapter = new PagerAdapter(this, new PageFragment[]{alarmPageFragment, stopwatchPageFragment, timerPageFragment});
        viewPager2.setAdapter(pagerAdapter);
    }

    private PageFragment createStopwatchPageFragment() {
        Stopwatch stopwatch = FileHelper.getStopwatch(this, true);

        if (stopwatch == null || stopwatch.state == State.STOPPED) return new StopwatchDisabledPageFragment();
        else return new StopwatchEnabledPageFragment();
    }

    private PageFragment createTimerPageFragment() {
        Timer timer = FileHelper.getTimer(this, true);

        if (timer != null)
            if (timer.state == State.STOPPED) return TimerDisabledPageFragment.newInstance(timer.totalTime);
            else return new TimerEnabledPageFragment();
        else return TimerDisabledPageFragment.newInstance(new Time());
    }

    private void setUpTabs(Bundle savedInstanceState) {
        selectTabsWithAnimation = new boolean[]{false, true, true};
        unselectTabsWithAnimation = new boolean[]{true, true, true};

        if (savedInstanceState == null) {
            Intent intent = getIntent();
            if (intent != null) {
                int pageFragmentPosition = intent.getIntExtra(PAGE_FRAGMENT_POSITION_ACCESS, -1);
                if (pageFragmentPosition != -1 && pageFragmentPosition != 0) {
                    currentTab = pageFragmentPosition;
                    selectTabsWithAnimation[currentTab] = false;
                    unselectTabsWithAnimation[0] = false;
                }
            }
        } else {
            currentTab = savedInstanceState.getInt(CURRENT_TAB_ACCESS);
            if (currentTab != 0) {
                selectTabsWithAnimation[currentTab] = false;
                unselectTabsWithAnimation[0] = false;
            }
        }

        final int[] unselectedTabIconResources = new int[]{R.drawable.alarm, R.drawable.stopwatch, R.drawable.timer},
                selectedTabIconResources = new int[]{R.drawable.alarm_filled, R.drawable.stopwatch_filled, R.drawable.timer_filled};

        final AppCompatImageView[] tabIcons = new AppCompatImageView[3], tabBackgrounds = new AppCompatImageView[3];

        Resources resources = getResources();
        final int unselectedColor = resources.getColor(R.color.dark_gray), selectedColor = resources.getColor(R.color.blue);

        TypedValue tabBackgroundAlphaValue = new TypedValue();
        resources.getValue(R.integer.tab_background_alpha, tabBackgroundAlphaValue, true);
        final float selectedAlpha = tabBackgroundAlphaValue.getFloat(), unselectedAlpha = 0F;

        actionButtons = new FloatingActionButton[3][];
        for (int i = 0; i < actionButtons.length; i++) {
            int[] actionButtonIds = pagerAdapter.pageFragments[i].getActionButtonIds();
            actionButtons[i] = new FloatingActionButton[actionButtonIds.length];

            for (int j = 0; j < actionButtons[i].length; j++) actionButtons[i][j] = findViewById(actionButtonIds[j]);

            if (currentTab == i) for (int j = 0; j < actionButtons[i].length; j++) actionButtons[i][j].setVisibility(View.VISIBLE);
        }

        TabLayout tabLayout = findViewById(R.id.tab_layout);
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int position = tab.getPosition();

                if (selectTabsWithAnimation[position]) {
                    tabIcons[position].setImageResource(selectedTabIconResources[position]);

                    ImageViewAnimationHelper.animateImageColor(tabBackgrounds[position], selectedColor);
                    ViewAnimationHelper.animateAlpha(tabBackgrounds[position], selectedAlpha);

                    for (FloatingActionButton actionButton : actionButtons[position]) {
                        actionButton.setEnabled(true);
                        actionButton.show();
                    }
                } else {
                    if (currentTab == position) {
                        tabIcons[position].setImageResource(selectedTabIconResources[position]);

                        tabBackgrounds[position].setColorFilter(selectedColor);
                        tabBackgrounds[position].setTag(ImageViewAnimationHelper.IMAGE_COLOR_TAG_KEY, selectedColor);
                        tabBackgrounds[position].setAlpha(selectedAlpha);
                        tabBackgrounds[position].setTag(ViewAnimationHelper.ALPHA_TAG_KEY, selectedAlpha);

                        currentTab = -1;
                    }
                    selectTabsWithAnimation[position] = true;
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                int position = tab.getPosition();

                if (unselectTabsWithAnimation[position]) {
                    tabIcons[position].setImageResource(unselectedTabIconResources[position]);

                    ImageViewAnimationHelper.animateImageColor(tabBackgrounds[position], unselectedColor);
                    ViewAnimationHelper.animateAlpha(tabBackgrounds[position], unselectedAlpha);

                    for (FloatingActionButton actionButton : actionButtons[position]) {
                        actionButton.setEnabled(false);
                        actionButton.hide();
                    }

                    if (!selectTabsWithAnimation[position]) selectTabsWithAnimation[position] = true;
                } else unselectTabsWithAnimation[position] = true;
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
        new TabLayoutMediator(tabLayout, viewPager2, (@NonNull var tab, var position) -> {
            @SuppressLint("InflateParams") View tabView = LayoutInflater.from(this).inflate(R.layout.tab, null, false);

            tabIcons[position] = tabView.findViewById(R.id.tab_icon);
            tabIcons[position].setImageResource(unselectedTabIconResources[position]);

            tabBackgrounds[position] = tabView.findViewById(R.id.tab_background);
            tabBackgrounds[position].setTag(ImageViewAnimationHelper.IMAGE_COLOR_TAG_KEY, unselectedColor);
            tabBackgrounds[position].setTag(ViewAnimationHelper.ALPHA_TAG_KEY, unselectedAlpha);

            tab.setCustomView(tabView);
        }).attach();
    }

    private void getData(Intent intent, Bundle savedInstanceState) {
        if (savedInstanceState == null) {
            if (intent == null) return;

            int pageFragmentPosition = intent.getIntExtra(PAGE_FRAGMENT_POSITION_ACCESS, -1);
            if (pageFragmentPosition != -1) viewPager2.post(() -> viewPager2.setCurrentItem(pageFragmentPosition, false));
        }
    }

    @Override
    public FloatingActionButton[] getActionButtons(int pageId) {
        int position = getFragmentPositionById(pageId);
        if (position == -1) return null;

        return actionButtons[position];
    }

    @Override
    public void replace(int replaceableFragmentId, PageFragment newFragment) {
        int replaceableFragmentPosition = getFragmentPositionById(replaceableFragmentId);
        if (replaceableFragmentPosition == -1) return;

        PageFragment.isFragmentReadyToReplaceAnother.put(pagerAdapter.pageFragments[replaceableFragmentPosition].PAGE_ID, false);

        int currentFragmentPosition = viewPager2.getCurrentItem();

        currentTab = currentFragmentPosition;
        selectTabsWithAnimation[currentFragmentPosition] = false;

        boolean isCurrentFragmentReplacing = currentFragmentPosition == replaceableFragmentPosition;

        if (isCurrentFragmentReplacing) for (FloatingActionButton actionButton : actionButtons[replaceableFragmentPosition]) actionButton.hide();

        int[] actionButtonIds = newFragment.getActionButtonIds();
        actionButtons[replaceableFragmentPosition] = new FloatingActionButton[actionButtonIds.length];

        for (int i = 0; i < actionButtons[replaceableFragmentPosition].length; i++) {
            actionButtons[replaceableFragmentPosition][i] = findViewById(actionButtonIds[i]);
            if (isCurrentFragmentReplacing) {
                actionButtons[replaceableFragmentPosition][i].clearAnimation();
                actionButtons[replaceableFragmentPosition][i].setEnabled(true);
                actionButtons[replaceableFragmentPosition][i].show();
            }
        }

        pagerAdapter.replace(replaceableFragmentPosition, newFragment);
    }

    private int getFragmentPositionById(int pageId) {
        for (int i = 0; i < pagerAdapter.pageFragments.length; i++) if (pagerAdapter.pageFragments[i].PAGE_ID == pageId) return i;
        return -1;
    }

    @Override
    protected void onResume() {
        super.onResume();
        for (PageFragment pageFragment : pagerAdapter.pageFragments) if (pageFragment.isAdded()) pageFragment.resume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        for (PageFragment pageFragment : pagerAdapter.pageFragments) if (pageFragment.isAdded()) pageFragment.pause();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        FragmentManager fragmentManager = getSupportFragmentManager();

        if (pagerAdapter.pageFragments[0].isAdded())
            fragmentManager.putFragment(outState, ALARM_PAGE_FRAGMENT_KEY, pagerAdapter.pageFragments[0]);
        if (pagerAdapter.pageFragments[1].isAdded())
            fragmentManager.putFragment(outState, STOPWATCH_PAGE_FRAGMENT_KEY, pagerAdapter.pageFragments[1]);
        if (pagerAdapter.pageFragments[2].isAdded())
            fragmentManager.putFragment(outState, TIMER_PAGE_FRAGMENT_KEY, pagerAdapter.pageFragments[2]);

        outState.putInt(CURRENT_TAB_ACCESS, viewPager2.getCurrentItem());

        super.onSaveInstanceState(outState);
    }

    public static class RequestCodeHelper {
        public static final int DELAYED_ALARM_INFO_NOTIFICATION_HELPER_REQUEST_CODE = 0,
                NEXT_ALARM_INFO_NOTIFICATION_HELPER_REQUEST_CODE = 1,
                STARTED_ALARMS_INFO_NOTIFICATION_HELPER_REQUEST_CODE = 2,
                STOPWATCH_INFO_NOTIFICATION_HELPER_REQUEST_CODE = 3,
                TIMER_INFO_NOTIFICATION_HELPER_REQUEST_CODE = 4,
                ALARM_REQUEST_CODE = 5,
                DELAYED_ALARM_REQUEST_CODE = 6;
    }
}