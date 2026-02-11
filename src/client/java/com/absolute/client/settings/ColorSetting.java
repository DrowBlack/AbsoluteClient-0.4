package com.absolute.client.settings;

public class ColorSetting extends Setting<Integer> {
    public ColorSetting(String name, int color) {
        super(name, color);
    }

    public int getRGB() {
        return value;
    }
    
    public void setColor(int color) {
        this.value = color;
        onChange.run();
    }
}
