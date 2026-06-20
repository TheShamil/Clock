package com.example.clock.helpers.view_helpers;

import androidx.recyclerview.widget.RecyclerView;

public class RecyclerViewHelper {
    public static final String SCROLL_Y_ACCESS = "SCROLL_Y";

    public static void scrollY(RecyclerView recyclerView, int scrollY) {
        int currentScrollY = recyclerView.computeVerticalScrollOffset();
        recyclerView.post(() -> recyclerView.scrollBy(0, -currentScrollY + scrollY));
    }
}