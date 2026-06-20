package com.example.clock.lists.adapters.settings;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.example.clock.lists.adapters.ValueAdapter;
import com.example.clock.lists.view_holders.settings.SettingsViewHolder;
import com.example.clock.lists.views.View;

import java.util.List;
import java.util.Objects;

public class SettingsAdapter extends ValueAdapter<SettingsViewHolder, View<? extends SettingsViewHolder>> {
    public SettingsAdapter(Context context, List<View<? extends SettingsViewHolder>> views) {
        super(context, views);
    }

    @Override
    public int getItemViewType(int position) {
        return values.get(position).getItemViewType();
    }

    @NonNull
    @Override
    public SettingsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return Objects.requireNonNull(SettingsViewHolder.create(LayoutInflater.from(context), parent, viewType));
    }

    @SuppressWarnings("unchecked")
    @Override
    public void onBindViewHolder(@NonNull SettingsViewHolder holder, int position) {
        ((View<SettingsViewHolder>) values.get(position)).onBindViewHolder(holder);
    }
}