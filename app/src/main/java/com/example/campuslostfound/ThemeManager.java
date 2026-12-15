package com.example.campuslostfound;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public class ThemeManager {

    private static final String PREFS_NAME = "CampusLostFoundSettings";
    private static final String THEME_KEY = "app_theme";

    public static void applySavedTheme(Context context) {
        SharedPreferences preferences =
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        boolean isDarkMode = preferences.getBoolean(THEME_KEY, false);

        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_NO);
        }
    }

    public static void toggleTheme(Context context) {
        SharedPreferences preferences =
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        boolean isDarkMode = preferences.getBoolean(THEME_KEY, false);

        preferences.edit()
                .putBoolean(THEME_KEY, !isDarkMode)
                .apply();

        applySavedTheme(context);
    }

    public static boolean isDarkMode(Context context) {
        SharedPreferences preferences =
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        return preferences.getBoolean(THEME_KEY, false);
    }
}
