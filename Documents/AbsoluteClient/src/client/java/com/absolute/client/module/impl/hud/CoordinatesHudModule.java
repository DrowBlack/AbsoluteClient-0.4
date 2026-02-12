package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

public class CoordinatesHudModule extends Module {
    private final ColorSetting backgroundColor;
    private final ColorSetting textColor;
    private final ColorSetting accentColor;
    private final BooleanSetting showNether;
    private final BooleanSetting showDecimals;
    private final ModeSetting displayMode;
    private final BooleanSetting enableGlow;
    
    private int x = 5;
    private int y = 450;
    
    public CoordinatesHudModule() {
        super("Coordinates", "Shows XYZ coordinates", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0xDD000000);
        this.textColor = new ColorSetting("Text Color", 0xFFFFFFFF);
        this.accentColor = new ColorSetting("Accent Color", 0xFF00FFFF);
        this.showNether = new BooleanSetting("Show Nether", true);
        this.showDecimals = new BooleanSetting("Show Decimals", false);
        this.displayMode = new ModeSetting("Display Mode", "Modern", "Modern", "Compact", "Detailed");
        this.enableGlow = new BooleanSetting("Enable Glow", false);
        
        addSetting(backgroundColor);
        addSetting(textColor);
        addSetting(accentColor);
        addSetting(showNether);
        addSetting(showDecimals);
        addSetting(displayMode);
        addSetting(enableGlow);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled() || mc.player == null) return;
        
        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();
        
        String text = "";
        switch (displayMode.getValue()) {
            case "Modern":
                if (showDecimals.getValue()) {
                    text = String.format("X: %.1f Y: %.1f Z: %.1f", x, y, z);
                } else {
                    text = String.format("X: %d Y: %d Z: %d", (int)x, (int)y, (int)z);
                }
                break;
            case "Compact":
                if (showDecimals.getValue()) {
                    text = String.format("%.1f, %.1f, %.1f", x, y, z);
                } else {
                    text = String.format("%d, %d, %d", (int)x, (int)y, (int)z);
                }
                break;
            case "Detailed":
                text = String.format("Position: [%d, %d, %d]", (int)x, (int)y, (int)z);
                if (showNether.getValue()) {
                    boolean isNether = mc.world != null && mc.world.getRegistryKey().getValue().getPath().contains("nether");
                    if (isNether) {
                        text += String.format(" OW: [%d, %d]", (int)(x * 8), (int)(z * 8));
                    } else {
                        text += String.format(" N: [%d, %d]", (int)(x / 8), (int)(z / 8));
                    }
                }
                break;
        }
        
        int width = mc.textRenderer.getWidth(text) + 16;
        int height = 20;
        
        if (enableGlow.getValue()) {
            int glowColor = (accentColor.getRGB() & 0x00FFFFFF) | 0x33000000;
            RenderUtil.drawGlow(context, this.x - 2, this.y - 2, width + 4, height + 4, 10, glowColor);
        }
        RenderUtil.drawRoundedRect(context, this.x, this.y, width, height, 6, backgroundColor.getRGB());
        RenderUtil.drawRoundedRectOutline(context, this.x, this.y, width, height, 6, 1, 
            (accentColor.getRGB() & 0x00FFFFFF) | 0x88000000);
        
        context.drawText(mc.textRenderer, text, this.x + 8, this.y + 6, textColor.getRGB(), true);
    }
    
    public int getWidth() { return 200; }
    public int getHeight() { return 20; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 450; }
}
