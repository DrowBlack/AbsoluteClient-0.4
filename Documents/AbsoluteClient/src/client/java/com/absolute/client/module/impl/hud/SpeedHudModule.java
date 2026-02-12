package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class SpeedHudModule extends Module {
    private final ColorSetting backgroundColor;
    private final ColorSetting textColor;
    private final ColorSetting accentColor;
    private final BooleanSetting showIcon;
    private final BooleanSetting showKmh;
    private final BooleanSetting enableGlow;
    
    private int x = 5;
    private int y = 200;
    private double lastX, lastY, lastZ;
    private double speed = 0;
    
    public SpeedHudModule() {
        super("Speed HUD", "Shows movement speed", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0xDD000000);
        this.textColor = new ColorSetting("Text Color", 0xFFFFFFFF);
        this.accentColor = new ColorSetting("Accent Color", 0xFF00FF88);
        this.showIcon = new BooleanSetting("Show Icon", true);
        this.showKmh = new BooleanSetting("Show KM/H", false);
        this.enableGlow = new BooleanSetting("Enable Glow", false);
        
        addSetting(backgroundColor);
        addSetting(textColor);
        addSetting(accentColor);
        addSetting(showIcon);
        addSetting(showKmh);
        addSetting(enableGlow);
    }
    
    @Override
    public void onTick() {
        if (!isEnabled() || mc.player == null) return;
        
        double deltaX = mc.player.getX() - lastX;
        double deltaY = mc.player.getY() - lastY;
        double deltaZ = mc.player.getZ() - lastZ;
        
        double distance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
        speed = distance * 20; // blocks per second
        
        lastX = mc.player.getX();
        lastY = mc.player.getY();
        lastZ = mc.player.getZ();
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
        String speedText;
        if (showKmh.getValue()) {
            speedText = String.format("%.2f km/h", speed * 3.6);
        } else {
            speedText = String.format("%.2f BPS", speed);
        }
        
        String icon = showIcon.getValue() ? "⚡ " : "";
        String text = icon + speedText;
        
        int width = mc.textRenderer.getWidth(text) + 16;
        int height = 20;
        
        // Background with glow
        if (enableGlow.getValue()) {
            int glowColor = (accentColor.getRGB() & 0x00FFFFFF) | 0x33000000;
            RenderUtil.drawGlow(context, x - 2, y - 2, width + 4, height + 4, 10, glowColor);
        }
        RenderUtil.drawRoundedRect(context, x, y, width, height, 6, backgroundColor.getRGB());
        
        // Border
        RenderUtil.drawRoundedRectOutline(context, x, y, width, height, 6, 1, 
            (accentColor.getRGB() & 0x00FFFFFF) | 0x88000000);
        
        // Text
        context.drawText(mc.textRenderer, text, x + 8, y + 6, textColor.getRGB(), true);
    }
    
    public int getWidth() { return 120; }
    public int getHeight() { return 20; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 200; }
}
