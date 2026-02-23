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
    
    private float xAnim = 0, yAnim = 0, zAnim = 0;
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled() || mc.player == null) return;
        
        context.getMatrices().push();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        // Smooth animations
        float currentX = (float) mc.player.getX();
        float currentY = (float) mc.player.getY();
        float currentZ = (float) mc.player.getZ();
        
        xAnim += (currentX - xAnim) * 0.05f;
        yAnim += (currentY - yAnim) * 0.05f;
        zAnim += (currentZ - zAnim) * 0.05f;
        
        String label = "pos: ";
        String value = String.format("%.1f, %.1f, %.1f", xAnim, yAnim, zAnim);
        
        int labelW = com.absolute.client.util.RenderUtil2.getTextWidth(label);
        int valueW = com.absolute.client.util.RenderUtil2.getTextWidth(value);
        int panelWidth = labelW + valueW + 8;
        int panelHeight = 15;
        
        // Background
        int bg = new java.awt.Color(10, 10, 10, 76).getRGB();
        
        int displayColor = useThemeColor.getValue() ? 
            com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : 
            color.getRGB();
        
        float textY = y + (panelHeight - com.absolute.client.util.RenderUtil2.getFontHeight()) / 2f + 0.5f;
        
        com.absolute.client.util.RenderUtil2.drawRoundedRect(context, x, y, panelWidth, panelHeight, 4, bg);
        com.absolute.client.util.RenderUtil2.drawText(context, label, x + 4, textY, displayColor, false);
        com.absolute.client.util.RenderUtil2.drawText(context, value, x + 4 + labelW, textY, -1, false);
        
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        context.getMatrices().pop();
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
