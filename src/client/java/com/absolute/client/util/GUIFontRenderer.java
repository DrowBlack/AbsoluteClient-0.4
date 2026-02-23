package com.absolute.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class GUIFontRenderer {
    private static GUIFontRenderer instance;
    
    public static GUIFontRenderer getInstance() {
        if (instance == null) {
            instance = new GUIFontRenderer();
        }
        return instance;
    }
    
    public void drawString(DrawContext context, String text, float x, float y, int color) {
        context.drawText(MinecraftClient.getInstance().textRenderer, text, (int)x, (int)y, color, false);
    }
    
    public void drawStringWithShadow(DrawContext context, String text, float x, float y, int color) {
        context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text, (int)x, (int)y, color);
    }
    
    public int getWidth(String text) {
        return MinecraftClient.getInstance().textRenderer.getWidth(text);
    }
    
    public int getHeight() {
        return MinecraftClient.getInstance().textRenderer.fontHeight;
    }
}
