package com.example.clock.activities.items_activities;

import android.view.View;
import android.widget.FrameLayout;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clock.R;
import com.example.clock.helpers.selectable_item_helpers.RemovableItemsHelper;
import com.example.clock.others.Removable;

import java.util.ArrayList;

public abstract class RemovingActivity<Item extends Removable, Adapter extends RecyclerView.Adapter<?>>
        extends TitleSelectableItemsActivity<Item, Adapter> {
    protected final void selectOrUnselectItem(int itemPosition, FrameLayout itemRoot, AppCompatImageView itemSelectButton) {
        ArrayList<Item> items = getItemsWithChecking();
        if (items == null) return;

        Item selectedItem = items.get(itemPosition);
        selectedItem.isSelectedForRemoving = !selectedItem.isSelectedForRemoving;

        handleSelectingOrUnselectingItem(items, selectedItem.isSelectedForRemoving, itemRoot, itemSelectButton);
    }

    @Override
    protected final int getActionButtonIconResource() {
        return R.drawable.removing;
    }

    @Override
    protected final View.OnClickListener getSelectAllButtonClickListener() {
        return v -> {
            ArrayList<Item> items = getItemsWithChecking();
            if (items == null) return;

            RemovableItemsHelper.selectOrUnselectAllItems(items);

            handleSelectingOrUnselectingAllItems(items);
        };
    }

    @Override
    protected final boolean areAllItemsSelected(ArrayList<Item> items) {
        return RemovableItemsHelper.areAllItemsSelected(items);
    }

    @Override
    protected final int getCountOfSelectedItems(ArrayList<Item> items) {
        return RemovableItemsHelper.getCountOfSelectedItems(items);
    }

    @Override
    protected String getTextAboutNeedToSelectItem() {
        return getString(R.string.select_object_to_remove);
    }
}