package com.example.finalbuilding.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceManager {
    private static final String PREF_NAME = "BuildSmartPrefs";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_THEME_LIGHT = "theme_light";

    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;

    public PreferenceManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    public void setUsername(String username) {
        editor.putString(KEY_USERNAME, username);
        editor.apply();
    }

    public String getUsername() {
        return sharedPreferences.getString(KEY_USERNAME, "Guest User");
    }

    public void setLightTheme(boolean isLight) {
        editor.putBoolean(KEY_THEME_LIGHT, isLight);
        editor.apply();
    }

    public boolean isLightTheme() {
        return sharedPreferences.getBoolean(KEY_THEME_LIGHT, true);
    }
}
