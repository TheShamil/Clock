package com.example.clock.others.others.ringtones.ringtones;

import android.content.Context;

import com.example.clock.R;
import com.example.clock.others.others.ringtones.ContextRingtone;

import java.io.Serializable;

public class WeatherRingtone extends ContextRingtone implements Serializable {
    public WeatherRingtone() {
        super("weather");
    }

    @Override
    public String getInString(Context context) {
        return context.getString(R.string.weather_ringtone);
    }
}