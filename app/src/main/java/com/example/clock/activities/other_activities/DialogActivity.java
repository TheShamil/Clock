package com.example.clock.activities.other_activities;

import android.app.AlertDialog;
import android.app.Dialog;

import androidx.appcompat.app.AppCompatActivity;

public abstract class DialogActivity extends AppCompatActivity {
    private static final float DIM_AMOUNT = 0.37F;

    private Dialog currentDialog;

    @Override
    protected void onPause() {
        super.onPause();
        if (isThereDialog()) currentDialog.dismiss();
    }

    protected boolean isThereDialog() {
        return currentDialog != null;
    }

    protected void setAndShowDialog(AlertDialog.Builder builder) {
        currentDialog = builder.create();
        currentDialog.getWindow().setDimAmount(DIM_AMOUNT);
        currentDialog.show();
    }

    protected void annulDialog() {
        currentDialog = null;
    }
}