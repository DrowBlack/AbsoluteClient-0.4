package com.absolute.client.settings;

public class ColorSetting extends Setting<Integer> {
    public ColorSetting(String name, int color) {
        super(name, validateColor(color, name));
    }

    public int getRGB() {
        return value;
    }
    
    private boolean open = false;

    public void setColor(int color) {
        this.value = validateColor(color, name);
        onChange.run();
    }
    
    /**
     * Validates that a color value is within the valid 32-bit ARGB integer range.
     * Requirement 8.5: Color value validation
     * 
     * @param color The color value to validate
     * @param settingName The name of the setting (for logging purposes)
     * @return The validated color value (clamped if necessary)
     */
    private static int validateColor(int color, String settingName) {
        // In Java, int is always 32-bit, so any int value is technically valid
        // However, we should ensure the alpha channel is set if it's 0
        // and log a warning if the color appears invalid (e.g., alpha = 0 which would be invisible)
        
        int alpha = (color >> 24) & 0xFF;
        
        // If alpha is 0, the color would be completely transparent (invisible)
        // This is likely unintentional, so we log a warning
        if (alpha == 0) {
            System.err.println("ESP Color Validation Warning: Color for '" + settingName 
                + "' has alpha=0 (fully transparent). Setting alpha to 255 (fully opaque).");
            // Set alpha to 255 (fully opaque) by setting the top 8 bits
            color = color | 0xFF000000;
        }
        
        return color;
    }
    
    public boolean isOpen() { return open; }
    public void setOpen(boolean open) { this.open = open; }
}
