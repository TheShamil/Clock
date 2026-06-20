package com.example.clock.others.others.ringtones;

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;

import java.io.Serializable;

public abstract class ContextRingtone extends Ringtone implements Serializable {
    public ContextRingtone(String ringtoneResource) {
        super(ringtoneResource);
    }

    @Override
    public Uri getRingtoneResourceUri(Context context) {
        return Uri.parse(ContentResolver.SCHEME_ANDROID_RESOURCE + "://" + context.getPackageName() + "/raw/" + ringtoneResource);
    }
}