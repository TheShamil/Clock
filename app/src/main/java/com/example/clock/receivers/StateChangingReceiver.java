package com.example.clock.receivers;

public abstract class StateChangingReceiver extends Receiver {
    public static final String START_ACTION = "START_ACTION", PAUSE_ACTION = "PAUSE_ACTION", STOP_ACTION = "STOP_ACTION";

    @Override
    protected boolean isActionFalse(String action) {
        return !action.equals(START_ACTION) && !action.equals(PAUSE_ACTION) && !action.equals(STOP_ACTION);
    }
}