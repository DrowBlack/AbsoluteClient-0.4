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
    
    private float yawAnim = 0;
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled() || mc.player == null) return;
        
        context.getMatrices().push();
        
        float yaw = net.minecraft.util.math.MathHelper.wrapDegrees(mc.player.getYaw());
        yawAnim += (yaw - yawAnim) * 0.05f;
        
        String direction = getDirection(yawAnim);
        String axis = getAxis(yawAnim);
        
        String value = direction;
        if (showDegrees.getValue()) {
            value += String.format(" %.0f°", (yawAnim + 180) % 360);
        }
        if (showAxis.getValue()) {
            value += " [" + axis + "]";
        }
        
        int valueW = RenderUtil2.getTextWidth(value);
        int panelWidth = valueW + 8;
        int panelHeight = 15;
        
        // Background
        int baseBgInt = backgroundColor.getRGB();
        int alphaValue = (baseBgInt >> 24) & 0xFF;
        java.awt.Color bgBase = new java.awt.Color(baseBgInt);
        int bg = new java.awt.Color(bgBase.getRed(), bgBase.getGreen(), bgBase.getBlue(), alphaValue).getRGB();
        
        int displayColor = accentColor.getRGB();
        
        float textY = y + (panelHeight - RenderUtil2.getFontHeight()) / 2f + 0.5f;
        
        RenderUtil2.drawRoundedRect(context, x, y, panelWidth, panelHeight, 4, bg);
        RenderUtil2.drawText(context, value, x + 4, textY, displayColor, false);
        
        context.getMatrices().pop();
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
