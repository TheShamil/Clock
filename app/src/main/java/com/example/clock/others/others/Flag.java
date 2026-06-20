package com.example.clock.others.others;

import java.io.Serializable;

public class Flag implements Serializable {
    public final Time commonElapsedTime, elapsedTimeFromPreviousFlag;

    public Flag(Time commonElapsedTime, Time elapsedTimeFromPreviousFlag) {
        this.commonElapsedTime = new Time(commonElapsedTime);
        this.elapsedTimeFromPreviousFlag = new Time(elapsedTimeFromPreviousFlag);
    }
}