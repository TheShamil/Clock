package com.example.clock.helpers.selectable_item_helpers;

import java.util.ArrayList;

public class RemovableItemsHelper {
    public static <Removable extends com.example.clock.others.Removable> boolean areAllItemsSelected(ArrayList<Removable> items) {
        boolean areAllItemsSelected = true;

        for (Removable item : items)
            if (!item.isSelectedForRemoving) {
                areAllItemsSelected = false;
                break;
            }

        return areAllItemsSelected;
    }

    public static <Removable extends com.example.clock.others.Removable> void selectOrUnselectAllItems(ArrayList<Removable> items) {
        boolean areAllItemsSelected = RemovableItemsHelper.areAllItemsSelected(items);

        for (Removable item : items) item.isSelectedForRemoving = !areAllItemsSelected;
    }

    public static <Removable extends com.example.clock.others.Removable> int getCountOfSelectedItems(ArrayList<Removable> items) {
        int countOfSelectedItems = 0;

        for (Removable item : items) if (item.isSelectedForRemoving) countOfSelectedItems++;

        return countOfSelectedItems;
    }

    public static <Removable extends com.example.clock.others.Removable> void prepareBeforeRemovingItems(ArrayList<Removable> items, int selectedItemPosition) {
        for (Removable item : items) item.isSelectedForRemoving = false;

        items.get(selectedItemPosition).isSelectedForRemoving = true;
    }

    public static <Removable extends com.example.clock.others.Removable> void removeItems(ArrayList<Removable> items) {
        for (int i = 0; i < items.size(); i++)
            if (items.get(i).isSelectedForRemoving) {
                items.remove(i);
                i--;
            }
    }
}