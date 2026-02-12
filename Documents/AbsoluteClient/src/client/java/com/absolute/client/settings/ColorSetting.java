package com.absolute.client.settings;

public class ColorSetting extends Setting<Integer> {
    public ColorSetting(String name, int color) {
        super(name, color);
    }

    public int getRGB() {
        return value;
    }
    
    private boolean open = false;

    public void setColor(int color) {
        this.value = color;
        onChange.run();
    }
    
    public boolean isOpen() { return open; }
    public void setOpen(boolean open) { this.open = open; }
}
