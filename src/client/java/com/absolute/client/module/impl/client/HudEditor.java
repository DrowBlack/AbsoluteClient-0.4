package com.absolute.client.module.impl.client;

import com.absolute.client.module.Module;
import com.absolute.client.module.Category;
import java.awt.Color;

public class HudEditor extends Module {
    
    // Hardcoded defaults from ThunderHack source
    // Updated default colors for high visibility
    public static Color hcolor1 = new Color(0, 255, 255); // Cyan
    public static Color acolor = new Color(255, 0, 255); // Magenta
    public static Color plateColor = new Color(0, 0, 0, 180); // Darker plate
    public static Color textColor = new Color(0xFFFFFFFF, true);
    
    // Settings
    public static int colorSpeed = 18;
    public static boolean glow = true;
    public static float hudRound = 4f;
    public static float alpha = 0.9f;
    public static float blend = 10f;
    public static float outline = 0.5f;
    public static float glow1 = 0.5f;
    
    private static HudEditor INSTANCE;

    public HudEditor() {
        super("HudEditor", "Global HUD settings", Category.CLIENT, 0);
        INSTANCE = this;
    }
    
    public static HudEditor get() {
        return INSTANCE;
    }

    public static Color getColor(int count) {
        // Simple gradient/cycle implementation for now to match default 'Sync' or 'Fade'
        // ThunderHack uses complex logic here, simplifying to primary color for now, 
        // or a simple interpolated color if we want to be fancy.
        // For now, return hcolor1 to ensure we at least get the correct base color.
        return hcolor1;
    }
    
    // Helper to get secondary color if needed
    public static Color getColor2(int count) {
        return acolor;
    }
}
