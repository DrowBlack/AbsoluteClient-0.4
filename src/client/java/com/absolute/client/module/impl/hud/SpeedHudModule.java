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

public class SpeedHudModule extends Module {
    private final ColorSetting bgColor = new ColorSetting("Background Color", new Color(10, 10, 10, 76).getRGB());
    private final NumberSetting bgAlpha = new NumberSetting("Transparency", 76, 0, 255, 1);
    private final ColorSetting textColor = new ColorSetting("Text Color", 0xFFFFFFFF);
    private final BooleanSetting useThemeColor = new BooleanSetting("Use Theme Color", false);
    private final BooleanSetting showKmh = new BooleanSetting("Show KM/H", false);
    
    private int x = 5;
    private int y = 100;
    private double lastX, lastZ;
    private double speed = 0;
    
    public SpeedHudModule() {
        super("Speed", "Shows movement speed", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(bgColor);
        addSetting(bgAlpha);
        addSetting(textColor);
        addSetting(useThemeColor);
        addSetting(showKmh);
    }
    
    @Override
    public void onTick() {
        if (!isEnabled() || mc.player == null) return;
        
        double deltaX = mc.player.getX() - lastX;
        double deltaZ = mc.player.getZ() - lastZ;
        
        double distance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
        speed = distance * 20; // blocks per second
        
        lastX = mc.player.getX();
        lastZ = mc.player.getZ();
    }
    
    private float speedAnim = 0;
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
        context.getMatrices().push();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        // Smooth animation
        speedAnim += (speed - speedAnim) * 0.05f;
        
        String value;
        if (showKmh.getValue()) {
            value = String.format("%.1f km/h", speedAnim * 3.6);
        } else {
            value = String.format("%.1f BPS", speedAnim);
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
        
        float textY = y + (panelHeight - RenderUtil2.getFontHeight()) / 2f + 0.5f;
        
        RenderUtil2.drawRoundedRect(context, x, y, panelWidth, panelHeight, 4, bg);
        RenderUtil2.drawText(context, value, x + 4, textY, displayColor, false);
        
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        context.getMatrices().pop();
    }
    
    public int getWidth() { return 100; }
    public int getHeight() { return 20; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 100; }
}
