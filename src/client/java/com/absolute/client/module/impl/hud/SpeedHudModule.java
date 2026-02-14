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

public class SpeedHudModule extends Module {
    private final ColorSetting backgroundColor;
    private final ColorSetting textColor;
    private final ColorSetting accentColor;
    private final ColorSetting gradientStartColor;
    private final ColorSetting gradientEndColor;
    private final BooleanSetting showIcon;
    private final BooleanSetting showKmh;
    private final BooleanSetting enableGlow;
    private final BooleanSetting enableBorder;
    private final ModeSetting displayMode;
    private final ModeSetting colorMode;
    private final NumberSetting panelScale;
    
    private int x = 5;
    private int y = 100;
    private double lastX, lastY, lastZ;
    private double speed = 0;
    private float fadeAnimation = 0;
    
    public SpeedHudModule() {
        super("Speed HUD", "Shows movement speed", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0x2D1A1A2E);
        this.textColor = new ColorSetting("Text Color", 0xFFFFFFFF);
        this.accentColor = new ColorSetting("Accent Color", 0xFF00FF88);
        this.gradientStartColor = new ColorSetting("Gradient Start", 0xFF00FF88);
        this.gradientEndColor = new ColorSetting("Gradient End", 0xFF00FFFF);
        this.showIcon = new BooleanSetting("Show Icon", true);
        this.showKmh = new BooleanSetting("Show KM/H", false);
        this.enableGlow = new BooleanSetting("Enable Glow", false);
        this.enableBorder = new BooleanSetting("Enable Border", true);
        this.displayMode = new ModeSetting("Display Mode", "Glass", "Glass", "Modern", "Compact", "Minimal", "Classic");
        this.colorMode = new ModeSetting("Color Mode", "Static", "Static", "Theme", "Gradient");
        this.panelScale = new NumberSetting("Panel Scale", 1.0, 0.5, 2.0, 0.1);
        
        addSetting(displayMode);
        addSetting(panelScale);
        addSetting(colorMode);
        addSetting(showIcon);
        addSetting(showKmh);
        addSetting(enableBorder);
        addSetting(enableGlow);
        addSetting(backgroundColor);
        addSetting(textColor);
        addSetting(accentColor);
        addSetting(gradientStartColor);
        addSetting(gradientEndColor);
    }
    
    @Override
    public void onTick() {
        if (!isEnabled() || mc.player == null) return;
        
        double deltaX = mc.player.getX() - lastX;
        double deltaZ = mc.player.getZ() - lastZ;
        
        double distance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
        speed = distance * 20; // blocks per second
        
        lastX = mc.player.getX();
        lastY = mc.player.getY();
        lastZ = mc.player.getZ();
        
        if (fadeAnimation < 1.0f) {
            fadeAnimation += 0.05f;
            if (fadeAnimation > 1.0f) fadeAnimation = 1.0f;
        }
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
        switch (displayMode.getValue()) {
            case "Glass":
            case "Modern":
                renderModern(context);
                break;
            case "Compact":
                renderCompact(context);
                break;
            case "Minimal":
                renderMinimal(context);
                break;
            case "Classic":
                renderClassic(context);
                break;
        }
    }
    
    private void renderModern(DrawContext context) {
        SmoothFontRenderer font = SmoothFontRenderer.getInstance();
        
        float scale = panelScale.getValue().floatValue();
        String speedText = showKmh.getValue() ? 
            String.format("%.2f", speed * 3.6) : 
            String.format("%.2f", speed);
        String unit = showKmh.getValue() ? "km/h" : "BPS";
        
        int baseWidth = 120;
        int baseHeight = 40;
        int width = (int)(baseWidth * scale);
        int height = (int)(baseHeight * scale);
        int radius = (int)(12 * scale);
        
        int bgColor = applyAlpha(0x2D000000, fadeAnimation); // Very translucent for glass
        int accent = applyAlpha(getSpeedColor(), fadeAnimation);
        int textCol = applyAlpha(textColor.getRGB(), fadeAnimation);
        
        // TRUE Glass Morphism Panel
        RenderUtil.drawGlassMorphismPanel(context, x, y, width, height, radius, bgColor, accent);
        
        // Border outline (NO left vertical bar)
        if (enableBorder.getValue()) {
            RenderUtil.drawRoundedRectOutline(context, x, y, width, height, radius, 1, applyAlpha(accent, 0.6f));
        }
        
        // Icon
        if (showIcon.getValue()) {
            RenderUtil.drawCircle(context, x + 12, y + height / 2f, 6, accent);
            font.drawString(context, "⚡", x + 8, y + 12, 0xFF000000, false);
        }
        
        // Speed value (large)
        int valueX = showIcon.getValue() ? x + 28 : x + 10;
        font.drawString(context, speedText, valueX, y + 8, textCol, true);
        
        // Unit (small)
        font.drawString(context, unit, valueX, y + 24, applyAlpha(0xAAFFFFFF, fadeAnimation), false);
    }
    
    private void renderCompact(DrawContext context) {
        String speedText = showKmh.getValue() ? 
            String.format("%.1f km/h", speed * 3.6) : 
            String.format("%.1f BPS", speed);
        
        String icon = showIcon.getValue() ? "⚡ " : "";
        String text = icon + speedText;
        
        int width = mc.textRenderer.getWidth(text) + 20;
        int height = 22;
        int radius = 8;
        
        int bgColor = applyAlpha(backgroundColor.getRGB(), fadeAnimation);
        int borderColor = applyAlpha((getSpeedColor() & 0x00FFFFFF) | 0x60000000, fadeAnimation);
        int textCol = applyAlpha(textColor.getRGB(), fadeAnimation);
        
        RenderUtil.drawRoundedRect(context, x, y, width, height, radius, bgColor);
        RenderUtil.drawRoundedRectOutline(context, x, y, width, height, radius, 2, borderColor);
        
        context.drawText(mc.textRenderer, text, x + 10, y + 7, textCol, true);
    }
    
    private void renderMinimal(DrawContext context) {
        String speedText = showKmh.getValue() ? 
            String.format("%.1f", speed * 3.6) : 
            String.format("%.1f", speed);
        
        SmoothFontRenderer font = SmoothFontRenderer.getInstance();
        int textCol = applyAlpha(getSpeedColor(), fadeAnimation);
        font.drawString(context, speedText, x, y, textCol, true);
    }
    
    private void renderClassic(DrawContext context) {
        String speedText = showKmh.getValue() ? 
            String.format("Speed: %.1f km/h", speed * 3.6) : 
            String.format("Speed: %.1f BPS", speed);
        
        int width = mc.textRenderer.getWidth(speedText) + 8;
        int height = mc.textRenderer.fontHeight + 4;
        
        // Simple black background
        context.fill(x, y, x + width, y + height, 0xC0000000);
        
        // White text
        context.drawText(mc.textRenderer, speedText, x + 4, y + 2, 0xFFFFFFFF, false);
    }
    
    private int getSpeedColor() {
        String mode = colorMode.getValue();
        
        if (mode.equals("Gradient")) {
            // Gradient based on speed (0-20 BPS range)
            float t = Math.min((float)speed / 20.0f, 1.0f);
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
    
    public int getWidth() { return displayMode.getValue().equals("Modern") || displayMode.getValue().equals("Glass") ? 120 : 100; }
    public int getHeight() { return displayMode.getValue().equals("Modern") || displayMode.getValue().equals("Glass") ? 40 : 22; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 200; }
}
