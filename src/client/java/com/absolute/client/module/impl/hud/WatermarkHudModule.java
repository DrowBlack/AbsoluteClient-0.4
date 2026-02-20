package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;
import java.awt.Color;

public class WatermarkHudModule extends Module {
    private final ColorSetting bgColor = new ColorSetting("Background Color", new Color(10, 10, 10, 76).getRGB());
    private final NumberSetting bgAlpha = new NumberSetting("Transparency", 76, 0, 255, 1);
    private final ColorSetting textColor = new ColorSetting("Text Color", 0xFF8B7FFF);
    private final BooleanSetting useThemeColor = new BooleanSetting("Use Theme Color", false);
    private final BooleanSetting showUsername = new BooleanSetting("Show Username", true);
    private final BooleanSetting showPing = new BooleanSetting("Show Ping", true);
    private final BooleanSetting showFPS = new BooleanSetting("Show FPS", true);
    
    private int x = 5;
    private int y = 5;
    
    public WatermarkHudModule() {
        super("Watermark", "Shows client watermark", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(bgColor);
        addSetting(bgAlpha);
        addSetting(textColor);
        addSetting(useThemeColor);
        addSetting(showUsername);
        addSetting(showPing);
        addSetting(showFPS);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
        // STRICT SAFETY: Push matrix and reset color
        context.getMatrices().push();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        String text = "Absolute Client";
        
        // Oyuncu ismi
        String username = "";
        if (showUsername.getValue() && mc.player != null) {
            username = mc.player.getName().getString();
        }
        
        // Ping bilgisi
        String pingText = "";
        if (showPing.getValue() && mc.player != null && mc.getNetworkHandler() != null) {
            var playerEntry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            int ping = playerEntry != null ? playerEntry.getLatency() : 0;
            pingText = ping + "ms";
        }
        
        // FPS bilgisi
        String fpsText = "";
        if (showFPS.getValue()) {
            int fps = mc.getCurrentFps();
            fpsText = fps + "fps";
        }
        
        // Dinamik text oluştur
        String displayText = text;
        if (showUsername.getValue() && !username.isEmpty()) {
            displayText += " | 👤 " + username;
        }
        if (showPing.getValue() && !pingText.isEmpty()) {
            displayText += " | 📶 " + pingText;
        }
        if (showFPS.getValue() && !fpsText.isEmpty()) {
            displayText += " | 📊 " + fpsText;
        }
        
        int textWidth = mc.textRenderer.getWidth(displayText);
        int width = textWidth + 20;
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
        
        // Text color
        int displayColor = useThemeColor.getValue() ? 
            com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : 
            textColor.getRGB();
        
        // Draw text
        context.drawText(mc.textRenderer, displayText, x + 10, y + 6, displayColor, true);
        
        // STRICT SAFETY: Restore state
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        context.getMatrices().pop();
    }
    
    public int getWidth() {
        // Dinamik genişlik
        if (mc == null || mc.textRenderer == null) return 150;
        
        String text = "Absolute Client";
        if (showUsername.getValue()) text += " | 👤 Player";
        if (showPing.getValue()) text += " | 📶 0ms";
        if (showFPS.getValue()) text += " | 📊 60fps";
        
        return mc.textRenderer.getWidth(text) + 20;
    }
    
    public int getHeight() {
        return 20;
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 5; }
}
