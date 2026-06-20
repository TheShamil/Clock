package com.example.clock.others.others.ringtones.ringtones;

import android.content.Context;

import com.example.clock.R;
import com.example.clock.others.others.ringtones.FileRingtone;

import java.io.Serializable;

public class CustomRingtone extends FileRingtone implements Serializable {
    public CustomRingtone(String ringtonePath) {
        super(ringtonePath);
    }

    @Override
    public String getInString(Context context) {
        return context.getString(R.string.custom_ringtone);
    }
}