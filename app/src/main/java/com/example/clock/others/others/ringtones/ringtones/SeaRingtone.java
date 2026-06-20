package com.example.clock.others.others.ringtones.ringtones;

import android.content.Context;

import com.example.clock.R;
import com.example.clock.others.others.ringtones.ContextRingtone;

import java.io.Serializable;

public class SeaRingtone extends ContextRingtone implements Serializable {
    public SeaRingtone() {
        super("sea");
    }

    @Override
    public String getInString(Context context) {
        return context.getString(R.string.sea_ringtone);
    }
}