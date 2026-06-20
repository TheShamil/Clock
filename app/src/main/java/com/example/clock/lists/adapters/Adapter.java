package com.example.clock.lists.adapters;

import android.content.Context;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public abstract class Adapter<ViewHolder extends RecyclerView.ViewHolder> extends RecyclerView.Adapter<ViewHolder> {
    protected final Context context;

    public Adapter(Context context) {
        this.context = context;
    }

    public int getItemCount(ArrayList<?> arrayList) {
        if (arrayList == null) return 0;
        return arrayList.size();
    }
}