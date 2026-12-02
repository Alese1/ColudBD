package com.example.myapplication;

public class Transform {
    public static int parseIntOrDefault(String text, int defaultVal) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }
}