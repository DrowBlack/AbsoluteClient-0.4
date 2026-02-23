package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.util.math.Vec3d;

/**
 * Atmosphere Module - AbsoluteClient 1.21.4
 * Premium environment, time, fog, and weather controller.
 */
public class Atmosphere extends Module {

    private static Atmosphere instance;

    // Theme Settings
    private final ModeSetting dimensionTheme = new ModeSetting("Theme", "Custom",
            "Custom", "Overworld", "Nether", "End", "Starry Horizon", "Blood Moon", "Abyssal Void");

    // Time Changer
    public final BooleanSetting customTime = new BooleanSetting("Custom Time", true);
    public final NumberSetting timeOfDay = new NumberSetting("Time of Day", 18000, 0, 24000, 100);

    // Fog Control
    public final BooleanSetting modifyFog = new BooleanSetting("Modify Fog", true);
    private final ColorSetting customFogColor = new ColorSetting("Fog Color", 0xFF1E1E2E);
    public final NumberSetting fogStart = new NumberSetting("Fog Start", 1.5, 0.0, 10.0, 0.1);
    public final NumberSetting fogEnd = new NumberSetting("Fog End", 3.0, 0.1, 10.0, 0.1);

    // Weather & Sky Control
    public final BooleanSetting modifyWeather = new BooleanSetting("Modify Weather", true);
    private final ColorSetting weatherTint = new ColorSetting("Weather Tint", 0xFF5B607A);
    public final NumberSetting starBrightness = new NumberSetting("Star Brightness", 2.0, 0.0, 5.0, 0.1);

    public Atmosphere() {
        super("Atmosphere", "Controls time, weather, stars, and fog using premium shader hooks.", Category.RENDER, 0);

        addSetting(dimensionTheme);
        addSetting(customTime);
        addSetting(timeOfDay);
        addSetting(modifyFog);
        addSetting(customFogColor);
        addSetting(fogStart);
        addSetting(fogEnd);
        addSetting(modifyWeather);
        addSetting(weatherTint);
        addSetting(starBrightness);

        // UI Görünürlük Ayarları
        timeOfDay.setVisible(customTime::getValue);
        customFogColor.setVisible(() -> modifyFog.getValue() && dimensionTheme.getValue().equals("Custom"));
        fogStart.setVisible(modifyFog::getValue);
        fogEnd.setVisible(modifyFog::getValue);
        weatherTint.setVisible(modifyWeather::getValue);

        instance = this;
    }

    public static Atmosphere getInstance() {
        return instance;
    }

    public int getFogColor() {
        if (!modifyFog.getValue()) return -1;
        String theme = dimensionTheme.getValue();
        switch (theme) {
            case "Nether": return 0xFF330000;
            case "End": return 0xFF110022;
            case "Starry Horizon": return 0xFF050510;
            case "Blood Moon": return 0xFF4A0000;
            case "Abyssal Void": return 0xFF000000;
            case "Custom":
            default: return (255 << 24) | (customFogColor.getValue() & 0x00FFFFFF);
        }
    }

    public int getWeatherColor() {
        if (!modifyWeather.getValue()) return 0xFFFFFFFF;
        String theme = dimensionTheme.getValue();
        if (theme.equals("Blood Moon")) return 0xFFFF0000;
        if (theme.equals("Abyssal Void")) return 0xFF222222;
        return (255 << 24) | (weatherTint.getValue() & 0x00FFFFFF);
    }
}