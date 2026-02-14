package com.absolute.client.util;

import com.absolute.client.module.impl.client.FontManagerModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * GUI Font Renderer
 * Automatically uses custom fonts from FontManagerModule for GUI rendering
 */
public class GUIFontRenderer {
    
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static GUIFontRenderer instance;
    
    private GUIFontRenderer() {}
    
    public static GUIFontRenderer getInstance() {
        if (instance == null) {
            instance = new GUIFontRenderer();
        }
        return instance;
    }
    
    /**
     * Get the appropriate font renderer for GUI
     */
    private CustomFontRenderer getCustomRenderer() {
        FontManagerModule fontManager = FontManagerModule.getInstance();
        if (fontManager != null && !fontManager.isUsingDefaultGuiFont()) {
            return CustomFontRenderer.getInstance();
        }
        return null;
    }
    
    /**
     * Draw string
     */
    public float drawString(DrawContext ctx, String text, float x, float y, int color) {
        if (text == null || text.isEmpty()) return 0;
        
        CustomFontRenderer customRenderer = getCustomRenderer();
        if (customRenderer != null && !customRenderer.isUsingDefaultFont()) {
            return customRenderer.drawString(ctx, text, x, y, color, false);
        }
        
        // Use Minecraft's default renderer
        if ((color & 0xFF000000) == 0) color |= 0xFF000000;
        ctx.drawText(mc.textRenderer, text, (int)x, (int)y, color, false);
        return mc.textRenderer.getWidth(text);
    }
    
    /**
     * Draw string with shadow
     */
    public float drawStringWithShadow(DrawContext ctx, String text, float x, float y, int color) {
        if (text == null || text.isEmpty()) return 0;
        
        CustomFontRenderer customRenderer = getCustomRenderer();
        if (customRenderer != null && !customRenderer.isUsingDefaultFont()) {
            return customRenderer.drawString(ctx, text, x, y, color, true);
        }
        
        // Use Minecraft's default renderer
        if ((color & 0xFF000000) == 0) color |= 0xFF000000;
        ctx.drawText(mc.textRenderer, text, (int)x, (int)y, color, true);
        return mc.textRenderer.getWidth(text);
    }
    
    /**
     * Draw centered string
     */
    public float drawCenteredString(DrawContext ctx, String text, float x, float y, int color) {
        if (text == null || text.isEmpty()) return 0;
        
        float width = getWidth(text);
        return drawStringWithShadow(ctx, text, x - width / 2f, y, color);
    }
    
    /**
     * Get string width
     */
    public float getWidth(String text) {
        if (text == null || text.isEmpty()) return 0;
        
        CustomFontRenderer customRenderer = getCustomRenderer();
        if (customRenderer != null && !customRenderer.isUsingDefaultFont()) {
            return customRenderer.getStringWidth(text);
        }
        
        return mc.textRenderer.getWidth(text);
    }
    
    /**
     * Get font height
     */
    public float getHeight() {
        CustomFontRenderer customRenderer = getCustomRenderer();
        if (customRenderer != null && !customRenderer.isUsingDefaultFont()) {
            return customRenderer.getFontHeight();
        }
        
        return mc.textRenderer.fontHeight;
    }
    
    /**
     * Trim text to width
     */
    public String trimToWidth(String text, int width) {
        if (text == null) return "";
        
        CustomFontRenderer customRenderer = getCustomRenderer();
        if (customRenderer != null && !customRenderer.isUsingDefaultFont()) {
            // Simple trimming for custom fonts
            float currentWidth = 0;
            StringBuilder result = new StringBuilder();
            for (char c : text.toCharArray()) {
                float charWidth = customRenderer.getStringWidth(String.valueOf(c));
                if (currentWidth + charWidth > width) {
                    break;
                }
                result.append(c);
                currentWidth += charWidth;
            }
            return result.toString();
        }
        
        return mc.textRenderer.trimToWidth(text, width);
    }
}
