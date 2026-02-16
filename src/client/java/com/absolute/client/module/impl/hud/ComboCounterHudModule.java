package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import org.lwjgl.glfw.GLFW;

public class ComboCounterHudModule extends Module {
    private final ColorSetting backgroundColor;
    private final ColorSetting textColor;
    private final ColorSetting accentColor;
    private final BooleanSetting showIcon;
    private final NumberSetting resetTime;
    private final BooleanSetting enableGlow;
    
    private int x = 5;
    private int y = 275;
    private int comboCount = 0;
    private long lastHitTime = 0;
    private float scaleAnimation = 0f;
    
    public ComboCounterHudModule() {
        super("Combo Counter", "Shows hit combo count", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0xDD000000);
        this.textColor = new ColorSetting("Text Color", 0xFFFFFFFF);
        this.accentColor = new ColorSetting("Accent Color", 0xFFFF0088);
        this.showIcon = new BooleanSetting("Show Icon", true);
        this.resetTime = new NumberSetting("Reset Time (s)", 3.0, 1.0, 10.0, 0.5);
        this.enableGlow = new BooleanSetting("Enable Glow", false);
        
        addSetting(backgroundColor);
        addSetting(textColor);
        addSetting(accentColor);
        addSetting(showIcon);
        addSetting(resetTime);
        addSetting(enableGlow);
    }
    
    public void onHit(LivingEntity target) {
        if (!isEnabled()) return;
        
        long currentTime = System.currentTimeMillis();
        long timeSinceLastHit = currentTime - lastHitTime;
        
        if (timeSinceLastHit > resetTime.getValue().doubleValue() * 1000) {
            comboCount = 1;
        } else {
            comboCount++;
        }
        
        lastHitTime = currentTime;
        scaleAnimation = 1.5f;
    }
    
    @Override
    public void onTick() {
        if (!isEnabled()) return;
        
        // Reset combo if timeout
        long timeSinceLastHit = System.currentTimeMillis() - lastHitTime;
        if (timeSinceLastHit > resetTime.getValue().doubleValue() * 1000 && comboCount > 0) {
            comboCount = 0;
        }
        
        // Animate scale
        if (scaleAnimation > 1f) {
            scaleAnimation -= 0.05f;
            if (scaleAnimation < 1f) scaleAnimation = 1f;
        }
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
        // Show in HUD editor
        boolean isHudEditor = mc.currentScreen instanceof com.absolute.client.hud.core.HudEditorScreen;
        int displayCombo = isHudEditor ? 5 : comboCount;
        
        if (displayCombo == 0 && !isHudEditor) return;
        
        String icon = showIcon.getValue() ? "⚔ " : "";
        String text = icon + displayCombo + " Combo";
        
        int width = mc.textRenderer.getWidth(text) + 16;
        int height = 20;
        
        // Apply scale animation
        int renderX = x;
        int renderY = y;
        if (scaleAnimation > 1f) {
            float scale = scaleAnimation;
            int scaledWidth = (int) (width * scale);
            int scaledHeight = (int) (height * scale);
            renderX = x - (scaledWidth - width) / 2;
            renderY = y - (scaledHeight - height) / 2;
            width = scaledWidth;
            height = scaledHeight;
        }
        
        // Background with glow
        if (enableGlow.getValue()) {
            int glowColor = (accentColor.getRGB() & 0x00FFFFFF) | 0x44000000;
            RenderUtil.drawGlow(context, renderX - 2, renderY - 2, width + 4, height + 4, 12, glowColor);
        }
                // Glass panel background
        int colorInt = backgroundColor.getRGB();
        int alphaValue = (colorInt >> 24) & 0xFF;
        java.awt.Color base = new java.awt.Color(colorInt);
        java.awt.Color finalColor = new java.awt.Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);
        
        try {
            com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(
                context, renderX, renderY, width, height, 6, 
                finalColor, 8.0f, 1.0f
            );
        } catch (Exception e) {
            RenderUtil.drawRoundedRect(context, renderX, renderY, width, height, 6, backgroundColor.getRGB());
        }
        
        // Border (thicker for high combos)
        int borderThickness = displayCombo > 10 ? 2 : 1;
        RenderUtil.drawRoundedRectOutline(context, renderX, renderY, width, height, 6, borderThickness, 
            (accentColor.getRGB() & 0x00FFFFFF) | 0xAA000000);
        
        // Text
        int textX = renderX + (width - mc.textRenderer.getWidth(text)) / 2;
        int textY = renderY + (height - mc.textRenderer.fontHeight) / 2;
        context.drawText(mc.textRenderer, text, textX, textY, textColor.getRGB(), true);
    }
    
    public int getWidth() { return 120; }
    public int getHeight() { return 20; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 275; }
}
