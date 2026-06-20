package com.example.clock.activities.other_activities;

import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.Nullable;

import com.example.clock.lists.view_holders.settings.settings.SettingsButtonViewHolder;
import com.example.clock.lists.views.settings.settings.SettingsButtonView;
import com.example.clock.others.State;
import com.example.clock.others.others.ringtones.Ringtone;

import java.io.IOException;

public abstract class MediaActivity extends ActivityHavingSettings {
    protected MediaPlayer[] mediaPlayers;
    protected int selectedMediaPlayerPosition;
    protected State selectedMediaPlayerState;

    protected SettingsButtonView ringtoneChoiceSettingsView;
    protected SettingsButtonViewHolder ringtoneChoiceSettingsViewHolder;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initializeFields();
    }

    private void initializeFields() {
        selectedMediaPlayerPosition = -1;
    }

    protected final void setMediaData(Ringtone[] ringtones, Ringtone selectedRingtone, boolean needToRepeatRingtone) {
        setMediaPlayers(ringtones, needToRepeatRingtone);

        Class<?> selectedRingtoneClass = selectedRingtone.getClass();

        for (int i = 0; i < ringtones.length; i++)
            if (ringtones[i].getClass().equals(selectedRingtoneClass)) {
                selectedMediaPlayerPosition = i;
                break;
            }

        selectedMediaPlayerState = State.STOPPED;
    }

    private void setMediaPlayers(Ringtone[] ringtones, Boolean needToRepeatRingtone) {
        mediaPlayers = new MediaPlayer[ringtones.length];
        for (int i = 0; i < mediaPlayers.length; i++) mediaPlayers[i] = new MediaPlayer();

        for (int i = 0; i < mediaPlayers.length; i++)
            try {
                Uri ringtoneResourceUri = ringtones[i].getRingtoneResourceUri(this);
                if (ringtoneResourceUri != null) {
                    mediaPlayers[i].setDataSource(this, ringtoneResourceUri);
                    mediaPlayers[i].setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
                    mediaPlayers[i].setOnCompletionListener(mp -> {
                        mp.stop();
                        try {
                            mp.prepare();
                            mp.seekTo(0);
                            if (needToRepeatRingtone) mp.start();
                        } catch (IOException ignored) {
                        }
                        if (!needToRepeatRingtone) selectedMediaPlayerState = State.STOPPED;
                    });
                    mediaPlayers[i].prepare();
                } else {
                    mediaPlayers[i].reset();
                    mediaPlayers[i].release();
                    mediaPlayers[i] = null;
                }
            } catch (IOException exception) {
                mediaPlayers[i].reset();
                mediaPlayers[i].release();
                mediaPlayers[i] = null;
            }
    }

    protected final void resetMediaData() {
        resetMediaPlayers();
        selectedMediaPlayerPosition = -1;
        selectedMediaPlayerState = null;
    }

    private void resetMediaPlayers() {
        if (mediaPlayers[selectedMediaPlayerPosition] != null && selectedMediaPlayerState != State.STOPPED)
            mediaPlayers[selectedMediaPlayerPosition].stop();

        for (int i = 0; i < mediaPlayers.length; i++)
            if (mediaPlayers[i] != null) {
                mediaPlayers[i].reset();
                mediaPlayers[i].release();
                mediaPlayers[i] = null;
            }

        mediaPlayers = null;
    }

    protected final String[] getRingtonesInString(Ringtone[] ringtones) {
        final String[] ringtonesInString = new String[ringtones.length];

        for (int i = 0; i < ringtonesInString.length; i++) ringtonesInString[i] = ringtones[i].getInString(this);

        return ringtonesInString;
    }
}