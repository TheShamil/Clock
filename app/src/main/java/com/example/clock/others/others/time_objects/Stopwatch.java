package com.example.clock.others.others.time_objects;

import com.example.clock.others.State;
import com.example.clock.others.StateHaving;
import com.example.clock.others.others.Time;

import java.io.Serializable;

public class Stopwatch extends StateHaving implements Serializable {
    public final Time elapsedTime;

    public Stopwatch(Time elapsedTime, State state) {
        super(state);
        this.elapsedTime = new Time(elapsedTime);
    }
}