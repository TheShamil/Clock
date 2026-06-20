package com.example.clock.helpers.file_helpers;

import android.content.Context;
import android.media.MediaPlayer;

import com.example.clock.others.others.ringtones.Ringtone;

import java.io.IOException;

public class FileCheckHelper {
    public static boolean isRingtoneUriAMediaFile(Context context, Ringtone ringtone) {
        MediaPlayer mediaPlayer = new MediaPlayer();

        boolean isMediaFile = true;

        try {
            mediaPlayer.setDataSource(context, ringtone.getRingtoneResourceUri(context));
            mediaPlayer.prepare();
        } catch (IOException ex) {
            isMediaFile = false;
        }

        mediaPlayer.reset();
        mediaPlayer.release();

        return isMediaFile;
    }
}