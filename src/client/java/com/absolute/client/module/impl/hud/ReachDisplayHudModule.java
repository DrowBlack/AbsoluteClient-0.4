package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import org.lwjgl.glfw.GLFW;

public class ReachDisplayHudModule extends Module {
    private final ColorSetting backgroundColor;
    private final ColorSetting textColor;
    private final ColorSetting accentColor;
    private final BooleanSetting enableGlow;
    
    private int x = 5;
    private int y = 425;
    private double lastReach = 0.0;
    private long lastHitTime = 0;
    
    public ReachDisplayHudModule() {
        super("Reach Display", "Shows last hit reach", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0xDD000000);
        this.textColor = new ColorSetting("Text Color", 0xFFFFFFFF);
        this.accentColor = new ColorSetting("Accent Color", 0xFFFF00FF);
        this.enableGlow = new BooleanSetting("Enable Glow", false);
        
        addSetting(backgroundColor);
        addSetting(textColor);
        addSetting(accentColor);
        addSetting(enableGlow);
    }
    
    public void onHit(Entity target) {
        if (!isEnabled() || mc.player == null) return;
        
        lastReach = mc.player.distanceTo(target);
        lastHitTime = System.currentTimeMillis();
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
        boolean isHudEditor = mc.currentScreen instanceof com.absolute.client.hud.core.HudEditorScreen;
        double displayReach = isHudEditor ? 3.2 : lastReach;
        
        if (displayReach == 0.0 && !isHudEditor) return;
        if (System.currentTimeMillis() - lastHitTime > 3000 && !isHudEditor) return;
        
        String text = String.format("Reach: %.2f blocks", displayReach);
        int width = mc.textRenderer.getWidth(text) + 16;
        int height = 20;
        
        if (enableGlow.getValue()) {
            int glowColor = (accentColor.getRGB() & 0x00FFFFFF) | 0x33000000;
            RenderUtil.drawGlow(context, x - 2, y - 2, width + 4, height + 4, 10, glowColor);
        }
                // Glass panel background
        int colorInt = backgroundColor.getRGB();
        int alphaValue = (colorInt >> 24) & 0xFF;
        java.awt.Color base = new java.awt.Color(colorInt);
        java.awt.Color finalColor = new java.awt.Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);
        
        try {
            com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(
                context, x, y, width, height, 6, 
                finalColor, 8.0f, 1.0f
            );
        } catch (Exception e) {
            RenderUtil.drawRoundedRect(context, x, y, width, height, 6, backgroundColor.getRGB());
        }
        RenderUtil.drawRoundedRectOutline(context, x, y, width, height, 6, 1, 
            (accentColor.getRGB() & 0x00FFFFFF) | 0x88000000);
        
        context.drawText(mc.textRenderer, text, x + 8, y + 6, textColor.getRGB(), true);
    }
    
    public int getWidth() { return 150; }
    public int getHeight() { return 20; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 350; }
}
