package com.example.clock.activities.items_activities;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clock.R;
import com.example.clock.activities.PopupActivity;
import com.example.clock.helpers.AbsenceOfItemsHelper;
import com.example.clock.utilities.ChangeHandler;

import java.util.ArrayList;

public abstract class ItemsActivity<Item, Adapter extends RecyclerView.Adapter<?>> extends PopupActivity {
    protected RecyclerView itemsRecyclerView;
    protected Adapter itemsAdapter;

    private ViewGroup showingAbsenceOfItemsLayout;

    private ChangeHandler changeHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(getContentView());

        changeHandler = getChangeHandler();

        findViewsById();

        setShowingAbsenceOfItemsLayout();

        itemsAdapter = getItemsAdapter();

        setItemsRecyclerView();

        setTitleText();

        setOnBackButtonClickListener();
    }

    protected int getContentView() {
        return R.layout.items_activity;
    }

    private void findViewsById() {
        itemsRecyclerView = findViewById(R.id.items_recycler_view);
        showingAbsenceOfItemsLayout = findViewById(R.id.showing_absence_of_items_layout);
    }

    private void setShowingAbsenceOfItemsLayout() {
        ((AppCompatImageView) showingAbsenceOfItemsLayout.findViewById(R.id.showing_absence_of_items_foreground_icon))
                .setImageResource(getShowingAbsenceOfItemsForegroundIconResource());
        ((AppCompatImageView) showingAbsenceOfItemsLayout.findViewById(R.id.showing_absence_of_items_background_icon))
                .setImageResource(getShowingAbsenceOfItemsBackgroundIconResource());
        ((TextView) showingAbsenceOfItemsLayout.findViewById(R.id.showing_absence_of_items_text)).setText(getShowingAbsenceOfItemsText());
    }

    private void setItemsRecyclerView() {
        itemsRecyclerView.setAdapter(itemsAdapter);
    }

    protected void setTitleText() {
        ((TextView) findViewById(R.id.title_text)).setText(getActivityTitle());
    }

    protected void setOnBackButtonClickListener() {
        findViewById(R.id.back_button).setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        changeHandler.observeChange();
        update(getItems());
    }

    @Override
    protected void onPause() {
        super.onPause();
        changeHandler.removeChangeObserver();
    }

    protected final ArrayList<Item> getItemsWithChecking() {
        ArrayList<Item> items = getItems();
        if (items == null) {
            update(null);
            return null;
        } else if (items.size() == 0) return null;

        return items;
    }

    protected void update(ArrayList<Item> items) {
        updateItemsAdapter();
        AbsenceOfItemsHelper.showAbsenceOfItems(showingAbsenceOfItemsLayout, items);
    }

    @SuppressLint("NotifyDataSetChanged")
    protected final void updateItemsAdapter() {
        itemsAdapter.notifyDataSetChanged();
    }

    protected abstract ChangeHandler getChangeHandler();

    protected abstract int getShowingAbsenceOfItemsForegroundIconResource();

    protected abstract int getShowingAbsenceOfItemsBackgroundIconResource();

    protected abstract String getShowingAbsenceOfItemsText();

    protected abstract String getActivityTitle();

    protected abstract Adapter getItemsAdapter();

    protected abstract ArrayList<Item> getItems();

    protected abstract void saveItems(ArrayList<Item> items);
}