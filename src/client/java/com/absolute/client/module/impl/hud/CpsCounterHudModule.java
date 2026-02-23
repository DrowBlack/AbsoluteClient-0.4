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

import java.util.ArrayList;
import java.util.List;

public class CpsCounterHudModule extends Module {
    private final ColorSetting backgroundColor;
    private final ColorSetting textColor;
    private final ColorSetting accentColor;
    private final ColorSetting gradientStartColor;
    private final ColorSetting gradientEndColor;
    private final BooleanSetting showBoth;
    private final BooleanSetting enableGlow;
    private final BooleanSetting enableShadow;
    private final BooleanSetting enablePulse;
    private final BooleanSetting enableBlur;
    private final BooleanSetting motionBlur;
    private final BooleanSetting enableBorder;
    private final ModeSetting displayMode;
    private final ModeSetting borderStyle;
    private final ModeSetting colorMode;
    private final NumberSetting panelScale;
    private final NumberSetting cornerRadius;
    private final NumberSetting glowIntensity;
    private final NumberSetting blurStrength;
    
    private int x = 5;
    private int y = 35;
    
    private final List<Long> leftClicks = new ArrayList<>();
    private final List<Long> rightClicks = new ArrayList<>();
    
    public CpsCounterHudModule() {
        super("CPS Counter", "Shows clicks per second", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0x2D1A1A2E);
        this.textColor = new ColorSetting("Text Color", 0xFFE0E0E0);
        this.accentColor = new ColorSetting("Accent Color", 0xFF8B7FFF);
        this.gradientStartColor = new ColorSetting("Gradient Start", 0xFF8B7FFF);
        this.gradientEndColor = new ColorSetting("Gradient End", 0xFF00FFFF);
        this.showBoth = new BooleanSetting("Show Both", true);
        this.enableGlow = new BooleanSetting("Enable Glow", false);
        this.enableShadow = new BooleanSetting("Enable Shadow", false);
        this.enablePulse = new BooleanSetting("Pulse Animation", false);
        this.enableBlur = new BooleanSetting("Blur Effect", false);
        this.motionBlur = new BooleanSetting("Motion Blur", false);
        this.enableBorder = new BooleanSetting("Enable Border", false);
        this.displayMode = new ModeSetting("Display Mode", "Glass", "Glass", "Modern", "Compact", "Minimal", "Classic");
        this.borderStyle = new ModeSetting("Border Style", "None", "Solid", "Gradient", "Glow", "None");
        this.colorMode = new ModeSetting("Color Mode", "Static", "Static", "Theme", "Gradient");
        this.panelScale = new NumberSetting("Panel Scale", 1.0, 0.5, 2.0, 0.1);
        this.cornerRadius = new NumberSetting("Corner Radius", 12, 0, 20, 1);
        this.glowIntensity = new NumberSetting("Glow Intensity", 15, 5, 30, 1);
        this.blurStrength = new NumberSetting("Blur Strength", 3, 1, 10, 1);
        
        addSetting(colorMode);
        addSetting(showBoth);
        addSetting(backgroundColor);
        addSetting(textColor);
        addSetting(accentColor);
    }
    
    @Override
    public void onTick() {
        if (!isEnabled()) return;
        
        long currentTime = System.currentTimeMillis();
        leftClicks.removeIf(time -> currentTime - time > 1000);
        rightClicks.removeIf(time -> currentTime - time > 1000);
    }
    
    public void onLeftClick() {
        if (isEnabled()) {
            leftClicks.add(System.currentTimeMillis());
        }
    }
    
    public void onRightClick() {
        if (isEnabled()) {
            rightClicks.add(System.currentTimeMillis());
        }
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
        context.getMatrices().push();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        int leftCps = leftClicks.size();
        int rightCps = rightClicks.size();
        
        if (showBoth.getValue()) {
            // Left CPS panel
            String leftLabel = "L ";
            String leftValue = leftCps + "";
            int leftLabelW = RenderUtil2.getTextWidth(leftLabel);
            int leftValueW = RenderUtil2.getTextWidth(leftValue);
            int leftPanelW = leftLabelW + leftValueW + 8;
            
            // Right CPS panel
            String rightLabel = "R ";
            String rightValue = rightCps + "";
            int rightLabelW = RenderUtil2.getTextWidth(rightLabel);
            int rightValueW = RenderUtil2.getTextWidth(rightValue);
            int rightPanelW = rightLabelW + rightValueW + 8;
            
            int panelHeight = 15;
            int gap = 3;
            
            // Background
            int baseBgInt = backgroundColor.getRGB();
            int alphaValue = (baseBgInt >> 24) & 0xFF;
            java.awt.Color bgBase = new java.awt.Color(baseBgInt);
            int bg = new java.awt.Color(bgBase.getRed(), bgBase.getGreen(), bgBase.getBlue(), alphaValue).getRGB();
            
            int displayColor = colorMode.getValue().equals("Theme") ? 
                com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : 
                accentColor.getRGB();
            
            float textY = y + (panelHeight - RenderUtil2.getFontHeight()) / 2f + 0.5f;
            
            // Left panel
            RenderUtil2.drawRoundedRect(context, x, y, leftPanelW, panelHeight, 4, bg);
            RenderUtil2.drawText(context, leftLabel, x + 4, textY, displayColor, false);
            RenderUtil2.drawText(context, leftValue, x + 4 + leftLabelW, textY, -1, false);
            
            // Right panel
            int rightX = x + leftPanelW + gap;
            RenderUtil2.drawRoundedRect(context, rightX, y, rightPanelW, panelHeight, 4, bg);
            RenderUtil2.drawText(context, rightLabel, rightX + 4, textY, displayColor, false);
            RenderUtil2.drawText(context, rightValue, rightX + 4 + rightLabelW, textY, -1, false);
        } else {
            // Single CPS panel
            String label = "cps ";
            String value = leftCps + "";
            int labelW = RenderUtil2.getTextWidth(label);
            int valueW = RenderUtil2.getTextWidth(value);
            int panelWidth = labelW + valueW + 8;
            int panelHeight = 15;
            
            int baseBgInt = backgroundColor.getRGB();
            int alphaValue = (baseBgInt >> 24) & 0xFF;
            java.awt.Color bgBase = new java.awt.Color(baseBgInt);
            int bg = new java.awt.Color(bgBase.getRed(), bgBase.getGreen(), bgBase.getBlue(), alphaValue).getRGB();
            
            int displayColor = colorMode.getValue().equals("Theme") ? 
                com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : 
                accentColor.getRGB();
            
            float textY = y + (panelHeight - RenderUtil2.getFontHeight()) / 2f + 0.5f;
            
            RenderUtil2.drawRoundedRect(context, x, y, panelWidth, panelHeight, 4, bg);
            RenderUtil2.drawText(context, label, x + 4, textY, displayColor, false);
            RenderUtil2.drawText(context, value, x + 4 + labelW, textY, -1, false);
        }
        
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        context.getMatrices().pop();
    }
    
    public int getWidth() { return 100; }
    public int getHeight() { return 15; }
    public int getX() { return x; }
    public int getY() { return y; }
    
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 50; }
}
