package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;

public class Transform {
    public final static String APP_PREFERENCES = "AppPreferences";
    public final static String LOGIN = "login";
    public final static String PASSWORD = "password";

    public static int parseIntOrDefault(String text, int defaultVal) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException | NullPointerException e) {
            return defaultVal;
        }
    }

    public static void saveUser(Context context, String login, String password) {
        SharedPreferences mySharedPreferences = context.getSharedPreferences(APP_PREFERENCES, Context.MODE_PRIVATE);
        mySharedPreferences.edit()
                .putString(LOGIN, login)
                .putString(PASSWORD, password)
                .apply();
    }

    public static String getLogin(Context context) {
        SharedPreferences mySharedPreferences = context.getSharedPreferences(APP_PREFERENCES, Context.MODE_PRIVATE);
        return mySharedPreferences.getString(LOGIN, "");
    }

    public static String getPassword(Context context) {
        SharedPreferences mySharedPreferences = context.getSharedPreferences(APP_PREFERENCES, Context.MODE_PRIVATE);
        return mySharedPreferences.getString(PASSWORD, "");
    }

    public static void clearUser(Context context) {
        SharedPreferences mySharedPreferences = context.getSharedPreferences(APP_PREFERENCES, Context.MODE_PRIVATE);
        mySharedPreferences.edit().clear().apply();
    }
}
