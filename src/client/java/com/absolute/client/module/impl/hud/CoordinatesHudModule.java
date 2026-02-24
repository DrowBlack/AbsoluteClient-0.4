package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;
import java.awt.Color;

public class CoordinatesHudModule extends Module {
    private final ColorSetting bgColor = new ColorSetting("Background Color", new Color(10, 10, 10, 76).getRGB());
    private final NumberSetting bgAlpha = new NumberSetting("Transparency", 76, 0, 255, 1);
    private final ColorSetting textColor = new ColorSetting("Text Color", 0xFFFFFFFF);
    private final BooleanSetting useThemeColor = new BooleanSetting("Use Theme Color", false);
    private final BooleanSetting showDecimals = new BooleanSetting("Show Decimals", false);

    private int x = 5;
    private int y = 160;
    
    public CoordinatesHudModule() {
        super("Coordinates", "Shows XYZ coordinates", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(bgColor);
        addSetting(bgAlpha);
        addSetting(textColor);
        addSetting(useThemeColor);
        addSetting(showDecimals);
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
        
        String value;
        if (showDecimals.getValue()) {
            value = String.format("%.1f, %.1f, %.1f", xAnim, yAnim, zAnim);
        } else {
            value = String.format("%d, %d, %d", (int)xAnim, (int)yAnim, (int)zAnim);
        }
        
        int valueW = RenderUtil2.getTextWidth(value);
        int panelWidth = valueW + 8;
        int panelHeight = 15;
        
        // Background
        int baseBgInt = bgColor.getRGB();
        int alphaValue = (int)bgAlpha.getValue().doubleValue();
        Color base = new Color(baseBgInt);
        int bg = new Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue).getRGB();
        
        int displayColor = useThemeColor.getValue() ? 
            com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : 
            textColor.getRGB();
        
        float textY = this.y + (panelHeight - RenderUtil2.getFontHeight()) / 2f + 0.5f;
        
        RenderUtil2.drawRoundedRect(context, this.x, this.y, panelWidth, panelHeight, 4, bg);
        RenderUtil2.drawText(context, value, this.x + 4, textY, displayColor, false);
        
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        context.getMatrices().pop();
    }
    
    public int getWidth() { return 150; }
    public int getHeight() { return 20; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 160; }
}
