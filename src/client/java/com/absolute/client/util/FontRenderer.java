package com.absolute.client.util;

import com.absolute.client.module.impl.client.FontManagerModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * Font renderer with custom font support
 */
public class FontRenderer {
    
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public FontRenderer(String resourcePath, float size) {
        // Ignored for now
    }
    
    private float getGuiFontScale() {
        FontManagerModule fontManager = FontManagerModule.getInstance();
        if (fontManager != null && !fontManager.isUsingDefaultGuiFont()) {
            return getScaleForFont(fontManager.getGuiFontName());
        }
        return 1.0f;
    }
    
    private float getScaleForFont(String fontName) {
        switch (fontName) {
            case "Poppins-Medium": return 1.15f;
            case "Poppins-SemiBold": return 1.25f;
            case "Poppins-Light": return 0.9f;
            case "JetBrainsMono-Regular": return 0.85f;
            case "JetBrainsMono-Medium": return 0.95f;
            case "JetBrainsMono-Bold": return 1.1f;
            case "Greycliff CF Medium": return 1.2f;
            case "Greycliff CF Bold": return 1.3f;
            case "Comfortaa": return 1.1f;
            case "SF Bold": return 1.15f;
            case "MuseoSans 700": return 1.25f;
            default: return 1.0f;
        }
    }

    public float drawString(DrawContext ctx, String text, float x, float y, int color) {
        if (text == null) return 0;
        if ((color & 0xFF000000) == 0) color |= 0xFF000000;
        
        ctx.drawText(mc.textRenderer, text, (int)x, (int)y, color, false);
        return getWidth(text);
    }

    public float drawStringWithShadow(DrawContext ctx, String text, float x, float y, int color) {
        if (text == null) return 0;
        if ((color & 0xFF000000) == 0) color |= 0xFF000000;

        ctx.drawText(mc.textRenderer, text, (int)x, (int)y, color, true);
        return getWidth(text);
    }

    public float drawCenteredString(DrawContext ctx, String text, float x, float y, int color) {
        float w = getWidth(text);
        return drawStringWithShadow(ctx, text, x - w / 2f, y, color);
    }

    public float getWidth(String text) {
        if (text == null) return 0;
        return mc.textRenderer.getWidth(text) * getGuiFontScale();
    }

    public float getHeight() {
        return mc.textRenderer.fontHeight * getGuiFontScale();
    }

    public float getSize() {
        return 9f * getGuiFontScale();
    }
    
    public String trimToWidth(String text, int width) {
        if (text == null) return "";
        float scale = getGuiFontScale();
        return mc.textRenderer.trimToWidth(text, (int)(width / scale));
    }
}
