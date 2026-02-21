package com.absolute.client.hud;

import net.minecraft.client.gui.DrawContext;

public interface HudElement {
    String getName();
    
    void render(DrawContext context, int screenWidth, int screenHeight);
    
    int getWidth();
    
    int getHeight();
    
    boolean isEnabled();
    
    void setEnabled(boolean enabled);
    
    int getX();
    
    int getY();
    
    void setPosition(int x, int y);
    
    int getDefaultX();
    
    int getDefaultY();
}
