package com.absolute.client.ui;

import java.util.*;

public class ThemeManager {
    private static final Map<String, Theme> themes = new LinkedHashMap<>();
    private static String currentTheme = "Dark";

    public static void registerTheme(Theme theme) {
        themes.put(theme.getName(), theme);
    }
    
    static {
        // Register default themes
        registerTheme(new Theme("Dark", 0xFF6C63FF, false));
        registerTheme(new Theme("Client Color", 0xFFFFFFFF, false)); // Placeholder color, will be overridden by customPrimaryColor
    }

    public static void applyTheme(String themeName) {
        if (themes.containsKey(themeName)) {
            currentTheme = themeName;
        }
    }

    public static Theme getCurrentTheme() {
        return themes.getOrDefault(currentTheme, themes.get("Dark"));
    }

    public static Theme getTheme(String themeName) {
        return themes.get(themeName);
    }

    private static int customPrimaryColor = 0xFF6C63FF; // Default accent

    public static void setPrimaryColor(int color) {
        customPrimaryColor = color;
        // Logic to update all modules capable of syncing could go here
        // or modules can poll getCurrentThemeColor() which we can redirect
    }

    public static int getCurrentThemeColor() {
        // If we want to support themes AND custom color
        // Let's say if Theme is "Custom", use customPrimaryColor
        // Or just return customPrimaryColor if set
        return customPrimaryColor;
    }

    public static List<String> getThemeNames() {
        return new ArrayList<>(themes.keySet());
    }

    public static void loadThemePreference(String savedTheme) {
        if (savedTheme != null && themes.containsKey(savedTheme)) {
            currentTheme = savedTheme;
        }
    }

    public static String getCurrentThemeName() {
        return currentTheme;
    }
}
