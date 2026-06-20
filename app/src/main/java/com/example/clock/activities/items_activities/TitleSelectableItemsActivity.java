package com.example.clock.activities.items_activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clock.R;
import com.example.clock.helpers.animation_helpers.ViewAnimationHelper;
import com.example.clock.helpers.view_helpers.RecyclerViewHelper;

import java.util.ArrayList;

public abstract class TitleSelectableItemsActivity<Item, Adapter extends RecyclerView.Adapter<?>> extends SelectableItemsActivity<Item, Adapter> {
    private TextView titleText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);

        findViewsById();
        getData(savedInstanceState);
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void findViewsById() {
        titleText = findViewById(R.id.title_text);
    }

    private void getData(Bundle savedInstanceState) {
        if (savedInstanceState == null) {
            Intent intent = getIntent();
            if (intent == null) return;

            int scrollY = intent.getIntExtra(RecyclerViewHelper.SCROLL_Y_ACCESS, -1);
            if (scrollY != -1) itemsRecyclerView.post(() -> itemsRecyclerView.scrollBy(0, scrollY));
        }
    }

    @Override
    protected final void setTitleText() {
    }

    @Override
    protected void setOnBackButtonClickListener() {
        findViewById(R.id.back_button).setOnClickListener(v -> {
            setScrollYToResult(RESULT_CANCELED);
            finish();
        });
    }

    @Override
    public void onBackPressed() {
        setScrollYToResult(RESULT_CANCELED);
        super.onBackPressed();
    }

    protected final void setScrollYToResult(int result) {
        setResult(result, new Intent().putExtra(RecyclerViewHelper.SCROLL_Y_ACCESS, itemsRecyclerView.computeVerticalScrollOffset()));
    }

    @Override
    protected final String getActivityTitle() {
        return null;
    }

    @Override
    protected void update(ArrayList<Item> items) {
        updateTitleText(items);
        super.update(items);
    }

    protected final void updateTitleText(ArrayList<Item> items) {
        titleText.setText(getString(R.string.count_of_selected_items, items == null ? 0 : getCountOfSelectedItems(items)));
    }

    @Override
    protected void handleSelectingOrUnselectingItem(ArrayList<Item> items, boolean isItemSelected, FrameLayout itemRoot,
                                                    AppCompatImageView itemSelectButton) {
        super.handleSelectingOrUnselectingItem(items, isItemSelected, itemRoot, itemSelectButton);
        updateTitleText(items);
    }

    @Override
    protected void handleSelectingOrUnselectingAllItems(ArrayList<Item> items) {
        super.handleSelectingOrUnselectingAllItems(items);
        updateTitleText(items);
    }

    @Override
    protected View.OnClickListener getActionButtonClickListener() {
        return v -> {
            ViewAnimationHelper.animateBounceClick(this, v);

            ArrayList<Item> items = getItemsWithChecking();
            if (items == null) return;

            if (getCountOfSelectedItems(items) > 0) {
                setScrollYToResult(RESULT_OK);
                finish();
            } else Toast.makeText(this, getTextAboutNeedToSelectItem(), Toast.LENGTH_SHORT).show();
        };
    }

    protected abstract int getCountOfSelectedItems(ArrayList<Item> items);

    protected abstract String getTextAboutNeedToSelectItem();
}