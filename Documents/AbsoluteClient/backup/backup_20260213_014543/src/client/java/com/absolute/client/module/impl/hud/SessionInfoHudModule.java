package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import net.minecraft.client.gui.DrawContext;

public class SessionInfoHudModule extends Module {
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
        ) + 4;
        height = 52;
        
        // Background
        context.fill(x, y, x + width, y + height, 0x88000000);
        
        // Title
        int titleColor = useThemeColor.getValue() ? com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : color.getRGB();
        context.drawText(mc.textRenderer, "Session Info", x + 2, y + 2, titleColor, true);
        
        // Stats
        context.drawText(mc.textRenderer, timeText, x + 2, y + 13, 0xFFAAAAAA, true);
        context.drawText(mc.textRenderer, killsText, x + 2, y + 23, 0xFF00FF00, true);
        context.drawText(mc.textRenderer, deathsText, x + 2, y + 33, 0xFFFF0000, true);
        context.drawText(mc.textRenderer, kdText, x + 2, y + 43, 0xFFFFFF00, true);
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
