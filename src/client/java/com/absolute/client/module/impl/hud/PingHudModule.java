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
    
    private float pingAnim = 0;
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled() || mc.player == null || mc.getNetworkHandler() == null) return;
        
        context.getMatrices().push();
        
        net.minecraft.client.network.PlayerListEntry playerEntry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        int ping = playerEntry != null ? playerEntry.getLatency() : 0;
        
        // Smooth animation
        pingAnim += (ping - pingAnim) * 0.05f;
        
        String value = Math.round(pingAnim) + " ms";
        
        int valueW = com.absolute.client.util.RenderUtil2.getTextWidth(value);
        int panelWidth = valueW + 8;
        int panelHeight = 15;
        
        // Background
        int bg = new java.awt.Color(10, 10, 10, 76).getRGB();
        
        // Theme or custom color
        int displayColor = useThemeColor.getValue() ? 
            com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : 
            color.getRGB();
        
        float textY = y + (panelHeight - com.absolute.client.util.RenderUtil2.getFontHeight()) / 2f + 0.5f;
        
        com.absolute.client.util.RenderUtil2.drawRoundedRect(context, x, y, panelWidth, panelHeight, 4, bg);
        com.absolute.client.util.RenderUtil2.drawText(context, value, x + 4, textY, displayColor, false);
        
        width = panelWidth;
        height = panelHeight;
        
        context.getMatrices().pop();
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
}
