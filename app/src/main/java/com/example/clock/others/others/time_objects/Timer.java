package com.example.clock.others.others.time_objects;

import com.example.clock.others.State;
import com.example.clock.others.StateHaving;
import com.example.clock.others.others.Time;

import java.io.Serializable;

public class Timer extends StateHaving implements Serializable {
    public final Time totalTime, remainingTime;

    public Timer(Time totalTime, State state) {
        super(state);
        this.totalTime = totalTime;
        this.remainingTime = new Time(totalTime);
    }

    public int getProgress() {
        // Find the share of the remaining time of the total time and express it in 120 parts (120, because this is the maximum number of segments
        // in progress bar).
        return (int) Math.ceil((double) remainingTime.getTimeInMillis() / totalTime.getTimeInMillis() * 120);
    }
}