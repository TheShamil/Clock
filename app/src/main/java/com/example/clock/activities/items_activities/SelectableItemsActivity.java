package com.example.clock.activities.items_activities;

import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;

import androidx.appcompat.content.res.AppCompatResources;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clock.R;
import com.example.clock.helpers.animation_helpers.ImageViewAnimationHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public abstract class SelectableItemsActivity<Item, Adapter extends RecyclerView.Adapter<?>> extends ItemsActivity<Item, Adapter> {
    private AppCompatImageView selectAllButton;

    @Override
    protected int getContentView() {
        return R.layout.selectable_items_activity;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        findViewsById();
        setActionButtonClickListener();
        setSelectAllButtonClickListener();
    }

    private void findViewsById() {
        selectAllButton = findViewById(R.id.select_all_button);
    }

    private void setActionButtonClickListener() {
        FloatingActionButton actionButton = findViewById(R.id.action_button);
        actionButton.setImageResource(getActionButtonIconResource());
        actionButton.setOnClickListener(getActionButtonClickListener());
    }

    private void setSelectAllButtonClickListener() {
        selectAllButton.setOnClickListener(getSelectAllButtonClickListener());
    }

    @Override
    protected void update(ArrayList<Item> items) {
        updateSelectAllButton(items);
        super.update(items);
    }

    protected final void updateSelectAllButton(ArrayList<Item> items) {
        if (items != null && items.size() != 0 && areAllItemsSelected(items))
            selectAllButton.setImageTintList(AppCompatResources.getColorStateList(this, R.color.blue));
        else selectAllButton.setImageTintList(null);
    }

    protected void handleSelectingOrUnselectingItem(ArrayList<Item> items, boolean isItemSelected, FrameLayout itemRoot,
                                                    AppCompatImageView itemSelectButton) {
        saveItems(items);

        if (isItemSelected) {
            ImageViewAnimationHelper.animateImageDrawable(itemSelectButton, R.drawable.selected_circle);

            if (isDimSelectorDarkened()) itemRoot.setForeground(AppCompatResources.getDrawable(this, R.drawable.selected_dark_dim_selector));
            else itemRoot.setForeground(AppCompatResources.getDrawable(this, R.drawable.selected_light_dim_selector));
        } else {
            if (isItemSelectButtonDarkened()) ImageViewAnimationHelper.animateImageDrawable(itemSelectButton, R.drawable.unselected_circle_dark);
            else ImageViewAnimationHelper.animateImageDrawable(itemSelectButton, R.drawable.unselected_circle_light);

            if (isDimSelectorDarkened()) itemRoot.setForeground(AppCompatResources.getDrawable(this, R.drawable.unselected_dark_dim_selector));
            else itemRoot.setForeground(AppCompatResources.getDrawable(this, R.drawable.unselected_light_dim_selector));
        }

        updateSelectAllButton(items);
    }

    protected void handleSelectingOrUnselectingAllItems(ArrayList<Item> items) {
        saveItems(items);

        updateItemsAdapter();
        updateSelectAllButton(items);
    }

    protected abstract int getActionButtonIconResource();

    protected abstract View.OnClickListener getActionButtonClickListener();

    protected abstract View.OnClickListener getSelectAllButtonClickListener();

    protected abstract boolean areAllItemsSelected(ArrayList<Item> items);

    protected abstract boolean isItemSelectButtonDarkened();

    protected abstract boolean isDimSelectorDarkened();
}