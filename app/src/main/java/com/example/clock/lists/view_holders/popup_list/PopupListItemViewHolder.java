package com.example.clock.lists.view_holders.popup_list;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clock.R;

public class PopupListItemViewHolder extends RecyclerView.ViewHolder {
    public final TextView text;
    public final AppCompatImageView icon;

    public PopupListItemViewHolder(@NonNull View itemView) {
        super(itemView);
        text = itemView.findViewById(R.id.popup_list_item_text);
        icon = itemView.findViewById(R.id.popup_list_item_icon);
    }
}