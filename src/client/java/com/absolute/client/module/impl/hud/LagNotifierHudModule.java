package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;
import java.awt.Color;

public class LagNotifierHudModule extends Module {
    private final ColorSetting bgColor = new ColorSetting("Background Color", new Color(255, 0, 0, 200).getRGB());
    private final NumberSetting bgAlpha = new NumberSetting("Transparency", 200, 0, 255, 1);
    private final ColorSetting textColor = new ColorSetting("Text Color", 0xFFFF0000);

    private int x = 0;
    private int y = 0;
    
    private long lastPacketTime = System.currentTimeMillis();
    private boolean isLagging = false;
    
    public LagNotifierHudModule() {
        super("Lag Notifier", "Shows server lag warning", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(bgColor);
        addSetting(bgAlpha);
        addSetting(textColor);
    }
    
    @Override
    public void onTick() {
        if (!isEnabled()) return;
        
        long currentTime = System.currentTimeMillis();
        long timeSinceLastPacket = currentTime - lastPacketTime;
        
        isLagging = timeSinceLastPacket > 2000;
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled() || !isLagging) return;
        
        String text = "⚠ Server Not Responding!";
        int textWidth = mc.textRenderer.getWidth(text);
        
        // Center of screen
        int renderX = (screenWidth - textWidth) / 2;
        int renderY = screenHeight / 2 - 50;
        
        int width = textWidth + 20;
        int height = 20;
        
        // Glass panel background
        int colorInt = bgColor.getRGB();
        int alphaValue = (int)bgAlpha.getValue().doubleValue();
        Color base = new Color(colorInt);
        Color finalColor = new Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);
        
        try {
            com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(
                context, renderX - 10, renderY - 4, width, height, 8, 
                finalColor, 8.0f, 1.0f
            );
        } catch (Exception e) {
            RenderUtil2.drawRoundedRect(context, renderX - 10, renderY - 4, width, height, 8, finalColor.getRGB());
        }
        
        // Pulsing text
        float pulse = (float) Math.abs(Math.sin(System.currentTimeMillis() / 200.0));
        int alpha = (int) (155 + pulse * 100);
        int color = (alpha << 24) | (textColor.getRGB() & 0x00FFFFFF);
        
        context.drawText(mc.textRenderer, text, renderX, renderY, color, true);
    }
    
    public int getWidth() { return 200; }
    public int getHeight() { return 20; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 0; }
    public int getDefaultY() { return 0; }
}
