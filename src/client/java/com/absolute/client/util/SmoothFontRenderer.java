package com.absolute.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class SmoothFontRenderer {
    private static SmoothFontRenderer instance;
    
    public static SmoothFontRenderer getInstance() {
        if (instance == null) {
            instance = new SmoothFontRenderer();
        }
        return instance;
    }
    
    public void drawString(DrawContext context, String text, float x, float y, int color, boolean shadow) {
        if (shadow) {
            context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text, (int)x, (int)y, color);
        } else {
            context.drawText(MinecraftClient.getInstance().textRenderer, text, (int)x, (int)y, color, false);
        }
    }
    
    public void drawStringWithShadow(DrawContext context, String text, float x, float y, int color) {
        drawString(context, text, x, y, color, true);
    }
    
    public int getWidth(String text) {
        return MinecraftClient.getInstance().textRenderer.getWidth(text);
    }
    
    public int getHeight() {
        return MinecraftClient.getInstance().textRenderer.fontHeight;
    }
}
