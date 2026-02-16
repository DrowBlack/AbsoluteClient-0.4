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
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.lwjgl.glfw.GLFW;
import java.awt.Color;

public class TotemCounterHudModule extends Module {
    private final ColorSetting bgColor = new ColorSetting("Background Color", new Color(10, 10, 10, 76).getRGB());
    private final NumberSetting bgAlpha = new NumberSetting("Transparency", 76, 0, 255, 1);
    private final ColorSetting backgroundColor;
    private final ColorSetting textColor;
    private final ColorSetting accentColor;
    private final ColorSetting gradientStartColor;
    private final ColorSetting gradientEndColor;
    private final BooleanSetting useThemeColor;
    private final BooleanSetting showIcon;
    private final BooleanSetting enableGlow;
    private final ModeSetting displayMode;
    private final ModeSetting colorMode;
    private final NumberSetting panelScale;
    
    private int x = 10;
    private int y = 500;
    private float fadeAnimation = 0;
    
    public TotemCounterHudModule() {
        super("TotemCounter", "Shows totem count", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0x2D1A1A2E);
        this.textColor = new ColorSetting("Text Color", 0xFFE0E0E0);
        this.accentColor = new ColorSetting("Accent Color", 0xFFFFD700);
        this.gradientStartColor = new ColorSetting("Gradient Start", 0xFFFFD700);
        this.gradientEndColor = new ColorSetting("Gradient End", 0xFFFF8C00);
        this.useThemeColor = new BooleanSetting("Use Theme Color", false);
        this.showIcon = new BooleanSetting("Show Icon", true);
        this.enableGlow = new BooleanSetting("Enable Glow", false);
        this.displayMode = new ModeSetting("Display Mode", "Glass", "Glass", "Modern", "Compact", "Minimal", "Classic");
        this.colorMode = new ModeSetting("Color Mode", "Dynamic", "Dynamic", "Static", "Theme", "Gradient");
        this.panelScale = new NumberSetting("Panel Scale", 1.0, 0.5, 2.0, 0.1);
        
        addSetting(bgColor);
        addSetting(bgAlpha);
        addSetting(displayMode);
        addSetting(panelScale);
        addSetting(colorMode);
        addSetting(showIcon);
        addSetting(enableGlow);
        addSetting(useThemeColor);
        addSetting(backgroundColor);
        addSetting(textColor);
        addSetting(accentColor);
        addSetting(gradientStartColor);
        addSetting(gradientEndColor);
    }
    
    @Override
    public void onTick() {
        if (!isEnabled()) return;
        if (fadeAnimation < 1.0f) {
            fadeAnimation += 0.05f;
            if (fadeAnimation > 1.0f) fadeAnimation = 1.0f;
        }
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled() || mc.player == null) return;
        
        int totemCount = 0;
        
