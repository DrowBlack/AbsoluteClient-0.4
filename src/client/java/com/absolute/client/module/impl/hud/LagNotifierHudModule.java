package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

public class LagNotifierHudModule extends Module {
    private final ColorSetting warningColor;
    private final NumberSetting threshold;
    private int x = 0;
    private int y = 0;
    
    private long lastPacketTime = System.currentTimeMillis();
    private boolean isLagging = false;
    
    public LagNotifierHudModule() {
        super("Lag Notifier", "Shows server lag warning", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.warningColor = new ColorSetting("Warning Color", 0xFFFF0000);
        this.threshold = new NumberSetting("Threshold (ms)", 2000, 1000, 10000, 100);
        
        addSetting(warningColor);
        addSetting(threshold);
    }
    
    @Override
    public void onTick() {
        if (!isEnabled()) return;
        
        long currentTime = System.currentTimeMillis();
        long timeSinceLastPacket = currentTime - lastPacketTime;
        
        isLagging = timeSinceLastPacket > threshold.getValue();
    }
    
    @Override
    public void onPacketReceive(com.absolute.client.event.PacketEvent event) {
        if (isEnabled()) {
            lastPacketTime = System.currentTimeMillis();
        }
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled() || !isLagging) return;
        
        String text = "Server Not Responding!";
        int textWidth = mc.textRenderer.getWidth(text);
        int textHeight = mc.textRenderer.fontHeight;
        
        // Center of screen if x and y are 0
        int renderX = x;
        int renderY = y;
        
        if (x == 0 && y == 0) {
            renderX = (screenWidth - textWidth) / 2;
            renderY = screenHeight / 2 - 50;
        }
        
        // Draw background
        context.fill(renderX - 5, renderY - 3, renderX + textWidth + 5, renderY + textHeight + 3, 0xCC000000);
        
        // Draw border
        int borderColor = warningColor.getRGB();
        context.fill(renderX - 5, renderY - 3, renderX + textWidth + 5, renderY - 2, borderColor);
        context.fill(renderX - 5, renderY + textHeight + 2, renderX + textWidth + 5, renderY + textHeight + 3, borderColor);
        context.fill(renderX - 5, renderY - 3, renderX - 4, renderY + textHeight + 3, borderColor);
        context.fill(renderX + textWidth + 4, renderY - 3, renderX + textWidth + 5, renderY + textHeight + 3, borderColor);
        
        // Draw text with pulsing effect
        float pulse = (float) Math.abs(Math.sin(System.currentTimeMillis() / 200.0));
        int alpha = (int) (155 + pulse * 100);
        int color = (alpha << 24) | (warningColor.getRGB() & 0x00FFFFFF);
        
        context.drawText(mc.textRenderer, text, renderX, renderY, color, true);
    }
    
    public int getWidth() {
        return mc.textRenderer.getWidth("Server Not Responding!");
    }
    
    public int getHeight() {
        return mc.textRenderer.fontHeight;
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    public int getDefaultX() { return 0; }
    public int getDefaultY() { return 0; }
}
