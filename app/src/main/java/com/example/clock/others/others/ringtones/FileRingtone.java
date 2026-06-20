package com.example.clock.others.others.ringtones;

import android.content.Context;
import android.net.Uri;

import java.io.File;
import java.io.Serializable;

public abstract class FileRingtone extends Ringtone implements Serializable {
    public FileRingtone(String ringtoneResource) {
        super(ringtoneResource);
    }

    @Override
    public Uri getRingtoneResourceUri(Context context) {
        if (ringtoneResource != null) return Uri.parse(new File(ringtoneResource).toString());
        else return null;
    }
}