        // Count totems in inventory
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == Items.TOTEM_OF_UNDYING) {
                totemCount += stack.getCount();
            }
        }
        
        switch (displayMode.getValue()) {
            case "Glass":
                renderGlass(context, totemCount);
                break;
            case "Modern":
                renderModern(context, totemCount);
                break;
            case "Compact":
                renderCompact(context, totemCount);
                break;
            case "Minimal":
                renderMinimal(context, totemCount);
                break;
            case "Classic":
                renderClassic(context, totemCount);
                break;
        }
    }
    
    private void renderGlass(DrawContext context, int totemCount) {
        SmoothFontRenderer font = SmoothFontRenderer.getInstance();
        
        float scale = panelScale.getValue().floatValue();
        int baseWidth = 100;
        int baseHeight = 40;
        
        int width = (int)(baseWidth * scale);
        int height = (int)(baseHeight * scale);
        int radius = (int)(12 * scale);
        
        // Glass panel background
        int colorInt = bgColor.getRGB();
        int alphaValue = (int)bgAlpha.getValue().doubleValue();
        Color base = new Color(colorInt);
        Color finalColor = new Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);
        int accent = applyAlpha(getTotemColor(totemCount), fadeAnimation);
        
        // Glow effect
        if (enableGlow.getValue()) {
            int glowColor = (accent & 0x00FFFFFF) | 0x30000000;
            RenderUtil.drawGlow(context, x - 2, y - 2, width + 4, height + 4, 15, glowColor);
        }
        
        try {
            com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(
                context, x, y, width, height, radius, 
                finalColor, 8.0f, 1.0f
            );
        } catch (Exception e) {
            RenderUtil.drawRoundedRect(context, x, y, width, height, radius, finalColor.getRGB());
        }
        
        // Totem icon
        if (showIcon.getValue()) {
            ItemStack totemStack = new ItemStack(Items.TOTEM_OF_UNDYING);
            context.drawItem(totemStack, x + (int)(8 * scale), y + (int)(12 * scale));
        }
        
        // Count text
        String countText = String.valueOf(totemCount);
        int textX = showIcon.getValue() ? x + (int)(30 * scale) : x + (int)(10 * scale);
        int textY = y + (int)(12 * scale);
        int textCol = applyAlpha(textColor.getRGB(), fadeAnimation);
        
        font.drawString(context, countText, textX, textY, textCol, true);
        
        // Label
        String label = "Totems";
        font.drawString(context, label, textX, textY + (int)(12 * scale), applyAlpha(0x88FFFFFF, fadeAnimation), false);
    }
    
    private void renderModern(DrawContext context, int totemCount) {
        SmoothFontRenderer font = SmoothFontRenderer.getInstance();
        
        float scale = panelScale.getValue().floatValue();
        int baseWidth = 120;
        int baseHeight = 45;
        
        int width = (int)(baseWidth * scale);
        int height = (int)(baseHeight * scale);
        int radius = (int)(14 * scale);
        
        // Glass panel background
        int colorInt = bgColor.getRGB();
        int alphaValue = (int)bgAlpha.getValue().doubleValue();
        Color base = new Color(colorInt);
        Color finalColor = new Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);
        int accent = applyAlpha(getTotemColor(totemCount), fadeAnimation);
        
        // Glow effect
        if (enableGlow.getValue()) {
            int glowColor = (accent & 0x00FFFFFF) | 0x30000000;
            RenderUtil.drawGlow(context, x - 3, y - 3, width + 6, height + 6, 18, glowColor);
        }
        
        try {
            com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(
                context, x, y, width, height, radius, 
                finalColor, 8.0f, 1.0f
            );
        } catch (Exception e) {
            RenderUtil.drawRoundedRect(context, x, y, width, height, radius, finalColor.getRGB());
        }
        
        // Totem icon with background
        if (showIcon.getValue()) {
            int iconBg = applyAlpha(0xFF1a1a1a, fadeAnimation);
            RenderUtil.drawRoundedRect(context, x + (int)(8 * scale), y + (int)(8 * scale), (int)(28 * scale), (int)(28 * scale), (int)(6 * scale), iconBg);
            
            ItemStack totemStack = new ItemStack(Items.TOTEM_OF_UNDYING);
            context.drawItem(totemStack, x + (int)(14 * scale), y + (int)(14 * scale));
        }
        
        // Count text (large)
        String countText = String.valueOf(totemCount);
        int textX = showIcon.getValue() ? x + (int)(42 * scale) : x + (int)(10 * scale);
        int textY = y + (int)(10 * scale);
        int textCol = applyAlpha(accent, fadeAnimation);
        
        font.drawString(context, countText, textX, textY, textCol, true);
        
        // Label
        String label = "Totems";
        font.drawString(context, label, textX, textY + (int)(14 * scale), applyAlpha(textColor.getRGB(), fadeAnimation * 0.7f), false);
    }
    
    private void renderCompact(DrawContext context, int totemCount) {
        String text = showIcon.getValue() ? "⚔ " + totemCount : String.valueOf(totemCount);
        
        int width = mc.textRenderer.getWidth(text) + 16;
        int height = 20;
        int radius = 8;
        
        // Glass panel background
        int colorInt = bgColor.getRGB();
        int alphaValue = (int)bgAlpha.getValue().doubleValue();
        Color base = new Color(colorInt);
        Color finalColor = new Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);
        int textCol = applyAlpha(getTotemColor(totemCount), fadeAnimation);
        
        try {
            com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(
                context, x, y, width, height, radius, 
                finalColor, 8.0f, 1.0f
            );
        } catch (Exception e) {
            RenderUtil.drawRoundedRect(context, x, y, width, height, radius, finalColor.getRGB());
        }
        
        context.drawText(mc.textRenderer, text, x + 8, y + 6, textCol, true);
    }
    
    private void renderMinimal(DrawContext context, int totemCount) {
        String text = String.valueOf(totemCount);
        SmoothFontRenderer font = SmoothFontRenderer.getInstance();
        int textCol = applyAlpha(getTotemColor(totemCount), fadeAnimation);
        font.drawString(context, text, x, y, textCol, true);
    }
    
    private void renderClassic(DrawContext context, int totemCount) {
        String text = "Totems: " + totemCount;
        int width = mc.textRenderer.getWidth(text) + 8;
        int height = mc.textRenderer.fontHeight + 4;
        
        // Simple black background
        context.fill(x, y, x + width, y + height, 0xC0000000);
        
        // White text
        context.drawText(mc.textRenderer, text, x + 4, y + 2, 0xFFFFFFFF, false);
    }
    
    private int getTotemColor(int count) {
        String mode = colorMode.getValue();
        
        if (mode.equals("Dynamic")) {
            // Dynamic color based on count
            if (count == 0) return 0xFFFF0000;
            if (count < 5) return 0xFFFFFF00;
            return accentColor.getRGB();
        } else if (mode.equals("Gradient")) {
            // Gradient based on count (0-64 range)
            float t = Math.min(count / 64.0f, 1.0f);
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
    
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return 120; }
    public int getHeight() { return 45; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 10; }
    public int getDefaultY() { return 250; }
}
