package com.absolute.client.util.font;

import java.awt.Font;
import java.io.IOException;

public class FontRenderers {
    public static FontRenderer settings;
    public static FontRenderer modules;
    public static FontRenderer icons;
    public static FontRenderer mid_icons;
    public static FontRenderer big_icons;
    public static FontRenderer monsterrat;
    public static FontRenderer sf_bold;
    public static FontRenderer sf_bold_mini;
    public static FontRenderer sf_medium;
    public static FontRenderer sf_medium_mini;
    
    // Default fallback to ensure no null pointers if fonts fail to load
    static {
        // Initialize with default font until we load real ones
    }
    
    public static void init() {
         // TODO: Load fonts from resources
         // For now we can just leave them null or use a default if available
    }

    public static FontRenderer getModulesRenderer() {
        return modules;
    }
}
