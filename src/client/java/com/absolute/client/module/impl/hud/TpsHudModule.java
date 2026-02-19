package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

public class TpsHudModule extends Module {
    private final ColorSetting backgroundColor;
    private final ColorSetting textColor;
    private final ColorSetting accentColor;
    private final BooleanSetting enableGlow;
    
    private int x = 5;
    private int y = 400;
    private float tps = 20.0f;
    private long lastUpdate = 0;
    private long[] tickTimes = new long[20];
    private int tickIndex = 0;
    
    public TpsHudModule() {
        super("TPS HUD", "Shows server TPS", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0xDD000000);
        this.textColor = new ColorSetting("Text Color", 0xFFFFFFFF);
        this.accentColor = new ColorSetting("Accent Color", 0xFF00DDFF);
        this.enableGlow = new BooleanSetting("Enable Glow", false);
        
        addSetting(backgroundColor);
        addSetting(textColor);
        addSetting(accentColor);
        addSetting(enableGlow);
    }
    
    @Override
    public void onTick() {
        if (!isEnabled()) return;
        
        long currentTime = System.currentTimeMillis();
        if (lastUpdate > 0) {
            tickTimes[tickIndex] = currentTime - lastUpdate;
            tickIndex = (tickIndex + 1) % tickTimes.length;
            
            long sum = 0;
            for (long time : tickTimes) {
                sum += time;
            }
            float avgTickTime = sum / (float) tickTimes.length;
            tps = Math.min(20.0f, 1000.0f / avgTickTime);
        }
        lastUpdate = currentTime;
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
        String text = String.format("TPS: %.1f", tps);
        int width = mc.textRenderer.getWidth(text) + 16;
        int height = 20;
        
        int color = tps >= 19 ? 0xFF00FF00 : tps >= 15 ? 0xFFFFFF00 : 0xFFFF0000;
        
        if (enableGlow.getValue()) {
            int glowColor = (color & 0x00FFFFFF) | 0x33000000;
            RenderUtil2.drawGlowAnimation(context, x - 2, y - 2, width + 4, height + 4, 10, glowColor);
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
            RenderUtil2.drawRoundedRect(context, x, y, width, height, 6, backgroundColor.getRGB());
        }
        RenderUtil2.drawRoundedRectOutline(context, x, y, width, height, 6, 1, (color & 0x00FFFFFF) | 0x88000000);
        
        context.drawText(mc.textRenderer, text, x + 8, y + 6, textColor.getRGB(), true);
    }
    
    public int getWidth() { return 100; }
    public int getHeight() { return 20; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 350; }
}
