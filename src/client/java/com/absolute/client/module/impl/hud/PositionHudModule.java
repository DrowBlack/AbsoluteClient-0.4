package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

public class PositionHudModule extends Module {
    private final ColorSetting color;
    private final com.absolute.client.settings.BooleanSetting useThemeColor;
    private int x = 10;
    private int y = 10;
    
    public PositionHudModule() {
        super("Position", "Shows your coordinates", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.color = new ColorSetting("Color", 0xFFFFFFFF);
        this.useThemeColor = new com.absolute.client.settings.BooleanSetting("Use Theme Color", false);
        addSetting(useThemeColor);
        addSetting(color);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled() || mc.player == null) return;
        
        double px = mc.player.getX();
        double py = mc.player.getY();
        double pz = mc.player.getZ();
        
        String text = String.format("X: %.1f Y: %.1f Z: %.1f", px, py, pz);
        int renderColor = useThemeColor.getValue() ? com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : color.getRGB();
        context.drawText(mc.textRenderer, text, x, y, renderColor, true);
    }
    
    public int getWidth() {
        String text = "X: 000.0 Y: 000.0 Z: 000.0";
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
    
    public int getDefaultX() { return 10; }
    public int getDefaultY() { return 10; }
}
