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
    
    private float tpsAnim = 20.0f;
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
        context.getMatrices().push();
        
        // Smooth animation
        tpsAnim += (tps - tpsAnim) * 0.05f;
        
        String value = String.format("%.1f TPS", tpsAnim);
        
        int valueW = RenderUtil2.getTextWidth(value);
        int panelWidth = valueW + 8;
        int panelHeight = 15;
        
        // Background
        int baseBgInt = backgroundColor.getRGB();
        int alphaValue = (baseBgInt >> 24) & 0xFF;
        java.awt.Color bgBase = new java.awt.Color(baseBgInt);
        int bg = new java.awt.Color(bgBase.getRed(), bgBase.getGreen(), bgBase.getBlue(), alphaValue).getRGB();
        
        int displayColor = accentColor.getRGB();
        
        float textY = y + (panelHeight - RenderUtil2.getFontHeight()) / 2f + 0.5f;
        
        RenderUtil2.drawRoundedRect(context, x, y, panelWidth, panelHeight, 4, bg);
        RenderUtil2.drawText(context, value, x + 4, textY, displayColor, false);
        
        context.getMatrices().pop();
    }
    
    public int getWidth() { return 100; }
    public int getHeight() { return 20; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 350; }
}
