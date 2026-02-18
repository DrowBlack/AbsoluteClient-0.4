package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.gui.DrawContext;
import java.awt.Color;

public class SessionInfoHudModule extends Module {
    private final ColorSetting bgColor = new ColorSetting("Background Color", new Color(10, 10, 10, 76).getRGB());
    private final NumberSetting bgAlpha = new NumberSetting("Transparency", 76, 0, 255, 1);
    private final ColorSetting color = new ColorSetting("Color", 0xFFFFFFFF);
    private final com.absolute.client.settings.BooleanSetting useThemeColor = new com.absolute.client.settings.BooleanSetting("Use Theme Color", false);
    
    private int x = 10;
    private int y = 640;
    private int width = 120;
    private int height = 50;
    
    private long sessionStartTime = 0;
    private int kills = 0;
    private int deaths = 0;
    
    public SessionInfoHudModule() {
        super("SessionInfo", "Shows session statistics", Category.HUD, org.lwjgl.glfw.GLFW.GLFW_KEY_UNKNOWN);
        addSetting(bgColor);
        addSetting(bgAlpha);
        addSetting(useThemeColor);
        addSetting(color);
    }
    
    @Override
    public void onEnable() {
        super.onEnable();
        sessionStartTime = System.currentTimeMillis();
        kills = 0;
        deaths = 0;
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (mc.player == null) return;
        
        // Calculate session time
        long sessionTime = System.currentTimeMillis() - sessionStartTime;
        int hours = (int)(sessionTime / 3600000);
        int minutes = (int)((sessionTime % 3600000) / 60000);
        int seconds = (int)((sessionTime % 60000) / 1000);
        
        String timeText = String.format("Time: %02d:%02d:%02d", hours, minutes, seconds);
        String killsText = "Kills: " + kills;
        String deathsText = "Deaths: " + deaths;
        String kdText = "K/D: " + (deaths == 0 ? kills : String.format("%.2f", (float)kills / deaths));
        
        width = Math.max(
            Math.max(mc.textRenderer.getWidth(timeText), mc.textRenderer.getWidth(killsText)),
            Math.max(mc.textRenderer.getWidth(deathsText), mc.textRenderer.getWidth(kdText))
        ) + 20;
        height = 60;
        
        // Glass panel background
        int colorInt = bgColor.getRGB();
        int alphaValue = (int)bgAlpha.getValue().doubleValue();
        Color base = new Color(colorInt);
        Color finalColor = new Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);
        
        try {
            com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(
                context, x, y, width, height, 8, 
                finalColor, 8.0f, 1.0f
            );
        } catch (Exception e) {
            RenderUtil2.drawRoundedRect(context, x, y, width, height, 8, finalColor.getRGB());
        }
        
        // Title
        int titleColor = useThemeColor.getValue() ? com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : color.getRGB();
        context.drawText(mc.textRenderer, "Session Info", x + 10, y + 6, titleColor, true);
        
        // Stats
        context.drawText(mc.textRenderer, timeText, x + 10, y + 18, 0xFFAAAAAA, true);
        context.drawText(mc.textRenderer, killsText, x + 10, y + 29, 0xFF00FF00, true);
        context.drawText(mc.textRenderer, deathsText, x + 10, y + 40, 0xFFFF0000, true);
        context.drawText(mc.textRenderer, kdText, x + 10, y + 51, 0xFFFFFF00, true);
    }
    
    public void addKill() {
        kills++;
    }
    
    public void addDeath() {
        deaths++;
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
}
