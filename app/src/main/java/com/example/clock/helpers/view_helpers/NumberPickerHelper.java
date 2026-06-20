package com.example.clock.helpers.view_helpers;

import android.widget.NumberPicker;

import java.util.Locale;

public class NumberPickerHelper {
    public static void setTimeNumberPicker(NumberPicker numberPicker, int startValue, int endValue, int selectedValue) {
        String[] values = new String[endValue - startValue + 1];

        for (int i = 0, value = startValue; i < values.length && value <= endValue; i++, value++)
            values[i] = String.format(Locale.getDefault(), "%02d", value);

        String selectedValueInString = String.format(Locale.getDefault(), "%02d", selectedValue);

        for (int i = 0; i < values.length; i++)
            if (values[i].equals(selectedValueInString)) {
                setNumberPicker(numberPicker, values, i);
                break;
            }
    }

    public static void setNumberPicker(NumberPicker numberPicker, String[] values, int selectedValueIndex) {
        numberPicker.setDisplayedValues(null);
        numberPicker.setMinValue(0);
        numberPicker.setMaxValue(values.length - 1);
        numberPicker.setValue(selectedValueIndex);
        numberPicker.setDisplayedValues(values);
        numberPicker.setDescendantFocusability(NumberPicker.FOCUS_BLOCK_DESCENDANTS);
    }
}