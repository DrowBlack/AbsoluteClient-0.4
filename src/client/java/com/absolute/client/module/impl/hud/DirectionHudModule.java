package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class DirectionHudModule extends Module {
    private final ColorSetting backgroundColor;
    private final ColorSetting textColor;
    private final ColorSetting accentColor;
    private final BooleanSetting showDegrees;
    private final BooleanSetting showAxis;
    private final ModeSetting displayMode;
    private final BooleanSetting enableGlow;
    
    private int x = 5;
    private int y = 250;
    
    public DirectionHudModule() {
        super("Direction HUD", "Shows facing direction", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0xDD000000);
        this.textColor = new ColorSetting("Text Color", 0xFFFFFFFF);
        this.accentColor = new ColorSetting("Accent Color", 0xFFFF8800);
        this.showDegrees = new BooleanSetting("Show Degrees", true);
        this.showAxis = new BooleanSetting("Show Axis", true);
        this.displayMode = new ModeSetting("Display Mode", "Compass", "Compass", "Simple", "Detailed");
        this.enableGlow = new BooleanSetting("Enable Glow", false);
        
        addSetting(backgroundColor);
        addSetting(textColor);
        addSetting(accentColor);
        addSetting(showDegrees);
        addSetting(showAxis);
        addSetting(displayMode);
        addSetting(enableGlow);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled() || mc.player == null) return;
        
        float yaw = MathHelper.wrapDegrees(mc.player.getYaw());
        String direction = getDirection(yaw);
        String axis = getAxis(yaw);
        
        String text = "";
        switch (displayMode.getValue()) {
            case "Compass":
                text = "➤ " + direction;
                if (showDegrees.getValue()) {
                    text += String.format(" (%.0f°)", (yaw + 180) % 360);
                }
                if (showAxis.getValue()) {
                    text += " [" + axis + "]";
                }
                break;
            case "Simple":
                text = direction;
                if (showDegrees.getValue()) {
                    text += String.format(" %.0f°", (yaw + 180) % 360);
                }
                break;
            case "Detailed":
                text = String.format("Facing: %s [%s] %.1f°", direction, axis, (yaw + 180) % 360);
                break;
        }
        
        int width = mc.textRenderer.getWidth(text) + 16;
        int height = 20;
        
        // Background with glow
        if (enableGlow.getValue()) {
            int glowColor = (accentColor.getRGB() & 0x00FFFFFF) | 0x33000000;
            RenderUtil2.drawGlowAnimation(context, x - 2, y - 2, width + 4, height + 4, 10, glowColor);
        }
                // Glass panel background
        int colorInt = backgroundColor.getRGB();
        int alphaValue = (colorInt >> 24) & 0xFF;
        java.awt.Color base = new java.awt.Color(colorInt);
        java.awt.Color finalColor = new java.awt.Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);
        
        try {
            com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(
                context, x, y, width, height, 6, 
                finalColor, 8.0f, 1.0f
            );
        } catch (Exception e) {
            RenderUtil2.drawRoundedRect(context, x, y, width, height, 6, backgroundColor.getRGB());
        }
        
        // Border
        RenderUtil2.drawRoundedRectOutline(context, x, y, width, height, 6, 1, 
            (accentColor.getRGB() & 0x00FFFFFF) | 0x88000000);
        
        // Text
        context.drawText(mc.textRenderer, text, x + 8, y + 6, textColor.getRGB(), true);
    }
    
    private String getDirection(float yaw) {
        yaw = (yaw + 180) % 360;
        if (yaw < 0) yaw += 360;
        
        if (yaw >= 337.5 || yaw < 22.5) return "North";
        if (yaw >= 22.5 && yaw < 67.5) return "NE";
        if (yaw >= 67.5 && yaw < 112.5) return "East";
        if (yaw >= 112.5 && yaw < 157.5) return "SE";
        if (yaw >= 157.5 && yaw < 202.5) return "South";
        if (yaw >= 202.5 && yaw < 247.5) return "SW";
        if (yaw >= 247.5 && yaw < 292.5) return "West";
        if (yaw >= 292.5 && yaw < 337.5) return "NW";
        return "N";
    }
    
    private String getAxis(float yaw) {
        yaw = (yaw + 180) % 360;
        if (yaw < 0) yaw += 360;
        
        if (yaw >= 315 || yaw < 45) return "-Z";
        if (yaw >= 45 && yaw < 135) return "+X";
        if (yaw >= 135 && yaw < 225) return "+Z";
        if (yaw >= 225 && yaw < 315) return "-X";
        return "-Z";
    }
    
    public int getWidth() { return 180; }
    public int getHeight() { return 20; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 250; }
}
