package com.example.catahome.Utils;

public class NumberFormatter {
    public static String formatNumber(int number) {
        if (number >= 1_000_000) {
            return String.format("%.1fM", number / 1_000_000.0); // Format as 1.2M
        } else if (number >= 1_000) {
            return String.format("%.1fK", number / 1_000.0); // Format as 12K
        } else {
            return String.valueOf(number); // No formatting needed
        }
    }
}

