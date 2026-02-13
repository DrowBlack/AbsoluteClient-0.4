package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

public class WatermarkHudModule extends Module {
    private final ColorSetting color;
    private final BooleanSetting useThemeColor;
    private final BooleanSetting showVersion;
    private final ModeSetting style;
    private int x = 5;
    private int y = 5;
    
    public WatermarkHudModule() {
        super("Watermark", "Shows client watermark", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.color = new ColorSetting("Color", 0xFFFFFFFF);
        this.useThemeColor = new BooleanSetting("Use Theme Color", false);
        this.showVersion = new BooleanSetting("Show Version", true);
        this.style = new ModeSetting("Style", "Simple", "Simple", "Fancy", "Minimal");
        
        addSetting(useThemeColor);
        addSetting(color);
        addSetting(showVersion);
        addSetting(style);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
        String text = "";
        String styleValue = style.getValue();
        
        if (styleValue.equals("Simple")) {
            text = "Absolute Client" + (showVersion.getValue() ? " v1.0" : "");
        } else if (styleValue.equals("Fancy")) {
            text = "§l§nAbsolute§r" + (showVersion.getValue() ? " §7v1.0" : "");
        } else if (styleValue.equals("Minimal")) {
            text = "AC" + (showVersion.getValue() ? " 1.0" : "");
        }
        
        int renderColor = useThemeColor.getValue() ? com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : color.getRGB();
        context.drawText(mc.textRenderer, text, x, y, renderColor, true);
    }
    
    public int getWidth() {
        String text = "Absolute Client v1.0";
        return mc.textRenderer.getWidth(text);
    }
    
    public int getHeight() {
        return mc.textRenderer.fontHeight;
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 5; }
}
