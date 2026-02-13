package com.absolute.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class CustomFontRenderer {
    
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static CustomFontRenderer instance;
    private String currentFontName = "Minecraft Default";
    
    private CustomFontRenderer() {}
    
    public static CustomFontRenderer getInstance() {
        if (instance == null) {
            instance = new CustomFontRenderer();
        }
        return instance;
    }
    
    public void setFont(String fontName, String fontPath) {
        this.currentFontName = fontName;
        System.out.println("Font changed to: " + fontName);
    }
    
    public float drawString(DrawContext context, String text, float x, float y, int color, boolean shadow) {
        if (text == null || text.isEmpty()) return 0;
        if ((color & 0xFF000000) == 0) color |= 0xFF000000;
        
        if (shadow) {
            context.drawText(mc.textRenderer, text, (int)x, (int)y, color, true);
        } else {
            context.drawText(mc.textRenderer, text, (int)x, (int)y, color, false);
        }
        return getStringWidth(text);
    }
    
    public float drawCenteredString(DrawContext context, String text, float x, float y, int color, boolean shadow) {
        if (text == null || text.isEmpty()) return 0;
        float width = getStringWidth(text);
        return drawString(context, text, x - width / 2f, y, color, shadow);
    }
    
    public float getStringWidth(String text) {
        if (text == null || text.isEmpty()) return 0;
        return mc.textRenderer.getWidth(text);
    }
    
    public float getFontHeight() {
        return mc.textRenderer.fontHeight;
    }
    
    public String getCurrentFontName() {
        return currentFontName;
    }
    
    public boolean isUsingDefaultFont() {
        return currentFontName.equals("Minecraft Default");
    }
}
