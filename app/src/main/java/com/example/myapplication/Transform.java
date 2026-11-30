package com.example.myapplication;

public class Transform {
    /**
     * Безопасно переводит строку в число.
     * Если введено не число, возвращает значение по умолчанию.
     */
    public static int parseIntOrDefault(String text, int defaultNumber) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return defaultNumber;
        }
    }
}