package com.absolute.client.module.impl;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.ui.ClickGUI;
import com.absolute.client.ui.Theme;
import com.absolute.client.ui.ThemeManager;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import org.lwjgl.glfw.GLFW;

public class ClickGuiModule extends Module {
    public static ModeSetting theme;
    public static ColorSetting activeColor;
    public static BooleanSetting snow;
    public static BooleanSetting particles;
    private static ClickGUI currentClickGUI;

    public ClickGuiModule() {
        super("ClickGUI", "Opens the Click GUI", Category.CLIENT, GLFW.GLFW_KEY_RIGHT_SHIFT);
        
        // Initialize themes
        ThemeManager.registerTheme(new Theme("Dark", 0xFF800080));      // Purple
        ThemeManager.registerTheme(new Theme("Light", 0xFFFFD700));     // Gold
        ThemeManager.registerTheme(new Theme("Rainbow", 0xFFFF00FF, true)); // Animated Rainbow
        ThemeManager.registerTheme(new Theme("Cyan", 0xFF00FFFF));      // Cyan
        ThemeManager.registerTheme(new Theme("Red", 0xFFFF0000));       // Red
        ThemeManager.registerTheme(new Theme("Green", 0xFF00FF00));     // Green
        ThemeManager.registerTheme(new Theme("Blue", 0xFF0000FF));      // Blue
        ThemeManager.registerTheme(new Theme("Orange", 0xFFFF8800));    // Orange
        ThemeManager.registerTheme(new Theme("Pink", 0xFFFF1493));      // Pink
        ThemeManager.registerTheme(new Theme("Lime", 0xFF00FF7F));      // Lime
        
        theme = new ModeSetting("Theme", "Dark", ThemeManager.getThemeNames().toArray(new String[0]));
        activeColor = new ColorSetting("Active Color", 0xFF800080); // Purple default
        snow = new BooleanSetting("Snow", false);
        particles = new BooleanSetting("Particles", false);
        
        addSetting(theme);
        addSetting(activeColor);
        addSetting(snow);
        addSetting(particles);
        
        // Listen for theme changes
        theme.setOnChange(() -> {
            String selectedTheme = theme.getValue();
            ThemeManager.applyTheme(selectedTheme);
            Theme t = ThemeManager.getCurrentTheme();
            activeColor.setColor(t.getPrimaryColor());
        });
        
        // Listen for snow changes
        snow.setOnChange(() -> {
            if (currentClickGUI != null) {
                currentClickGUI.setSnowEnabled(snow.getValue());
            }
        });
        
        // Listen for particles changes
        particles.setOnChange(() -> {
            if (currentClickGUI != null) {
                currentClickGUI.setParticlesEnabled(particles.getValue());
            }
        });
    }

    @Override
    public void onEnable() {
        if (mc.player != null) {
            // Apply current theme
            String selectedTheme = theme.getValue();
            ThemeManager.applyTheme(selectedTheme);
            Theme t = ThemeManager.getCurrentTheme();
            activeColor.setColor(t.getPrimaryColor());
            
            ClickGUI gui = new ClickGUI();
            currentClickGUI = gui;
            gui.setSnowEnabled(snow.getValue());
            gui.setParticlesEnabled(particles.getValue());
            mc.setScreen(gui);
        }
    }

    @Override
    public void onDisable() {
        if (mc.currentScreen instanceof ClickGUI) {
            mc.setScreen(null);
        }
        currentClickGUI = null;
    }
}
