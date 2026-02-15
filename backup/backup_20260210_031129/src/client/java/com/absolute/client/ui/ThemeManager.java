package com.absolute.client.ui;

import java.util.*;

public class ThemeManager {
    private static final Map<String, Theme> themes = new LinkedHashMap<>();
    private static String currentTheme = "Dark";

    public static void registerTheme(Theme theme) {
        themes.put(theme.getName(), theme);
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

    public static int getCurrentThemeColor() {
        Theme theme = getCurrentTheme();
        return theme.isAnimated() ? theme.getAnimatedColor() : theme.getPrimaryColor();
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
