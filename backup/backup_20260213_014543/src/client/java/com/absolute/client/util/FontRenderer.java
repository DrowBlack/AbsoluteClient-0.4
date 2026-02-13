package com.absolute.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * Temporary wrapper around Minecraft's TextRenderer to bypass custom font rendering issues.
 * This ensures ClickGUI works while custom font support is fixed later.
 */
public class FontRenderer {

    public FontRenderer(String resourcePath, float size) {
        // Ignored for now
    }

    public float drawString(DrawContext ctx, String text, float x, float y, int color) {
        if (text == null) return 0;
        // Force fully opaque if alpha is 0 (fixing a common issue where color is 0x00FFFFFF)
        if ((color & 0xFF000000) == 0) color |= 0xFF000000;
        
        ctx.drawText(MinecraftClient.getInstance().textRenderer, text, (int)x, (int)y, color, false);
        return getWidth(text);
    }

    public float drawStringWithShadow(DrawContext ctx, String text, float x, float y, int color) {
        if (text == null) return 0;
        if ((color & 0xFF000000) == 0) color |= 0xFF000000;

        ctx.drawText(MinecraftClient.getInstance().textRenderer, text, (int)x, (int)y, color, true);
        return getWidth(text);
    }

    public float drawCenteredString(DrawContext ctx, String text, float x, float y, int color) {
        float w = getWidth(text);
        return drawStringWithShadow(ctx, text, x - w / 2f, y, color);
    }

    public float getWidth(String text) {
        if (text == null) return 0;
        return MinecraftClient.getInstance().textRenderer.getWidth(text);
    }

    public float getHeight() {
        return MinecraftClient.getInstance().textRenderer.fontHeight;
    }

    public float getSize() {
        return 9f; // Default MC font size
    }
    
    public String trimToWidth(String text, int width) {
        if (text == null) return "";
        return MinecraftClient.getInstance().textRenderer.trimToWidth(text, width);
    }
}
