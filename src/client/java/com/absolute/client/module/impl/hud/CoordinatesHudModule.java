package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

public class CoordinatesHudModule extends Module {
    private final ColorSetting backgroundColor;
    private final ColorSetting textColor;
    private final ColorSetting accentColor;
    private final ColorSetting gradientStartColor;
    private final ColorSetting gradientEndColor;
    private final BooleanSetting showNether;
    private final BooleanSetting showDecimals;
    private final ModeSetting displayMode;
    private final ModeSetting colorMode;
    private final BooleanSetting enableGlow;
    private final NumberSetting panelScale;
    
    private int x = 5;
    private int y = 160;
    
    public CoordinatesHudModule() {
        super("Coordinates", "Shows XYZ coordinates", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0x2D1A1A2E);
        this.textColor = new ColorSetting("Text Color", 0xFFE0E0E0);
        this.accentColor = new ColorSetting("Accent Color", 0xFF8B7FFF);
        this.gradientStartColor = new ColorSetting("Gradient Start", 0xFF8B7FFF);
        this.gradientEndColor = new ColorSetting("Gradient End", 0xFF00FFFF);
        this.showNether = new BooleanSetting("Show Nether", true);
        this.showDecimals = new BooleanSetting("Show Decimals", false);
        this.displayMode = new ModeSetting("Display Mode", "Glass", "Glass", "Modern", "Compact", "Detailed", "Classic");
        this.colorMode = new ModeSetting("Color Mode", "Static", "Static", "Theme", "Gradient");
        this.enableGlow = new BooleanSetting("Enable Glow", false);
        this.panelScale = new NumberSetting("Panel Scale", 1.0, 0.5, 2.0, 0.1);
        
        addSetting(displayMode);
        addSetting(panelScale);
        addSetting(colorMode);
        addSetting(backgroundColor);
        addSetting(textColor);
        addSetting(accentColor);
        addSetting(gradientStartColor);
        addSetting(gradientEndColor);
        addSetting(showNether);
        addSetting(showDecimals);
        addSetting(enableGlow);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled() || mc.player == null) return;
        
        double x = mc.player.getX();
        double y = mc.player.getY();
        double z = mc.player.getZ();
        
        String text = "";
        int width = 0;
        int height = 0;
        
        switch (displayMode.getValue()) {
            case "Glass":
                // Glass style: Clean, compact format
                if (showDecimals.getValue()) {
                    text = String.format("%.1f %.1f %.1f", x, y, z);
                } else {
                    text = String.format("%d %d %d", (int)x, (int)y, (int)z);
                }
                width = mc.textRenderer.getWidth(text) + 12;
                height = 18;
                
                // Glass morphism panel
                RenderUtil.drawGlassMorphismPanel(context, this.x, this.y, width, height, 8, backgroundColor.getRGB(), getCoordColor());
                context.drawText(mc.textRenderer, text, this.x + 6, this.y + 5, textColor.getRGB(), false);
                break;
                
            case "Modern":
                if (showDecimals.getValue()) {
                    text = String.format("X: %.1f Y: %.1f Z: %.1f", x, y, z);
                } else {
                    text = String.format("X: %d Y: %d Z: %d", (int)x, (int)y, (int)z);
                }
                width = mc.textRenderer.getWidth(text) + 16;
                height = 20;
                
                if (enableGlow.getValue()) {
                    int glowColor = (getCoordColor() & 0x00FFFFFF) | 0x33000000;
                    RenderUtil.drawGlow(context, this.x - 2, this.y - 2, width + 4, height + 4, 10, glowColor);
                }
                RenderUtil.drawRoundedRect(context, this.x, this.y, width, height, 6, backgroundColor.getRGB());
                RenderUtil.drawRoundedRectOutline(context, this.x, this.y, width, height, 6, 1, 
                    (getCoordColor() & 0x00FFFFFF) | 0x88000000);
                context.drawText(mc.textRenderer, text, this.x + 8, this.y + 6, textColor.getRGB(), true);
                break;
                
            case "Compact":
                if (showDecimals.getValue()) {
                    text = String.format("%.1f, %.1f, %.1f", x, y, z);
                } else {
                    text = String.format("%d, %d, %d", (int)x, (int)y, (int)z);
                }
                width = mc.textRenderer.getWidth(text) + 12;
                height = 18;
                
                RenderUtil.drawGlassMorphismPanel(context, this.x, this.y, width, height, 6, 0x2D000000, getCoordColor());
                context.drawText(mc.textRenderer, text, this.x + 6, this.y + 5, textColor.getRGB(), false);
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
                width = mc.textRenderer.getWidth(text) + 16;
                height = 20;
                
                if (enableGlow.getValue()) {
                    int glowColor = (getCoordColor() & 0x00FFFFFF) | 0x33000000;
                    RenderUtil.drawGlow(context, this.x - 2, this.y - 2, width + 4, height + 4, 10, glowColor);
                }
                RenderUtil.drawRoundedRect(context, this.x, this.y, width, height, 6, backgroundColor.getRGB());
                RenderUtil.drawRoundedRectOutline(context, this.x, this.y, width, height, 6, 1, 
                    (getCoordColor() & 0x00FFFFFF) | 0x88000000);
                context.drawText(mc.textRenderer, text, this.x + 8, this.y + 6, textColor.getRGB(), true);
                break;
                
            case "Classic":
                // Classic mode: Simple black background, white text
                if (showDecimals.getValue()) {
                    text = String.format("XYZ: %.1f %.1f %.1f", x, y, z);
                } else {
                    text = String.format("XYZ: %d %d %d", (int)x, (int)y, (int)z);
                }
                width = mc.textRenderer.getWidth(text) + 8;
                height = mc.textRenderer.fontHeight + 4;
                
                // Simple black background
                context.fill(this.x, this.y, this.x + width, this.y + height, 0xC0000000);
                
                // White text
                context.drawText(mc.textRenderer, text, this.x + 4, this.y + 2, 0xFFFFFFFF, false);
                break;
        }
    }
    
    private int getCoordColor() {
        String mode = colorMode.getValue();
        
        if (mode.equals("Gradient")) {
            // Animated gradient
            float t = (System.currentTimeMillis() % 3000) / 3000.0f;
            return lerpColor(gradientStartColor.getRGB(), gradientEndColor.getRGB(), t);
        } else if (mode.equals("Theme")) {
            return com.absolute.client.ui.ThemeManager.getCurrentThemeColor();
        } else {
            return accentColor.getRGB();
        }
    }
    
    private int lerpColor(int c1, int c2, float t) {
        int a1 = (c1 >> 24) & 0xFF, r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >> 24) & 0xFF, r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        
        int a = (int)(a1 + (a2 - a1) * t);
        int r = (int)(r1 + (r2 - r1) * t);
        int g = (int)(g1 + (g2 - g1) * t);
        int b = (int)(b1 + (b2 - b1) * t);
        
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
    
    public int getWidth() { return 200; }
    public int getHeight() { return 20; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 300; }
}
