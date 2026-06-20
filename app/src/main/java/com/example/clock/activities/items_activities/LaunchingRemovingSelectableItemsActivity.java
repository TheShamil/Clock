package com.example.clock.activities.items_activities;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clock.helpers.selectable_item_helpers.RemovableItemsHelper;
import com.example.clock.helpers.view_helpers.RecyclerViewHelper;
import com.example.clock.others.Removable;

import java.util.ArrayList;

public abstract class LaunchingRemovingSelectableItemsActivity<Item extends Removable, Adapter extends RecyclerView.Adapter<?>>
        extends SelectableItemsActivity<Item, Adapter> {
    private ActivityResultLauncher<Intent> removingItems;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        registerRemovingItemsLauncher();
    }

    private void registerRemovingItemsLauncher() {
        removingItems = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result != null) {
                Intent data = result.getData();
                if (data != null) {
                    int scrollY = data.getIntExtra(RecyclerViewHelper.SCROLL_Y_ACCESS, -1);
                    if (scrollY != -1) RecyclerViewHelper.scrollY(itemsRecyclerView, scrollY);
                }

                if (result.getResultCode() == Activity.RESULT_OK) removeItems();
            }
        });
    }

    private void removeItems() {
        ArrayList<Item> items = getItems();
        if (items == null) return;

        RemovableItemsHelper.removeItems(items);

        saveItems(items);
    }

    @SuppressWarnings("SameParameterValue")
    protected void launchRemovingActivity(int selectedItemPosition,
                                          Class<? extends RemovingActivity<Item, ? extends RecyclerView.Adapter<?>>> removingActivityClass) {
        ArrayList<Item> items = getItemsWithChecking();
        if (items == null) return;

        RemovableItemsHelper.prepareBeforeRemovingItems(items, selectedItemPosition);

        saveItems(items);

        removingItems.launch(new Intent(this, removingActivityClass)
                .putExtra(RecyclerViewHelper.SCROLL_Y_ACCESS, itemsRecyclerView.computeVerticalScrollOffset()));
    }
}