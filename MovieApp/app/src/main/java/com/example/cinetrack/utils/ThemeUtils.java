package com.example.cinetrack.utils;

import androidx.appcompat.app.AppCompatDelegate;

public class ThemeUtils {
    public static void applyTheme(boolean isDark) {
        AppCompatDelegate.setDefaultNightMode(
            isDark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
    }
}
