package com.example.clock.others;

import java.io.Serializable;

public abstract class StateHaving implements Serializable {
    public State state;

    public StateHaving(State state) {
        this.state = state;
    }
}