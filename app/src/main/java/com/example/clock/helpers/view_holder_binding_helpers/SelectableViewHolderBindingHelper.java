package com.example.clock.helpers.view_holder_binding_helpers;

import android.content.Context;
import android.widget.FrameLayout;

import androidx.appcompat.content.res.AppCompatResources;
import androidx.appcompat.widget.AppCompatImageView;

import com.example.clock.R;
import com.example.clock.helpers.animation_helpers.ViewAnimationHelper;

public class SelectableViewHolderBindingHelper {
    public static void bindSelectableViewHolder(Context context, boolean isItemSelected, FrameLayout itemRoot, AppCompatImageView itemSelectButton,
                                                boolean isItemSelectButtonDarkened, boolean isDimSelectorDarkened) {
        if (isItemSelected) {
            itemSelectButton.setImageResource(R.drawable.selected_circle);

            if (isDimSelectorDarkened) itemRoot.setForeground(AppCompatResources.getDrawable(context, R.drawable.selected_dark_dim_selector));
            else itemRoot.setForeground(AppCompatResources.getDrawable(context, R.drawable.selected_light_dim_selector));
        } else {
            if (isItemSelectButtonDarkened) itemSelectButton.setImageResource(R.drawable.unselected_circle_dark);
            else itemSelectButton.setImageResource(R.drawable.unselected_circle_light);

            if (isDimSelectorDarkened) itemRoot.setForeground(AppCompatResources.getDrawable(context, R.drawable.unselected_dark_dim_selector));
            else itemRoot.setForeground(AppCompatResources.getDrawable(context, R.drawable.unselected_light_dim_selector));
        }
        itemSelectButton.setTag(ViewAnimationHelper.ALPHA_TAG_KEY, 1F);
    }
}