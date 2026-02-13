package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

public class PingHudModule extends Module {
    private final ColorSetting color = new ColorSetting("Color", 0xFFFFFFFF);
    private final com.absolute.client.settings.BooleanSetting useThemeColor = new com.absolute.client.settings.BooleanSetting("Use Theme Color", false);
    
    private int x = 10;
    private int y = 350;
    private int width = 60;
    private int height = 12;
    
    public PingHudModule() {
        super("PingHud", "Shows your ping in milliseconds", Category.HUD, org.lwjgl.glfw.GLFW.GLFW_KEY_UNKNOWN);
        addSetting(useThemeColor);
        addSetting(color);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (mc.player == null || mc.getNetworkHandler() == null) return;
        
        PlayerListEntry playerEntry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        int ping = playerEntry != null ? playerEntry.getLatency() : 0;
        
        String text = "Ping: " + ping + "ms";
        width = mc.textRenderer.getWidth(text) + 4;
        height = 12;
        
        // Background
        context.fill(x, y, x + width, y + height, 0x88000000);
        
        // Ping color based on value or theme
        int pingColor;
        if (useThemeColor.getValue()) {
            pingColor = com.absolute.client.ui.ThemeManager.getCurrentThemeColor();
        } else {
            pingColor = ping < 50 ? 0xFF00FF00 : ping < 100 ? 0xFFFFFF00 : ping < 200 ? 0xFFFF8800 : 0xFFFF0000;
        }
        
        context.drawText(mc.textRenderer, text, x + 2, y + 2, pingColor, true);
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
}
