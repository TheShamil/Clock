package com.example.clock.lists.adapters.flag;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import com.example.clock.R;
import com.example.clock.helpers.StringHelper;
import com.example.clock.helpers.file_helpers.FileHelper;
import com.example.clock.lists.adapters.Adapter;
import com.example.clock.lists.view_holders.flag.FlagViewHolder;
import com.example.clock.others.others.Flag;

import java.util.ArrayList;

public class FlagAdapter extends Adapter<FlagViewHolder> {
    public FlagAdapter(Context context) {
        super(context);
    }

    @NonNull
    @Override
    public FlagViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new FlagViewHolder(LayoutInflater.from(context).inflate(R.layout.flag_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull FlagViewHolder holder, int position) {
        ArrayList<Flag> flags = FileHelper.getFlags(context);
        if (flags == null) return;

        Flag flag = flags.get(position);

        holder.positionText.setText(StringHelper.getIntegerInString(position + 1));
        holder.elapsedTimeFromPreviousFlagText.setText(context.getString(R.string.elapsed_time_from_previous_flag,
                flag.elapsedTimeFromPreviousFlag.getTimeInString6()));
        holder.commonElapsedTimeText.setText(flag.commonElapsedTime.getTimeInString6());
    }

    @Override
    public int getItemCount() {
        return getItemCount(FileHelper.getFlags(context));
    }
}