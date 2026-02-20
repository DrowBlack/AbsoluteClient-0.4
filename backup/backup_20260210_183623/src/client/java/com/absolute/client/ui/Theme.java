package com.absolute.client.ui;

public class Theme {
    private final String name;
    private int primaryColor;
    private final boolean isAnimated;

    public Theme(String name, int primaryColor) {
        this(name, primaryColor, false);
    }

    public Theme(String name, int primaryColor, boolean isAnimated) {
        this.name = name;
        this.primaryColor = primaryColor;
        this.isAnimated = isAnimated;
    }

    public String getName() {
        return name;
    }

    public int getPrimaryColor() {
        return primaryColor;
    }

    public void setPrimaryColor(int color) {
        this.primaryColor = color;
    }

    public boolean isAnimated() {
        return isAnimated;
    }

    public int getAnimatedColor() {
        if (!isAnimated) return primaryColor;
        
        long time = System.currentTimeMillis() % 3000;
        float hue = (time / 3000f) * 360f;
        return hsvToRgb(hue, 1.0f, 1.0f) | 0xFF000000;
    }

    private static int hsvToRgb(float hue, float saturation, float value) {
        float c = value * saturation;
        float x = c * (1 - Math.abs((hue / 60f) % 2 - 1));
        float m = value - c;

        float r = 0, g = 0, b = 0;
        if (hue < 60) { r = c; g = x; b = 0; }
        else if (hue < 120) { r = x; g = c; b = 0; }
        else if (hue < 180) { r = 0; g = c; b = x; }
        else if (hue < 240) { r = 0; g = x; b = c; }
        else if (hue < 300) { r = x; g = 0; b = c; }
        else { r = c; g = 0; b = x; }

        return ((int)((r + m) * 255) << 16) | ((int)((g + m) * 255) << 8) | (int)((b + m) * 255);
    }
}
