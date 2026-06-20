package com.example.clock.helpers.selectable_item_helpers;

import java.util.ArrayList;

public class RestorableItemsHelper {
    public static <Restorable extends com.example.clock.others.Restorable> boolean areAllItemsSelected(ArrayList<Restorable> items) {
        boolean areAllItemsSelected = true;

        for (Restorable item : items)
            if (!item.isSelectedForRestoring) {
                areAllItemsSelected = false;
                break;
            }

        return areAllItemsSelected;
    }

    public static <Restorable extends com.example.clock.others.Restorable> void selectOrUnselectAllItems(ArrayList<Restorable> items) {
        boolean areAllItemsSelected = RestorableItemsHelper.areAllItemsSelected(items);

        for (Restorable item : items) item.isSelectedForRestoring = !areAllItemsSelected;
    }

    public static <Restorable extends com.example.clock.others.Restorable> void prepareBeforeRestoringItems(ArrayList<Restorable> items) {
        for (Restorable item : items) item.isSelectedForRestoring = false;
    }
}