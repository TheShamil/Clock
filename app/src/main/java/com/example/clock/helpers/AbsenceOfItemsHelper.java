package com.example.clock.helpers;

import android.view.View;

import java.util.List;

public class AbsenceOfItemsHelper {
    public static void showAbsenceOfItems(View viewShowingAbsenceOfItems, List<?> list) {
        if (list == null || list.size() == 0) viewShowingAbsenceOfItems.setVisibility(View.VISIBLE);
        else viewShowingAbsenceOfItems.setVisibility(View.GONE);
    }
}