package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil;
import com.absolute.client.util.SmoothFontRenderer;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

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
        
        int fps = Math.round(smoothFps);
        if (fps == 0) fps = mc.getCurrentFps();
        
        String text;
        switch (displayMode.getValue()) {
            case "Glass":
            case "Modern":
                text = showLabel.getValue() ? "FPS: " + fps : String.valueOf(fps);
                renderModern(context, text, fps);
                break;
            case "Compact":
                text = showLabel.getValue() ? "FPS " + fps : String.valueOf(fps);
                renderCompact(context, text, fps);
                break;
            case "Minimal":
                text = String.valueOf(fps);
                renderMinimal(context, text, fps);
                break;
            case "Classic":
                text = showLabel.getValue() ? "FPS: " + fps : String.valueOf(fps);
                renderClassic(context, text, fps);
                break;
        }
    }
    
    private void renderModern(DrawContext context, String text, int fps) {
        float scale = panelScale.getValue().floatValue();
        int baseWidth = mc.textRenderer.getWidth(text) + 24;
        int baseHeight = 24;
        
        int width = (int)(baseWidth * scale);
        int height = (int)(baseHeight * scale);
        int radius = cornerRadius.getValue().intValue();
        
        // Pulse animation
        if (enablePulse.getValue()) {
            float pulseScale = 1.0f + (float)Math.sin(System.currentTimeMillis() / 500.0) * 0.05f;
            width = (int)(width * pulseScale);
            height = (int)(height * pulseScale);
        }
        
        int bgColor = applyAlpha(backgroundColor.getRGB(), fadeAnimation);
        int accent = applyAlpha(getFpsColor(fps), fadeAnimation);
        
        // Blur effect
        if (enableBlur.getValue()) {
            for (int i = 3; i >= 1; i--) {
                float expand = i * 2.0f;
                int blurAlpha = (int)(10 + i * 3);
                int blurColor = (blurAlpha << 24) | 0x000000;
                RenderUtil.drawRoundedRect(context, x - expand, y - expand, 
                    width + expand * 2, height + expand * 2, radius + expand * 0.3f, blurColor);
            }
        }
        
        // Shadow
        if (enableShadow.getValue()) {
            RenderUtil.drawRoundedRect(context, x + 2, y + 2, width, height, radius, 0x40000000);
        }
        
        // Glow
        if (enableGlow.getValue()) {
            int glowSize = glowIntensity.getValue().intValue();
            int glowColor = (accent & 0x00FFFFFF) | 0x30000000;
            RenderUtil.drawGlow(context, x - 2, y - 2, width + 4, height + 4, glowSize, glowColor);
        }
        
        // Glass panel
        RenderUtil.drawGlassMorphismPanel(context, x, y, width, height, radius, bgColor, accent);
        
        // Border outline (NO left vertical bar)
        if (enableBorder.getValue() && !borderStyle.getValue().equals("None")) {
            switch (borderStyle.getValue()) {
                case "Solid":
                    RenderUtil.drawRoundedRectOutline(context, x, y, width, height, radius, 2, applyAlpha(accent, fadeAnimation * 0.8f));
                    break;
                case "Gradient":
                    RenderUtil.drawRoundedRectOutline(context, x, y, width, height, radius, 2, applyAlpha(accent, fadeAnimation));
                    break;
                case "Glow":
                    RenderUtil.drawRoundedRectOutline(context, x - 1, y - 1, width + 2, height + 2, radius + 1, 1, applyAlpha(accent, fadeAnimation * 0.6f));
                    RenderUtil.drawRoundedRectOutline(context, x, y, width, height, radius, 2, accent);
                    break;
            }
        }
        
        // FPS color indicator
        if (colorIndicator.getValue()) {
            int indicatorColor;
            if (fps >= 60) {
                indicatorColor = 0xFF00FF00;
            } else if (fps >= 30) {
                indicatorColor = 0xFFFFFF00;
            } else {
                indicatorColor = 0xFFFF0000;
            }
            RenderUtil.drawCircle(context, x + (int)(10 * scale), y + height / 2f, (int)(4 * scale), indicatorColor);
        }
        
        // Text
        SmoothFontRenderer font = SmoothFontRenderer.getInstance();
        int textX = colorIndicator.getValue() ? x + (int)(18 * scale) : x + (int)(8 * scale);
        font.drawString(context, text, textX, y + (int)(8 * scale), applyAlpha(textColor.getRGB(), fadeAnimation), true);
    }
    
    private void renderCompact(DrawContext context, String text, int fps) {
        float scale = panelScale.getValue().floatValue();
        int width = (int)((mc.textRenderer.getWidth(text) + 16) * scale);
        int height = (int)(20 * scale);
        int radius = cornerRadius.getValue().intValue();
        
        RenderUtil.drawGlassMorphismPanel(context, x, y, width, height, radius, backgroundColor.getRGB(), accentColor.getRGB());
        context.drawText(mc.textRenderer, text, x + (int)(8 * scale), y + (int)(6 * scale), textColor.getRGB(), true);
    }
    
    private void renderMinimal(DrawContext context, String text, int fps) {
        SmoothFontRenderer font = SmoothFontRenderer.getInstance();
        
        // FPS color
        int color;
        if (fps >= 60) {
            color = 0xFF00FF00;
        } else if (fps >= 30) {
            color = 0xFFFFFF00;
        } else {
            color = 0xFFFF0000;
        }
        
        font.drawString(context, text, x, y, color, true);
    }
    
    private void renderClassic(DrawContext context, String text, int fps) {
        // Classic mode: Simple black background, white text, no effects
        int width = mc.textRenderer.getWidth(text) + 8;
        int height = mc.textRenderer.fontHeight + 4;
        
        // Simple black background
        context.fill(x, y, x + width, y + height, 0xC0000000);
        
        // White text, no shadow
        context.drawText(mc.textRenderer, text, x + 4, y + 2, 0xFFFFFFFF, false);
    }
    
    private int getFpsColor(int fps) {
        String mode = colorMode.getValue();
        
        if (mode.equals("Gradient")) {
            // Gradient based on FPS (0-144 range)
            float t = Math.min(fps / 144.0f, 1.0f);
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
    
    public int getWidth() { return 80; }
    public int getHeight() { return 24; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 5; }
}
