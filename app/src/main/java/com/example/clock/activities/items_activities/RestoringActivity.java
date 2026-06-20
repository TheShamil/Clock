package com.example.clock.activities.items_activities;

import android.view.View;
import android.widget.FrameLayout;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clock.R;
import com.example.clock.helpers.selectable_item_helpers.RestorableItemsHelper;
import com.example.clock.others.Restorable;

import java.util.ArrayList;

public abstract class RestoringActivity<Item extends Restorable, Adapter extends RecyclerView.Adapter<?>>
        extends LaunchingRemovingSelectableItemsActivity<Item, Adapter> {
    protected final void selectOrUnselectItem(int itemPosition, FrameLayout itemRoot, AppCompatImageView itemSelectButton) {
        ArrayList<Item> items = getItemsWithChecking();
        if (items == null) return;

        Item selectedItem = items.get(itemPosition);
        selectedItem.isSelectedForRestoring = !selectedItem.isSelectedForRestoring;

        handleSelectingOrUnselectingItem(items, selectedItem.isSelectedForRestoring, itemRoot, itemSelectButton);
    }

    @Override
    protected final int getActionButtonIconResource() {
        return R.drawable.restoring;
    }

    @Override
    protected final View.OnClickListener getSelectAllButtonClickListener() {
        return v -> {
            ArrayList<Item> items = getItemsWithChecking();
            if (items == null) return;

            RestorableItemsHelper.selectOrUnselectAllItems(items);

            handleSelectingOrUnselectingAllItems(items);
        };
    }

    @Override
    protected final boolean areAllItemsSelected(ArrayList<Item> items) {
        return RestorableItemsHelper.areAllItemsSelected(items);
    }
}