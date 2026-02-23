package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ServerInfo;
import org.lwjgl.glfw.GLFW;
import java.awt.Color;

public class ServerBrandHudModule extends Module {
    private final ColorSetting bgColor = new ColorSetting("Background Color", new Color(10, 10, 10, 76).getRGB());
    private final NumberSetting bgAlpha = new NumberSetting("Transparency", 76, 0, 255, 1);
    private final ColorSetting textColor = new ColorSetting("Text Color", 0xFFFFFFFF);
    private final BooleanSetting useThemeColor = new BooleanSetting("Use Theme Color", false);
    private final BooleanSetting showSpeed = new BooleanSetting("Show Speed", true);
    private final BooleanSetting showTime = new BooleanSetting("Show Time", true);
    private final BooleanSetting showUsername = new BooleanSetting("Show Username", true);
    private final BooleanSetting showFPS = new BooleanSetting("Show FPS", true);
    
    private int x = 10;
    private int y = 470;
    
    public ServerBrandHudModule() {
        super("ServerBrand", "Shows server info with glass panel", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(bgColor);
        addSetting(bgAlpha);
        addSetting(textColor);
        addSetting(useThemeColor);
        addSetting(showSpeed);
        addSetting(showTime);
        addSetting(showUsername);
        addSetting(showFPS);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (mc.player == null) return;
        
        // STRICT SAFETY: Push matrix and reset color
        context.getMatrices().push();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        // Server bilgileri
        String serverName = "Singleplayer";
        
        if (mc.getCurrentServerEntry() != null) {
            ServerInfo serverInfo = mc.getCurrentServerEntry();
            serverName = serverInfo.name;
        }
        
        // Truncate long server names
        if (mc.textRenderer.getWidth(serverName) > 120) {
            serverName = serverName.substring(0, 15) + "...";
        }
        
        // Saat bilgisi
        String timeText = "";
        if (showTime.getValue()) {
            long time = System.currentTimeMillis();
            int hours = (int) ((time / 3600000) % 24);
            int minutes = (int) ((time / 60000) % 60);
            int seconds = (int) ((time / 1000) % 60);
            timeText = String.format("%02d:%02d:%02d", hours, minutes, seconds);
        }
        
        // Hız bilgisi (bps - blocks per second)
        String speedText = "";
        if (showSpeed.getValue() && mc.player != null) {
            double dx = mc.player.getX() - mc.player.prevX;
            double dz = mc.player.getZ() - mc.player.prevZ;
            double speed = Math.sqrt(dx * dx + dz * dz) * 20.0;
            speedText = String.format("%5.1f bps", speed); // 5 karakter genişlik
        }
        
        // Oyuncu ismi
        String username = "";
        if (showUsername.getValue() && mc.player != null) {
            username = mc.player.getName().getString();
        }
        
        // FPS bilgisi
        String fpsText = "";
        if (showFPS.getValue()) {
            int fps = mc.getCurrentFps();
            fpsText = fps + "fps";
        }
        
        // Panel boyutları - DİNAMİK GENİŞLİK (sadece gösterilen bilgilere göre)
        String displayText = serverName;
        if (showTime.getValue()) displayText += " | " + timeText;
        if (showSpeed.getValue()) displayText += " | ⚡ " + speedText;
        if (showUsername.getValue()) displayText += " | 👤 " + username;
        if (showFPS.getValue()) displayText += " | 📊 " + fpsText;
        
        int width = mc.textRenderer.getWidth(displayText) + 30; // Dinamik genişlik
        int height = 20;
        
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
        
        // Text rendering
        int textX = x + 10;
        int textY = y + 6;
        
        // Renk seçimi
        int displayColor = useThemeColor.getValue() ? 
            com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : 
            textColor.getRGB();
        
        // Server icon
        context.drawText(mc.textRenderer, "∅", textX, textY, displayColor, false);
        textX += mc.textRenderer.getWidth("∅ ");
        
        // Server name
        context.drawText(mc.textRenderer, serverName, textX, textY, displayColor, false);
        textX += mc.textRenderer.getWidth(serverName);
        
        // Time
        if (showTime.getValue()) {
            context.drawText(mc.textRenderer, " | ", textX, textY, displayColor, false);
            textX += mc.textRenderer.getWidth(" | ");
            context.drawText(mc.textRenderer, timeText, textX, textY, displayColor, false);
            textX += mc.textRenderer.getWidth(timeText);
        }
        
        // Speed
        if (showSpeed.getValue()) {
            context.drawText(mc.textRenderer, " | ", textX, textY, displayColor, false);
            textX += mc.textRenderer.getWidth(" | ");
            context.drawText(mc.textRenderer, "⚡ ", textX, textY, displayColor, false);
            textX += mc.textRenderer.getWidth("⚡ ");
            context.drawText(mc.textRenderer, speedText, textX, textY, displayColor, false);
            textX += mc.textRenderer.getWidth(speedText);
        }
        
        // Username
        if (showUsername.getValue()) {
            context.drawText(mc.textRenderer, " | ", textX, textY, displayColor, false);
            textX += mc.textRenderer.getWidth(" | ");
            context.drawText(mc.textRenderer, "👤 ", textX, textY, displayColor, false);
            textX += mc.textRenderer.getWidth("👤 ");
            context.drawText(mc.textRenderer, username, textX, textY, displayColor, false);
            textX += mc.textRenderer.getWidth(username);
        }
        
        // FPS
        if (showFPS.getValue()) {
            context.drawText(mc.textRenderer, " | ", textX, textY, displayColor, false);
            textX += mc.textRenderer.getWidth(" | ");
            context.drawText(mc.textRenderer, "📊 ", textX, textY, displayColor, false);
            textX += mc.textRenderer.getWidth("📊 ");
            context.drawText(mc.textRenderer, fpsText, textX, textY, displayColor, false);
        }
        
        // STRICT SAFETY: Restore state
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        context.getMatrices().pop();
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    
    public int getWidth() { 
        // Dinamik genişlik hesapla
        if (mc == null || mc.textRenderer == null) return 200;
        
        String text = "Singleplayer";
        if (showTime.getValue()) text += " | 00:00:00";
        if (showSpeed.getValue()) text += " | ⚡   0.0 bps";
        if (showUsername.getValue()) text += " | 👤 Player";
        if (showFPS.getValue()) text += " | 📊 60fps";
        
        return mc.textRenderer.getWidth(text) + 30;
    }
    
    public int getHeight() { 
        return 20;
    }
    
    public void setPosition(int x, int y) { 
        this.x = x; 
        this.y = y; 
    }
    
    public int getDefaultX() { return 10; }
    public int getDefaultY() { return 470; }
}
