package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerInfo;

public class ServerBrandHudModule extends Module {
    private final ColorSetting color = new ColorSetting("Color", 0xFFFFFFFF);
    private final com.absolute.client.settings.BooleanSetting useThemeColor = new com.absolute.client.settings.BooleanSetting("Use Theme Color", false);
    
    private int x = 10;
    private int y = 470;
    private int width = 100;
    private int height = 24;
    
    public ServerBrandHudModule() {
        super("ServerBrand", "Shows server name and ping", Category.HUD, org.lwjgl.glfw.GLFW.GLFW_KEY_UNKNOWN);
        addSetting(useThemeColor);
        addSetting(color);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (mc.player == null) return;
        
        String serverName = "Singleplayer";
        int ping = 0;
        
        if (mc.getCurrentServerEntry() != null) {
            ServerInfo serverInfo = mc.getCurrentServerEntry();
            serverName = serverInfo.name;
            
            if (mc.getNetworkHandler() != null) {
                PlayerListEntry playerEntry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                ping = playerEntry != null ? playerEntry.getLatency() : 0;
            }
        }
        
        // Truncate long server names
        if (mc.textRenderer.getWidth(serverName) > 150) {
            serverName = serverName.substring(0, 20) + "...";
        }
        
        String pingText = "Ping: " + ping + "ms";
        
        width = Math.max(mc.textRenderer.getWidth(serverName), mc.textRenderer.getWidth(pingText)) + 4;
        height = 24;
        
        // Background
        context.fill(x, y, x + width, y + height, 0x88000000);
        
        // Server name
        int nameColor = useThemeColor.getValue() ? com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : color.getRGB();
        context.drawText(mc.textRenderer, serverName, x + 2, y + 2, nameColor, true);
        
        // Ping with color
        int pingColor;
        if (useThemeColor.getValue()) {
            pingColor = com.absolute.client.ui.ThemeManager.getCurrentThemeColor();
        } else {
            pingColor = ping < 50 ? 0xFF00FF00 : ping < 100 ? 0xFFFFFF00 : ping < 200 ? 0xFFFF8800 : 0xFFFF0000;
        }
        context.drawText(mc.textRenderer, pingText, x + 2, y + 13, pingColor, true);
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
}
