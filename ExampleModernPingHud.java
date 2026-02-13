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

/**
 * EXAMPLE: Modern Ping Display HUD Module
 * 
 * This is a complete example showing how to create a modern HUD module
 * with glass effects, smooth rendering, and animations.
 * 
 * Copy this template to create your own modern HUD modules!
 */
public class ExampleModernPingHud extends Module {
    
    // ===== SETTINGS =====
    private final ColorSetting backgroundColor;
    private final ColorSetting textColor;
    private final ColorSetting accentColor;
    private final BooleanSetting enableGlow;
    private final BooleanSetting showIcon;
    private final BooleanSetting smoothValues;
    private final ModeSetting displayMode;
    private final NumberSetting updateRate;
    
    // ===== POSITION =====
    private int x = 10;
    private int y = 100;
    
    // ===== ANIMATION STATE =====
    private float displayPing = 0;
    private float targetPing = 0;
    private float fadeAnimation = 0;
    private long lastUpdate = 0;
    
    public ExampleModernPingHud() {
        super("Modern Ping", "Shows server ping with modern styling", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        // Initialize settings
        this.backgroundColor = new ColorSetting("Background", 0xE0000000);
        this.textColor = new ColorSetting("Text Color", 0xFFFFFFFF);
        this.accentColor = new ColorSetting("Accent Color", 0xFF6C63FF);
        this.enableGlow = new BooleanSetting("Enable Glow", true);
        this.showIcon = new BooleanSetting("Show Icon", true);
        this.smoothValues = new BooleanSetting("Smooth Values", true);
        this.displayMode = new ModeSetting("Display Mode", "Modern", "Modern", "Compact", "Minimal");
        this.updateRate = new NumberSetting("Update Rate", 1.0, 0.5, 5.0, 0.5);
        
        // Register settings
        addSetting(backgroundColor);
        addSetting(textColor);
        addSetting(accentColor);
        addSetting(enableGlow);
        addSetting(showIcon);
        addSetting(smoothValues);
        addSetting(displayMode);
        addSetting(updateRate);
    }
    
    @Override
    public void onTick() {
        if (!isEnabled()) return;
        
        // Update ping value at specified rate
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastUpdate >= updateRate.getValue().floatValue() * 1000) {
            if (mc.player != null && mc.getNetworkHandler() != null) {
                var playerEntry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                if (playerEntry != null) {
                    targetPing = playerEntry.getLatency();
                }
            }
            lastUpdate = currentTime;
        }
        
        // Smooth value interpolation
        if (smoothValues.getValue()) {
            float diff = targetPing - displayPing;
            displayPing += diff * 0.15f; // Smooth transition
        } else {
            displayPing = targetPing;
        }
        
        // Fade in animation
        if (fadeAnimation < 1.0f) {
            fadeAnimation += 0.05f;
            if (fadeAnimation > 1.0f) fadeAnimation = 1.0f;
        }
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
        // Handle HUD Editor mode
        boolean isHudEditor = mc.currentScreen instanceof com.absolute.client.hud.core.HudEditorScreen;
        if (isHudEditor && displayPing == 0) {
            displayPing = 50; // Show dummy data in editor
            fadeAnimation = 1.0f;
        }
        
        // Render based on display mode
        switch (displayMode.getValue()) {
            case "Modern":
                renderModern(context);
                break;
            case "Compact":
                renderCompact(context);
                break;
            case "Minimal":
                renderMinimal(context);
                break;
        }
    }
    
    private void renderModern(DrawContext context) {
        int ping = Math.round(displayPing);
        String text = ping + " ms";
        
        SmoothFontRenderer font = SmoothFontRenderer.getInstance();
        int textWidth = (int) font.getStringWidth(text);
        
        // Calculate dimensions
        int iconSpace = showIcon.getValue() ? 20 : 0;
        int width = textWidth + iconSpace + 24;
        int height = 28;
        int radius = 12;
        
        // Apply fade animation
        int bgColor = applyAlpha(backgroundColor.getRGB(), fadeAnimation);
        int accentColor = applyAlpha(this.accentColor.getRGB(), fadeAnimation);
        int textColor = applyAlpha(this.textColor.getRGB(), fadeAnimation);
        
        // Draw glow effect
        if (enableGlow.getValue()) {
            int glowColor = applyAlpha((accentColor & 0x00FFFFFF) | 0x40000000, fadeAnimation);
            RenderUtil.drawGlow(context, x - 3, y - 3, width + 6, height + 6, 20, glowColor);
        }
        
        // Draw frosted glass background
        RenderUtil.drawFrostedGlassPanel(context, x, y, width, height, radius, bgColor, accentColor);
        
        // Draw ping indicator icon/dot
        if (showIcon.getValue()) {
            int indicatorColor = getPingColor(ping);
            indicatorColor = applyAlpha(indicatorColor, fadeAnimation);
            
            // Animated pulsing dot
            float pulseScale = 1.0f + (float)Math.sin(System.currentTimeMillis() / 500.0) * 0.1f;
            float dotRadius = 4 * pulseScale;
            RenderUtil.drawCircle(context, x + 12, y + height / 2f, dotRadius, indicatorColor);
            
            // Outer ring
            int ringColor = applyAlpha((indicatorColor & 0x00FFFFFF) | 0x60000000, fadeAnimation);
            RenderUtil.drawCircle(context, x + 12, y + height / 2f, dotRadius + 2, ringColor);
        }
        
        // Draw text
        int textX = x + iconSpace + 8;
        int textY = y + (height - (int)font.getFontHeight()) / 2;
        font.drawString(context, text, textX, textY, textColor, true);
        
        // Draw label
        String label = "PING";
        int labelColor = applyAlpha(0x88FFFFFF, fadeAnimation);
        font.drawString(context, label, textX, textY - 10, labelColor, false);
    }
    
