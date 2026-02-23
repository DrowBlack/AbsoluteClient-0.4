package com.absolute.client.hud.impl;

import com.absolute.client.hud.HudElement;
import com.absolute.client.ui.ThemeManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class FpsHud implements HudElement {
    private boolean enabled = false;
    private int x = 10;
    private int y = 30;
    private final int defaultX = 10;
    private final int defaultY = 30;
    
    @Override
    public String getName() {
        return "FPS";
    }
    
    @Override
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int fps = mc.getCurrentFps();
        
        String text = "FPS: " + fps;
        int color = ThemeManager.getCurrentThemeColor();
        
        context.drawText(mc.textRenderer, text, x, y, color, true);
    }
    
    @Override
    public int getWidth() {
        MinecraftClient mc = MinecraftClient.getInstance();
        String text = "FPS: 9999"; // Max width estimate
        return mc.textRenderer.getWidth(text);
    }
    
    @Override
    public int getHeight() {
        MinecraftClient mc = MinecraftClient.getInstance();
        return mc.textRenderer.fontHeight;
    }
    
    @Override
    public boolean isEnabled() {
        return enabled;
    }
    
    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
    @Override
    public int getX() {
        return x;
    }
    
    @Override
    public int getY() {
        return y;
    }
    
    @Override
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    @Override
    public int getDefaultX() {
        return defaultX;
    }
    
    @Override
    public int getDefaultY() {
        return defaultY;
    }
}
