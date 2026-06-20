package com.example.clock.lists.view_holders.flag;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.clock.R;

public class FlagViewHolder extends RecyclerView.ViewHolder {
    public final TextView positionText, elapsedTimeFromPreviousFlagText, commonElapsedTimeText;

    public FlagViewHolder(@NonNull View itemView) {
        super(itemView);
        positionText = itemView.findViewById(R.id.position_text);
        elapsedTimeFromPreviousFlagText = itemView.findViewById(R.id.elapsed_time_from_previous_flag_text);
        commonElapsedTimeText = itemView.findViewById(R.id.common_elapsed_time_text);
    }
}