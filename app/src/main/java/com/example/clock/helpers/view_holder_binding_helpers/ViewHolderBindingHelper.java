package com.example.clock.helpers.view_holder_binding_helpers;

import android.view.View;
import android.widget.TextView;

public class ViewHolderBindingHelper {
    public static void bindViewHolderWithDisappearingTextView(TextView disappearingTextView, String text) {
        if (text.isEmpty()) disappearingTextView.setVisibility(View.GONE);
        else {
            disappearingTextView.setVisibility(View.VISIBLE);
            disappearingTextView.setText(text);
        }
    }
}