    private void renderCompact(DrawContext context) {
        int ping = Math.round(displayPing);
        String text = ping + "ms";
        
        int width = mc.textRenderer.getWidth(text) + 20;
        int height = 22;
        int radius = 8;
        
        int bgColor = applyAlpha(backgroundColor.getRGB(), fadeAnimation);
        int borderColor = applyAlpha((accentColor.getRGB() & 0x00FFFFFF) | 0x60000000, fadeAnimation);
        int textColor = applyAlpha(this.textColor.getRGB(), fadeAnimation);
        
        // Background
        RenderUtil.drawRoundedRect(context, x, y, width, height, radius, bgColor);
        
        // Border
        RenderUtil.drawRoundedRectOutline(context, x, y, width, height, radius, 2, borderColor);
        
        // Indicator dot
        if (showIcon.getValue()) {
            int dotColor = applyAlpha(getPingColor(ping), fadeAnimation);
            RenderUtil.drawCircle(context, x + 8, y + height / 2f, 3, dotColor);
        }
        
        // Text
        int textX = x + (showIcon.getValue() ? 16 : 10);
        context.drawText(mc.textRenderer, text, textX, y + 7, textColor, true);
    }
    
    private void renderMinimal(DrawContext context) {
        int ping = Math.round(displayPing);
        String text = ping + "ms";
        
        int textColor = applyAlpha(getPingColor(ping), fadeAnimation);
        
        SmoothFontRenderer font = SmoothFontRenderer.getInstance();
        font.drawString(context, text, x, y, textColor, true);
    }
    
    /**
     * Get color based on ping value
     * Green = Good (0-50ms)
     * Yellow = OK (51-100ms)
     * Orange = Poor (101-150ms)
     * Red = Bad (151+ms)
     */
    private int getPingColor(int ping) {
        if (ping <= 50) {
            return 0xFF00FF00; // Green
        } else if (ping <= 100) {
            return 0xFFFFFF00; // Yellow
        } else if (ping <= 150) {
            return 0xFFFFA500; // Orange
        } else {
            return 0xFFFF0000; // Red
        }
    }
    
    /**
     * Apply alpha/fade to a color
     */
    private int applyAlpha(int color, float alpha) {
        int a = (int) ((color >> 24 & 0xFF) * alpha);
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
    
    // ===== REQUIRED HUD INTERFACE METHODS =====
    
    public int getWidth() { 
        return displayMode.getValue().equals("Modern") ? 120 : 80; 
    }
    
    public int getHeight() { 
        return displayMode.getValue().equals("Modern") ? 28 : 22; 
    }
    
    public int getX() { 
        return x; 
    }
    
    public int getY() { 
        return y; 
    }
    
    public void setPosition(int x, int y) { 
        this.x = x; 
        this.y = y; 
    }
    
    public int getDefaultX() { 
        return 10; 
    }
    
    public int getDefaultY() { 
        return 100; 
    }
}

/*
 * ===== USAGE INSTRUCTIONS =====
 * 
 * 1. Copy this file to: src/client/java/com/absolute/client/module/impl/hud/
 * 
 * 2. Register in ModuleManager.java:
 *    modules.add(new com.absolute.client.module.impl.hud.ExampleModernPingHud());
 * 
 * 3. Build and run the client
 * 
 * 4. Open HUD Editor (Right Shift)
 * 
 * 5. Enable "Modern Ping" module
 * 
 * 6. Drag to position and customize settings
 * 
 * ===== CUSTOMIZATION TIPS =====
 * 
 * - Change colors in settings initialization
 * - Adjust animation speeds in onTick()
 * - Modify layout in render methods
 * - Add more display modes
 * - Implement additional visual effects
 * - Add sound effects on value changes
 * 
 * ===== KEY FEATURES DEMONSTRATED =====
 * 
 * ✓ Glass effect backgrounds
 * ✓ Smooth value interpolation
 * ✓ Fade in animation
 * ✓ Color-coded indicators
 * ✓ Pulsing animation
 * ✓ Multiple display modes
 * ✓ Configurable settings
 * ✓ HUD Editor support
 * ✓ Proper alpha handling
 * ✓ Modern font rendering
 */
