package com.example.clock.others.others.ringtones;

import android.content.Context;
import android.net.Uri;

import java.io.Serializable;

public abstract class Ringtone implements Serializable {
    public final String ringtoneResource;

    public Ringtone(String ringtoneResource) {
        this.ringtoneResource = ringtoneResource;
    }

    public abstract Uri getRingtoneResourceUri(Context context);

    public abstract String getInString(Context context);
}