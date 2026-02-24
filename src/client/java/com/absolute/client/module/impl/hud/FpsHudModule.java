package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;
import java.awt.Color;

public class FpsHudModule extends Module {
    private final ColorSetting backgroundColor;
    private final ColorSetting textColor;
    private final ColorSetting accentColor;
    private final ColorSetting gradientStartColor;
    private final ColorSetting gradientEndColor;
    private final BooleanSetting showLabel;
    private final BooleanSetting enableGlow;
    private final BooleanSetting enableShadow;
    private final BooleanSetting enablePulse;
    private final BooleanSetting enableBlur;
    private final BooleanSetting colorIndicator;
    private final BooleanSetting enableBorder;
    private final ModeSetting displayMode;
    private final ModeSetting borderStyle;
    private final ModeSetting colorMode;
    private final NumberSetting panelScale;
    private final NumberSetting cornerRadius;
    private final NumberSetting glowIntensity;
    
    private int x = 5;
    private int y = 5;
    
    private int lastFps = 0;
    private float smoothFps = 0;
    private float fadeAnimation = 0;
    
    public FpsHudModule() {
        super("FPS Counter", "Shows frames per second", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0x2D1A1A2E);
        this.textColor = new ColorSetting("Text Color", 0xFFE0E0E0);
        this.accentColor = new ColorSetting("Accent Color", 0xFF8B7FFF);
        this.gradientStartColor = new ColorSetting("Gradient Start", 0xFF8B7FFF);
        this.gradientEndColor = new ColorSetting("Gradient End", 0xFF00FFFF);
        this.showLabel = new BooleanSetting("Show Label", true);
        this.colorIndicator = new BooleanSetting("Color Indicator", true);
        this.enableGlow = new BooleanSetting("Enable Glow", false);
        this.enableShadow = new BooleanSetting("Enable Shadow", true);
        this.enablePulse = new BooleanSetting("Pulse Animation", false);
        this.enableBlur = new BooleanSetting("Blur Effect", false);
        this.enableBorder = new BooleanSetting("Enable Border", true);
        this.displayMode = new ModeSetting("Display Mode", "Glass", "Glass", "Modern", "Compact", "Minimal", "Classic");
        this.borderStyle = new ModeSetting("Border Style", "Solid", "Solid", "Gradient", "Glow", "None");
        this.colorMode = new ModeSetting("Color Mode", "Static", "Static", "Theme", "Gradient");
        this.panelScale = new NumberSetting("Panel Scale", 1.0, 0.5, 2.0, 0.1);
        this.cornerRadius = new NumberSetting("Corner Radius", 12, 0, 20, 1);
        this.glowIntensity = new NumberSetting("Glow Intensity", 15, 5, 30, 1);
        
        addSetting(displayMode);
        addSetting(panelScale);
        addSetting(cornerRadius);
        addSetting(colorMode);
        addSetting(showLabel);
        addSetting(colorIndicator);
        addSetting(backgroundColor);
        addSetting(textColor);
        addSetting(accentColor);
        addSetting(gradientStartColor);
        addSetting(gradientEndColor);
        addSetting(enableBorder);
        addSetting(borderStyle);
        addSetting(enableGlow);
        addSetting(glowIntensity);
        addSetting(enableShadow);
        addSetting(enablePulse);
        addSetting(enableBlur);
    }
    
    @Override
    public void onTick() {
        if (!isEnabled()) return;
        
        int currentFps = mc.getCurrentFps();
        
        if (lastFps != currentFps) {
            smoothFps += (currentFps - smoothFps) * 0.1f;
            lastFps = currentFps;
        }
        
        if (fadeAnimation < 1.0f) {
            fadeAnimation += 0.05f;
            if (fadeAnimation > 1.0f) fadeAnimation = 1.0f;
        }
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
        context.getMatrices().push();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        // Smooth FPS animation
        smoothFps += (mc.getCurrentFps() - smoothFps) * 0.05f;
        
        String value = Math.round(smoothFps) + " FPS";
        
        int valueW = RenderUtil2.getTextWidth(value);
        int panelWidth = valueW + 8;
        int panelHeight = 15;
        
        // Background
        int baseBgInt = backgroundColor.getRGB();
        int alphaValue = (baseBgInt >> 24) & 0xFF;
        Color bgBase = new Color(baseBgInt);
        int bg = new Color(bgBase.getRed(), bgBase.getGreen(), bgBase.getBlue(), alphaValue).getRGB();
        
        // Theme or accent color
        int displayColor = colorMode.getValue().equals("Theme") ? 
            com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : 
            accentColor.getRGB();
        
        float textY = y + (panelHeight - RenderUtil2.getFontHeight()) / 2f + 0.5f;
        
        RenderUtil2.drawRoundedRect(context, x, y, panelWidth, panelHeight, 4, bg);
        RenderUtil2.drawText(context, value, x + 4, textY, displayColor, false);
        
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        context.getMatrices().pop();
    }
    
    public int getWidth() { return 80; }
    public int getHeight() { return 15; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 5; }
}
