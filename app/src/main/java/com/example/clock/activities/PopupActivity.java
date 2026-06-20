package com.example.clock.activities;

import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.clock.helpers.animation_helpers.DimAnimationHelper;

public abstract class PopupActivity extends AppCompatActivity {
    private static final float DIM_AMOUNT = 0.3F;

    private ViewGroup root;
    private PopupWindow currentPopup;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        root = (ViewGroup) getWindow().getDecorView().getRootView();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isTherePopup()) currentPopup.dismiss();
    }

    public boolean isTherePopup() {
        return currentPopup != null;
    }

    public void setPopup(PopupWindow popup, PopupWindow.OnDismissListener onDismissListener) {
        currentPopup = popup;
        currentPopup.setBackgroundDrawable(new ColorDrawable());
        currentPopup.setOnDismissListener(() -> {
            onDismissListener.onDismiss();
            currentPopup = null;
            clearDim();
        });
    }

    public void showPopupAsDropDown(View anchor) {
        currentPopup.showAsDropDown(anchor, 0, -anchor.getHeight());
        applyDim();
    }

    public void showPopupAtCenterOfView(View popupView, View anchor) {
        int rootHeight = root.getHeight();

        popupView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        int popupHeight = popupView.getMeasuredHeight();

        int[] anchorLocation = new int[2];
        anchor.getLocationOnScreen(anchorLocation);

        int anchorLocationY = anchorLocation[1], anchorHeight = anchor.getHeight(),
                popupLocationYTop = anchorLocationY + anchorHeight / 2 - popupHeight / 2;

        if (popupLocationYTop < 0) popupLocationYTop = 0;

        int popupLocationYBottom = popupLocationYTop + popupHeight;

        if (popupLocationYBottom > rootHeight) {
            popupLocationYTop = rootHeight - popupHeight;
            if (popupLocationYTop < 0) popupLocationYTop = 0;
        }

        currentPopup.showAtLocation(anchor, Gravity.NO_GRAVITY, 0, popupLocationYTop);
        applyDim();
    }

    private void clearDim() {
        DimAnimationHelper.animateDim(root, 0);
    }

    private void applyDim() {
        DimAnimationHelper.animateDim(root, DIM_AMOUNT);
    }
}