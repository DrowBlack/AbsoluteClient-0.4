package com.absolute.client.util.font;

import net.minecraft.client.util.math.MatrixStack;
import java.awt.Font;

public class FontRenderer {
    
    public FontRenderer(Font font, float size) {
        // Todo: Implement font baking
    }

    public float getStringWidth(String text) {
        // Placeholder
        return text.length() * 5; 
    }

    public float getFontHeight() {
        return 9.0f;
    }

    public void drawString(MatrixStack matrices, String text, float x, float y, int color) {
        // Placeholder implementation using Minecraft's default font renderer until we port the full engine
        // Client.mc.textRenderer.draw(matrices, text, x, y, color);
    }
    
    public void drawString(MatrixStack matrices, String text, float x, float y, int color, boolean shadow) {
         drawString(matrices, text, x, y, color);
    }

    public void drawCenteredString(MatrixStack matrices, String text, float x, float y, int color) {
        float width = getStringWidth(text);
        drawString(matrices, text, x - width / 2f, y, color);
    }
}
