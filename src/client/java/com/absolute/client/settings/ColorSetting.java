package com.absolute.client.settings;

import java.awt.Color;
import java.util.function.Supplier;

public class ColorSetting extends Setting<Integer> {
    public ColorSetting(String name, int color) {
        super(name, color);
    }
    
    public ColorSetting(String name, Color color) {
        super(name, color.getRGB());
    }

    @Override
    public ColorSetting setVisible(Supplier<Boolean> visible) {
        super.setVisible(visible);
        return this;
    }

    public int getRGB() {
        return value;
    }
    
    public Color getColor() {
        return new Color(value, true);
    }
    
    public void setColor(int color) {
        this.value = color;
        onChange.run();
    }
    
    public void setColor(Color color) {
        this.value = color.getRGB();
        onChange.run();
    }
}