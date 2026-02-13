package com.absolute.client.util;

import com.absolute.client.module.impl.client.FontManagerModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * Enhanced font renderer for smooth, anti-aliased text rendering
 * Provides crisp, non-pixelated text for modern HUD elements
 * Now supports custom fonts via FontManagerModule
 */
public class SmoothFontRenderer {
    
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static SmoothFontRenderer instance;
    
    private SmoothFontRenderer() {}
    
    public static SmoothFontRenderer getInstance() {
        if (instance == null) {
            instance = new SmoothFontRenderer();
        }
        return instance;
    }
    
    /**
     * Get the appropriate font renderer (custom or default)
     */
    private CustomFontRenderer getCustomRenderer() {
        FontManagerModule fontManager = FontManagerModule.getInstance();
        if (fontManager != null && !fontManager.isUsingDefaultHudFont()) {
            CustomFontRenderer renderer = CustomFontRenderer.getInstance();
            // Debug log
            if (Math.random() < 0.001) { // Log occasionally to avoid spam
                System.out.println("SmoothFontRenderer using custom font: " + renderer.getCurrentFontName());
            }
            return renderer;
        }
        return null;
    }
    
    /**
     * Draw smooth text with shadow
     */
    public float drawString(DrawContext context, String text, float x, float y, int color, boolean shadow) {
        if (text == null || text.isEmpty()) return 0;
        
        // Ensure alpha channel is set
        if ((color & 0xFF000000) == 0) {
            color |= 0xFF000000;
        }
        
        // Try to use custom font if available
        CustomFontRenderer customRenderer = getCustomRenderer();
        if (customRenderer != null && !customRenderer.isUsingDefaultFont()) {
            return customRenderer.drawString(context, text, x, y, color, shadow);
        }
        
        // Draw with Minecraft's text renderer
        if (shadow) {
            context.drawText(mc.textRenderer, text, (int)x, (int)y, color, true);
        } else {
            context.drawText(mc.textRenderer, text, (int)x, (int)y, color, false);
        }
        
        return getStringWidth(text);
    }
    
    /**
     * Draw centered smooth text
     */
    public float drawCenteredString(DrawContext context, String text, float x, float y, int color, boolean shadow) {
        if (text == null || text.isEmpty()) return 0;
        
        // Try to use custom font if available
        CustomFontRenderer customRenderer = getCustomRenderer();
        if (customRenderer != null && !customRenderer.isUsingDefaultFont()) {
            return customRenderer.drawCenteredString(context, text, x, y, color, shadow);
        }
        
        float width = getStringWidth(text);
        return drawString(context, text, x - width / 2f, y, color, shadow);
    }
    
    /**
     * Draw right-aligned smooth text
     */
    public float drawRightAlignedString(DrawContext context, String text, float x, float y, int color, boolean shadow) {
        if (text == null || text.isEmpty()) return 0;
        
        float width = getStringWidth(text);
        return drawString(context, text, x - width, y, color, shadow);
    }
    
    /**
     * Draw text with custom scale for ultra-smooth rendering
     */
    public float drawScaledString(DrawContext context, String text, float x, float y, float scale, int color, boolean shadow) {
        if (text == null || text.isEmpty()) return 0;
        
        // For now, just draw at normal scale (can be enhanced later with proper matrix operations)
        float width = drawString(context, text, x, y, color, shadow);
        return width * scale;
    }
    
    /**
     * Draw text with gradient color effect
     */
    public void drawGradientString(DrawContext context, String text, float x, float y, int color1, int color2, boolean shadow) {
        if (text == null || text.isEmpty()) return;
        
        // For now, use interpolated color (can be enhanced with per-character gradient)
        int avgColor = interpolateColor(color1, color2, 0.5f);
        drawString(context, text, x, y, avgColor, shadow);
    }
    
    /**
     * Draw text with outline for better visibility
     */
    public void drawStringWithOutline(DrawContext context, String text, float x, float y, int color, int outlineColor) {
        if (text == null || text.isEmpty()) return;
        
        // Draw outline in 8 directions
        float offset = 0.5f;
        drawString(context, text, x - offset, y, outlineColor, false);
        drawString(context, text, x + offset, y, outlineColor, false);
        drawString(context, text, x, y - offset, outlineColor, false);
        drawString(context, text, x, y + offset, outlineColor, false);
        drawString(context, text, x - offset, y - offset, outlineColor, false);
        drawString(context, text, x + offset, y - offset, outlineColor, false);
        drawString(context, text, x - offset, y + offset, outlineColor, false);
        drawString(context, text, x + offset, y + offset, outlineColor, false);
        
        // Draw main text
        drawString(context, text, x, y, color, false);
    }
    
    /**
     * Get string width
     */
    public float getStringWidth(String text) {
        if (text == null || text.isEmpty()) return 0;
        
        // Try to use custom font if available
        CustomFontRenderer customRenderer = getCustomRenderer();
        if (customRenderer != null && !customRenderer.isUsingDefaultFont()) {
            return customRenderer.getStringWidth(text);
        }
        
        return mc.textRenderer.getWidth(text);
    }
    
    /**
     * Get font height
     */
    public float getFontHeight() {
        // Try to use custom font if available
        CustomFontRenderer customRenderer = getCustomRenderer();
        if (customRenderer != null && !customRenderer.isUsingDefaultFont()) {
            return customRenderer.getFontHeight();
        }
        
        return mc.textRenderer.fontHeight;
    }
    
    /**
     * Trim text to fit within width
     */
    public String trimToWidth(String text, int width) {
        if (text == null) return "";
        return mc.textRenderer.trimToWidth(text, width);
    }
    
    /**
     * Wrap text to fit within width
     */
    public String wrapText(String text, int width) {
        if (text == null) return "";
        // Simple word wrapping
        StringBuilder wrapped = new StringBuilder();
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        
        for (String word : words) {
            String testLine = line.length() == 0 ? word : line + " " + word;
            if (getStringWidth(testLine) <= width) {
                line = new StringBuilder(testLine);
            } else {
                if (wrapped.length() > 0) wrapped.append("\n");
                wrapped.append(line);
                line = new StringBuilder(word);
            }
        }
        
        if (line.length() > 0) {
            if (wrapped.length() > 0) wrapped.append("\n");
            wrapped.append(line);
        }
        
        return wrapped.toString();
    }
    
    /**
     * Interpolate between two colors
     */
    private int interpolateColor(int color1, int color2, float t) {
        int a1 = (color1 >> 24) & 0xFF;
        int r1 = (color1 >> 16) & 0xFF;
        int g1 = (color1 >> 8) & 0xFF;
        int b1 = color1 & 0xFF;
        
        int a2 = (color2 >> 24) & 0xFF;
        int r2 = (color2 >> 16) & 0xFF;
        int g2 = (color2 >> 8) & 0xFF;
        int b2 = color2 & 0xFF;
        
        int a = (int) (a1 + (a2 - a1) * t);
        int r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t);
        int b = (int) (b1 + (b2 - b1) * t);
        
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
    
    /**
     * Draw text with fade effect
     */
    public void drawFadedString(DrawContext context, String text, float x, float y, int color, float alpha) {
        if (text == null || text.isEmpty()) return;
        
        int a = (int) ((color >> 24 & 0xFF) * alpha);
        int rgb = color & 0x00FFFFFF;
        int fadedColor = (a << 24) | rgb;
        
        drawString(context, text, x, y, fadedColor, true);
    }
}
