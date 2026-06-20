package com.example.clock.fragments;

import android.content.Context;

import androidx.fragment.app.Fragment;

import com.example.clock.interfaces.ActionButtonsGetter;
import com.example.clock.interfaces.FragmentReplacer;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public abstract class PageFragment extends Fragment {
    public static Map<Integer, Boolean> isFragmentReadyToReplaceAnother = new HashMap<>() {{
        put(11, true);
        put(21, true);
        put(22, true);
        put(31, true);
        put(32, true);
    }};
    protected static Map<Integer, Boolean> doesFragmentNeedToReplaceAnother = new HashMap<>() {{
        put(11, false);
        put(21, false);
        put(22, false);
        put(31, false);
        put(32, false);
    }};
    protected static Map<Integer, Integer> matchingIdOfReplaceableFragment = new HashMap<>() {{
        put(11, null);
        put(21, 22);
        put(22, 21);
        put(31, 32);
        put(32, 31);
    }};

    public final int PAGE_ID;

    protected FloatingActionButton[] actionButtons;

    public PageFragment(int pageId) {
        PAGE_ID = pageId;
    }

    protected void getActionButtons(Context context) {
        actionButtons = ((ActionButtonsGetter) context).getActionButtons(PAGE_ID);
    }

    protected void replaceFragment(Context context, PageFragment newFragment) {
        for (FloatingActionButton actionButton : actionButtons) actionButton.setEnabled(false);

        if (Boolean.TRUE.equals(isFragmentReadyToReplaceAnother.get(newFragment.PAGE_ID))) ((FragmentReplacer) context).replace(PAGE_ID, newFragment);
        else doesFragmentNeedToReplaceAnother.put(newFragment.PAGE_ID, true);
    }

    @Override
    public void onDetach() {
        for (FloatingActionButton actionButton : actionButtons) actionButton.setOnClickListener(null);

        isFragmentReadyToReplaceAnother.put(PAGE_ID, true);

        if (Boolean.TRUE.equals(doesFragmentNeedToReplaceAnother.get(PAGE_ID))) {
            doesFragmentNeedToReplaceAnother.put(PAGE_ID, false);
            ((FragmentReplacer) requireContext()).replace(Objects.requireNonNull(matchingIdOfReplaceableFragment.get(PAGE_ID)),
                    getNewInstanceToReplaceAnotherFragment());
        }

        super.onDetach();
    }

    public abstract int[] getActionButtonIds();

    protected abstract PageFragment getNewInstanceToReplaceAnotherFragment();

    public void resume() {
    }

    public void pause() {
    }
}