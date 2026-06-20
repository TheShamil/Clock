package com.example.clock.helpers;

import java.util.Locale;

public class StringHelper {
    public static String getIntegerInString(int integer) {
        return String.format(Locale.getDefault(), "%d", integer);
    }
}