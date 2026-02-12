package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

public class FpsHudModule extends Module {
    private final ColorSetting color;
    private final com.absolute.client.settings.BooleanSetting useThemeColor;
    private int x = 10;
    private int y = 30;
    
    public FpsHudModule() {
        super("FPS", "Shows your FPS", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.color = new ColorSetting("Color", 0xFFFFFFFF);
        this.useThemeColor = new com.absolute.client.settings.BooleanSetting("Use Theme Color", false);
        addSetting(useThemeColor);
        addSetting(color);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
        int fps = mc.getCurrentFps();
        String text = "FPS: " + fps;
        int renderColor = useThemeColor.getValue() ? com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : color.getRGB();
        context.drawText(mc.textRenderer, text, x, y, renderColor, true);
    }
    
    public int getWidth() {
        String text = "FPS: 9999";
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
    public int getDefaultY() { return 30; }
}
