package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.module.ModuleManager;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ArrayListHudModule extends Module {
    private final ColorSetting bgColor = new ColorSetting("Background Color", new java.awt.Color(10, 10, 10, 76).getRGB());
    private final NumberSetting bgAlpha = new NumberSetting("Transparency", 76, 0, 255, 1);
    private final ColorSetting backgroundColor;
    private final ColorSetting accentColor;
    private final ColorSetting gradientStartColor;
    private final ColorSetting gradientEndColor;
    private final ModeSetting colorMode;
    private final BooleanSetting sortByLength;
    private final BooleanSetting enableGlow;
    private final BooleanSetting showBackground;
    private final ModeSetting displayMode;
    private final NumberSetting panelScale;
    private int x = 0;
    private int y = 0;
    
    public ArrayListHudModule() {
        super("ArrayList", "Shows active modules", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0x2D1A1A2E);
        this.accentColor = new ColorSetting("Accent Color", 0xFF6C63FF);
        this.gradientStartColor = new ColorSetting("Gradient Start", 0xFF8B7FFF);
        this.gradientEndColor = new ColorSetting("Gradient End", 0xFF00FFFF);
        this.colorMode = new ModeSetting("Color Mode", "Rainbow", "Rainbow", "Static", "Theme", "Gradient");
        this.sortByLength = new BooleanSetting("Sort by Length", true);
        this.enableGlow = new BooleanSetting("Enable Glow", false);
        this.showBackground = new BooleanSetting("Show Background", true);
        this.displayMode = new ModeSetting("Display Mode", "Modern", "Modern", "Classic", "Minimal");
        this.panelScale = new NumberSetting("Panel Scale", 1.0, 0.5, 2.0, 0.1);
        
        addSetting(bgColor);
        addSetting(bgAlpha);
        addSetting(displayMode);
        addSetting(panelScale);
        addSetting(colorMode);
        addSetting(sortByLength);
        addSetting(showBackground);
        addSetting(enableGlow);
        addSetting(backgroundColor);
        addSetting(accentColor);
        addSetting(gradientStartColor);
        addSetting(gradientEndColor);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
        // STRICT SAFETY: Push matrix and reset color
        context.getMatrices().push();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        // Get enabled modules (excluding HUD category)
        List<Module> enabledModules = new ArrayList<>();
        for (Module module : ModuleManager.INSTANCE.getModules()) {
            if (module.isEnabled() && module.getCategory() != Category.HUD) {
                enabledModules.add(module);
            }
        }
        
        // Sort by name length if enabled
        if (sortByLength.getValue()) {
            enabledModules.sort(Comparator.comparingInt(m -> -mc.textRenderer.getWidth(m.getName())));
        }
        
        // Calculate position (right aligned if x is 0)
        int startX = x;
        if (x == 0) {
            startX = screenWidth - 2;
        }
        
        int startY = y;
        
        switch (displayMode.getValue()) {
            case "Modern":
                renderModern(context, enabledModules, startX, startY);
                break;
            case "Classic":
                renderClassic(context, enabledModules, startX, startY);
                break;
            case "Minimal":
                renderMinimal(context, enabledModules, startX, startY);
                break;
        }
        
        // STRICT SAFETY: Restore state
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        context.getMatrices().pop();
    }
    
    private void renderModern(DrawContext context, List<Module> modules, int startX, int startY) {
        float scale = panelScale.getValue().floatValue();
        int yOffset = 0;
        
        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            String name = module.getName();
            int textWidth = (int) (mc.textRenderer.getWidth(name) * scale);
            int textHeight = (int) (mc.textRenderer.fontHeight * scale);
            
            int color = getColor(i, modules.size());
            
            // Calculate positions
            int moduleWidth = textWidth + (int)(16 * scale);
            int moduleHeight = textHeight + (int)(8 * scale);
            int moduleX = startX - moduleWidth;
            int moduleY = startY + yOffset;
            
            // TRUE Glass Morphism Background
            if (showBackground.getValue()) {
                // Glass panel background
                int colorInt = bgColor.getRGB();
                int alphaValue = (int)bgAlpha.getValue().doubleValue();
                java.awt.Color base = new java.awt.Color(colorInt);
                java.awt.Color finalColor = new java.awt.Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);
                
                try {
                    com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(
                        context, moduleX, moduleY, moduleWidth, moduleHeight, (int)(8 * scale), 
                        finalColor, 8.0f, 1.0f
                    );
                } catch (Exception e) {
                    RenderUtil2.drawRoundedRect(context, moduleX, moduleY, moduleWidth, moduleHeight, (int)(8 * scale), finalColor.getRGB());
                }
            }
            
            // Text
            context.drawTextWithShadow(mc.textRenderer, name, (int)moduleX + (int)(8 * scale), (int)moduleY + (int)(4 * scale), color);
            
            yOffset += moduleHeight + (int)(2 * scale);
        }
    }
    
    private void renderClassic(DrawContext context, List<Module> modules, int startX, int startY) {
        float scale = panelScale.getValue().floatValue();
        int yOffset = 0;
        
        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            String name = module.getName();
            int textWidth = (int)(mc.textRenderer.getWidth(name) * scale);
            int textHeight = (int)(mc.textRenderer.fontHeight * scale);
            
            int color = getColor(i, modules.size());
            
            // Right aligned
            int textX = startX - textWidth - (int)(4 * scale);
            int textY = startY + yOffset + (int)(2 * scale);
            
            // Draw background with gradient
            if (showBackground.getValue()) {
                int bgColor1 = 0xA0000000;
                int bgColor2 = 0x50000000;
                int bgHeight = textHeight + (int)(4 * scale);
                context.fillGradient(textX - (int)(2 * scale), startY + yOffset, startX, startY + yOffset + bgHeight, bgColor1, bgColor2);
            }
            
            // Draw colored side bar
            context.fill(startX - (int)(2 * scale), startY + yOffset, startX, startY + yOffset + textHeight + (int)(4 * scale), color);
            
            // Draw text with shadow
            context.drawText(mc.textRenderer, name, textX, textY, color, true);
            
            yOffset += textHeight + (int)(4 * scale);
        }
    }
    
    private void renderMinimal(DrawContext context, List<Module> modules, int startX, int startY) {
        float scale = panelScale.getValue().floatValue();
        int yOffset = 0;
        
        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            String name = module.getName();
            int textWidth = (int) (mc.textRenderer.getWidth(name) * scale);
            int textHeight = (int) (mc.textRenderer.fontHeight * scale);
            
            int color = getColor(i, modules.size());
            
            // Right aligned text only
            int textX = startX - textWidth;
            int textY = startY + yOffset;
            
            context.drawTextWithShadow(mc.textRenderer, name, (int)textX, (int)textY, color);
            
            yOffset += textHeight + (int)(2 * scale);
        }
    }
    
    private int getColor(int index, int total) {
        String mode = colorMode.getValue();
        
        if (mode.equals("Rainbow")) {
            float hue = (System.currentTimeMillis() % 10000) / 10000.0f + (index * 0.1f);
            return java.awt.Color.HSBtoRGB(hue % 1.0f, 0.8f, 1.0f) | 0xFF000000;
        } else if (mode.equals("Gradient")) {
            float t = (float) index / Math.max(1, total - 1);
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
    
    public int getWidth() {
        return 100;
    }
    
    public int getHeight() {
        List<Module> enabledModules = new ArrayList<>();
        for (Module module : ModuleManager.INSTANCE.getModules()) {
            if (module.isEnabled() && module.getCategory() != Category.HUD) {
                enabledModules.add(module);
            }
        }
        float scale = panelScale.getValue().floatValue();
        return (int)(enabledModules.size() * (mc.textRenderer.fontHeight + 4) * scale);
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
