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
    private float fadeAnimation = 0;
    
    // Motion blur trail
    private int lastX = 0, lastY = 0;
    private final List<int[]> positionTrail = new ArrayList<>();
    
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
        
        addSetting(displayMode);
        addSetting(panelScale);
        addSetting(cornerRadius);
        addSetting(colorMode);
        addSetting(showBoth);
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
        addSetting(blurStrength);
        addSetting(motionBlur);
    }
    
    @Override
    public void onTick() {
        if (!isEnabled()) return;
        
        long currentTime = System.currentTimeMillis();
        
        leftClicks.removeIf(time -> currentTime - time > 1000);
        rightClicks.removeIf(time -> currentTime - time > 1000);
        
        if (fadeAnimation < 1.0f) {
            fadeAnimation += 0.05f;
            if (fadeAnimation > 1.0f) fadeAnimation = 1.0f;
        }
        
        // Motion blur trail
        if (motionBlur.getValue()) {
            if (lastX != x || lastY != y) {
                positionTrail.add(new int[]{x, y, (int)(System.currentTimeMillis() % 10000)});
                lastX = x;
                lastY = y;
            }
            positionTrail.removeIf(pos -> System.currentTimeMillis() - pos[2] > 500);
        }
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
        
        int leftCps = leftClicks.size();
        int rightCps = rightClicks.size();
        
        switch (displayMode.getValue()) {
            case "Glass":
                renderGlass(context, leftCps, rightCps);
                break;
            case "Modern":
                renderModern(context, leftCps, rightCps);
                break;
            case "Compact":
                renderCompact(context, leftCps, rightCps);
                break;
            case "Minimal":
                renderMinimal(context, leftCps, rightCps);
                break;
            case "Classic":
                renderClassic(context, leftCps, rightCps);
                break;
        }
    }
    
    private void renderGlass(DrawContext context, int leftCps, int rightCps) {
        // Using mc.textRenderer
        
        float scale = panelScale.getValue().floatValue();
        int baseWidth = 120;
        int baseHeight = showBoth.getValue() ? 45 : 28;
        
        int width = (int)(baseWidth * scale);
        int height = (int)(baseHeight * scale);
        int radius = cornerRadius.getValue().intValue();
        
        // Glass panel background
        int colorInt = backgroundColor.getRGB();
        int alphaValue = (colorInt >> 24) & 0xFF;
        java.awt.Color base = new java.awt.Color(colorInt);
        java.awt.Color finalColor = new java.awt.Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);
        int accent = applyAlpha(getCpsColor(leftCps), fadeAnimation);
        int textCol = applyAlpha(textColor.getRGB(), fadeAnimation);
        
        // Glow effect
        if (enableGlow.getValue()) {
            int glowSize = glowIntensity.getValue().intValue();
            int glowColor = (accent & 0x00FFFFFF) | 0x30000000;
            RenderUtil2.drawGlowAnimation(context, x - 2, y - 2, width + 4, height + 4, glowSize, glowColor);
        }
        
        try {
            com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(
                context, x, y, width, height, radius, 
                finalColor, 8.0f, 1.0f
            );
        } catch (Exception e) {
            RenderUtil2.drawRoundedRect(context, x, y, width, height, radius, finalColor.getRGB());
        }
        
        // Border outline (NO left vertical bar)
        if (enableBorder.getValue() && !borderStyle.getValue().equals("None")) {
            switch (borderStyle.getValue()) {
                case "Solid":
                    RenderUtil2.drawRoundedRectOutline(context, x, y, width, height, radius, 1, applyAlpha(accent, 0.6f));
                    break;
                case "Gradient":
                    RenderUtil2.drawRoundedRectOutline(context, x, y, width, height, radius, 1, applyAlpha(accent, 0.8f));
                    break;
                case "Glow":
                    RenderUtil2.drawRoundedRectOutline(context, x - 1, y - 1, width + 2, height + 2, radius + 1, 1, applyAlpha(accent, 0.4f));
                    RenderUtil2.drawRoundedRectOutline(context, x, y, width, height, radius, 1, applyAlpha(accent, 0.8f));
                    break;
            }
        }
        
        // Content
        int contentX = x + (int)(10 * scale);
        int contentY = y + (int)(8 * scale);
        
        if (showBoth.getValue()) {
            // Title
            context.drawTextWithShadow(mc.textRenderer, "CPS", (int)contentX, (int)contentY, accent);
            
            // Left CPS
            String leftText = "L: " + leftCps;
            context.drawText(mc.textRenderer, leftText, (int)contentX, (int)contentY + (int)(14 * scale), textCol, false);
            
            // Right CPS
            String rightText = "R: " + rightCps;
            context.drawText(mc.textRenderer, rightText, (int)contentX + (int)(50 * scale), (int)contentY + (int)(14 * scale), textCol, false);
        } else {
            // Single line
            String text = "CPS: " + leftCps;
            context.drawTextWithShadow(mc.textRenderer, text, (int)contentX, (int)contentY, textCol);
        }
    }
    
    private void renderModern(DrawContext context, int leftCps, int rightCps) {
        // Using mc.textRenderer
        
        float scale = panelScale.getValue().floatValue();
        int baseWidth = 110;
        int baseHeight = showBoth.getValue() ? 50 : 28;
        
        int width = (int)(baseWidth * scale);
        int height = (int)(baseHeight * scale);
        int radius = cornerRadius.getValue().intValue();
        
        // Glass panel background
        int colorInt = backgroundColor.getRGB();
        int alphaValue = (colorInt >> 24) & 0xFF;
        java.awt.Color base = new java.awt.Color(colorInt);
        java.awt.Color finalColor = new java.awt.Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);
        int accent = applyAlpha(getCpsColor(leftCps), fadeAnimation);
        int textCol = applyAlpha(textColor.getRGB(), fadeAnimation);
        
        try {
            com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(
                context, x, y, width, height, radius, 
                finalColor, 8.0f, 1.0f
            );
        } catch (Exception e) {
            RenderUtil2.drawRoundedRect(context, x, y, width, height, radius, finalColor.getRGB());
        }
        
        // Border
        if (enableBorder.getValue() && !borderStyle.getValue().equals("None")) {
            RenderUtil2.drawRoundedRectOutline(context, x, y, width, height, radius, 2, applyAlpha(accent, 0.8f));
        }
        
        // Content
        int contentX = x + (int)(10 * scale);
        int contentY = y + (int)(8 * scale);
        
        if (showBoth.getValue()) {
            // Title with accent color
            context.drawTextWithShadow(mc.textRenderer, "CPS", (int)contentX, (int)contentY, accent);
            
            // Left CPS with bar
            String leftText = "L: " + leftCps;
            context.drawText(mc.textRenderer, leftText, (int)contentX, (int)contentY + (int)(16 * scale), textCol, false);
            
            int barY = contentY + (int)(28 * scale);
            int barWidth = (int)(80 * scale);
            int barHeight = (int)(4 * scale);
            int leftBarFill = (int)(barWidth * Math.min(leftCps / 20.0f, 1.0f));
            
            // Background bar
            RenderUtil2.drawRoundedRect(context, contentX, barY, barWidth, barHeight, 2, applyAlpha(0x33FFFFFF, fadeAnimation));
            // Fill bar
            if (leftBarFill > 0) {
                RenderUtil2.drawRoundedRect(context, contentX, barY, leftBarFill, barHeight, 2, accent);
            }
            
            // Right CPS
            String rightText = "R: " + rightCps;
            context.drawText(mc.textRenderer, rightText, (int)contentX, (int)contentY + (int)(36 * scale), textCol, false);
        } else {
            // Single line display
            String text = "CPS: " + leftCps;
            context.drawTextWithShadow(mc.textRenderer, text, (int)contentX, (int)contentY, accent);
            
            String value = String.valueOf(leftCps);
            int valueX = x + width - (int)(10 * scale) - mc.textRenderer.getWidth(value);
            context.drawText(mc.textRenderer, value, (int)valueX, (int)contentY, textCol, false);
        }
    }
    
    private void renderCompact(DrawContext context, int leftCps, int rightCps) {
        // Using mc.textRenderer
        
        String text = showBoth.getValue() ? 
            String.format("CPS %d | %d", leftCps, rightCps) : 
            String.format("CPS %d", leftCps);
        
        float scale = panelScale.getValue().floatValue();
        int width = (int)((mc.textRenderer.getWidth(text) + 16) * scale);
        int height = (int)(20 * scale);
        int radius = cornerRadius.getValue().intValue();
        
        int bgColor = applyAlpha(backgroundColor.getRGB(), fadeAnimation);
        int accent = getCpsColor(leftCps);
        int textCol = applyAlpha(textColor.getRGB(), fadeAnimation);
        
        // Simple rounded background
        RenderUtil2.drawRoundedRect(context, x, y, width, height, radius, bgColor);
        
        // Optional border
        if (enableBorder.getValue() && !borderStyle.getValue().equals("None")) {
            RenderUtil2.drawRoundedRectOutline(context, x, y, width, height, radius, 1, applyAlpha(accent, 0.6f));
        }
        
        // Text
        int textX = x + (int)(8 * scale);
        int textY = y + (int)(6 * scale);
        context.drawText(mc.textRenderer, text, (int)textX, (int)textY, textCol, false);
    }
    
    private void renderMinimal(DrawContext context, int leftCps, int rightCps) {
        // Using mc.textRenderer
        
        String text = showBoth.getValue() ? 
            String.format("CPS %d | %d", leftCps, rightCps) : 
            String.format("CPS %d", leftCps);
        
        int textCol = applyAlpha(getCpsColor(leftCps), fadeAnimation);
        
        // Just text, no background
        context.drawTextWithShadow(mc.textRenderer, text, (int)x, (int)y, textCol);
    }
    
    private void renderClassic(DrawContext context, int leftCps, int rightCps) {
        // Classic mode: Simple black background, white text, no effects
        String text = showBoth.getValue() ? 
            String.format("CPS: %d | %d", leftCps, rightCps) : 
            String.format("CPS: %d", leftCps);
        
        int width = mc.textRenderer.getWidth(text) + 8;
        int height = mc.textRenderer.fontHeight + 4;
        
        // Simple black background
        context.fill(x, y, x + width, y + height, 0xC0000000);
        
        // White text, no shadow
        context.drawText(mc.textRenderer, text, x + 4, y + 2, 0xFFFFFFFF, false);
    }
    
    private int getCpsColor(int cps) {
        String mode = colorMode.getValue();
        
        if (mode.equals("Gradient")) {
            // Gradient based on CPS (0-20 range)
            float t = Math.min(cps / 20.0f, 1.0f);
            return lerpColor(gradientStartColor.getRGB(), gradientEndColor.getRGB(), t);
        } else if (mode.equals("Theme")) {
            return com.absolute.client.ui.ThemeManager.getCurrentThemeColor();
        } else {
            return accentColor.getRGB();
        }
    }
    
    private int lerpColor(int c1, int c2, float t) {
        int a1 = (c1 >> 24) & 0xFF, r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >> 24) & 0xFF, r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        
        int a = (int)(a1 + (a2 - a1) * t);
        int r = (int)(r1 + (r2 - r1) * t);
        int g = (int)(g1 + (g2 - g1) * t);
        int b = (int)(b1 + (b2 - b1) * t);
        
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
    
    private int applyAlpha(int color, float alpha) {
        int a = (int) ((color >> 24 & 0xFF) * alpha);
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
    
    public int getWidth() {
        switch (displayMode.getValue()) {
            case "Glass": return 120;
            case "Modern": return 110;
            case "Compact": return 80;
            case "Minimal": return 60;
            case "Classic": return 80;
            default: return 100;
        }
    }
    
    public int getHeight() {
        switch (displayMode.getValue()) {
            case "Glass": return showBoth.getValue() ? 45 : 28;
            case "Modern": return showBoth.getValue() ? 50 : 28;
            case "Compact": return 20;
            case "Minimal": return 12;
            case "Classic": return 16;
            default: return 24;
        }
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 50; }
}
