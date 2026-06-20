package com.example.clock.others;

import java.io.Serializable;

public abstract class Restorable extends Removable implements Serializable {
    public boolean isSelectedForRestoring;
}