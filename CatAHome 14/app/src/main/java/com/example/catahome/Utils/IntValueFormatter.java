package com.example.catahome.Utils;
import com.github.mikephil.charting.formatter.ValueFormatter;

public class IntValueFormatter extends ValueFormatter {
    @Override
    public String getFormattedValue(float value) {
        // Convert the float value to an integer value and return it as a string
        return String.valueOf((int) value);
    }
}

