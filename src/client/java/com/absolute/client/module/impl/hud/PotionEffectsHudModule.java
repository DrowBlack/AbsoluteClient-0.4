package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class PotionEffectsHudModule extends Module {
    private final ColorSetting backgroundColor;
    private final ColorSetting textColor;
    private final ColorSetting accentColor;
    private final ColorSetting gradientStartColor;
    private final ColorSetting gradientEndColor;
    private final BooleanSetting showDuration;
    private final BooleanSetting showAmplifier;
    private final BooleanSetting enableBorder;
    private final ModeSetting displayMode;
    private final ModeSetting colorMode;
    private final BooleanSetting enableGlow;
    private final BooleanSetting showTitle;
    private final NumberSetting panelWidth;
    private final NumberSetting entryHeight;
    
    private int x = 5;
    private int y = 200;
    
    public PotionEffectsHudModule() {
        super("Potion Effects", "Shows active potion effects", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0x2D1A1A2E); // Nursultan style
        this.textColor = new ColorSetting("Text Color", 0xFFE0E0E0);
        this.accentColor = new ColorSetting("Accent Color", 0xFF8B7FFF);
        this.gradientStartColor = new ColorSetting("Gradient Start", 0xFF8B7FFF);
        this.gradientEndColor = new ColorSetting("Gradient End", 0xFF00FFFF);
        this.showDuration = new BooleanSetting("Show Duration", true);
        this.showAmplifier = new BooleanSetting("Show Amplifier", true);
        this.displayMode = new ModeSetting("Display Mode", "Glass", "Glass", "Modern", "Vertical", "Compact", "Classic");
        this.colorMode = new ModeSetting("Color Mode", "Static", "Static", "Theme", "Gradient");
        this.enableGlow = new BooleanSetting("Enable Glow", false);
        this.enableBorder = new BooleanSetting("Enable Border", true);
        this.showTitle = new BooleanSetting("Show Title", false);
        this.panelWidth = new NumberSetting("Panel Width", 160, 120, 250, 10);
        this.entryHeight = new NumberSetting("Entry Height", 18, 14, 26, 2);
        
        addSetting(displayMode);
        addSetting(colorMode);
        addSetting(backgroundColor);
        addSetting(textColor);
        addSetting(accentColor);
        addSetting(gradientStartColor);
        addSetting(gradientEndColor);
        addSetting(showDuration);
        addSetting(showAmplifier);
        addSetting(enableBorder);
        addSetting(enableGlow);
        addSetting(showTitle);
        addSetting(panelWidth);
        addSetting(entryHeight);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled() || mc.player == null) return;
        
        Collection<StatusEffectInstance> effects = mc.player.getStatusEffects();
        if (effects.isEmpty()) return;
        
        // STRICT SAFETY: Push matrix and reset color
        context.getMatrices().push();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        List<StatusEffectInstance> effectList = new ArrayList<>(effects);
        
        switch (displayMode.getValue()) {
            case "Glass":
                renderGlass(context, effectList);
                break;
            case "Modern":
                renderModern(context, effectList);
                break;
            case "Vertical":
                renderVertical(context, effectList);
                break;
            case "Horizontal":
                renderHorizontal(context, effectList);
                break;
            case "Compact":
                renderCompact(context, effectList);
                break;
            case "Classic":
                renderClassic(context, effectList);
                break;
        }
        
        // STRICT SAFETY: Restore state
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        context.getMatrices().pop();
    }
    
    private int getPotionColor() {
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
    
    private void renderGlass(DrawContext context, List<StatusEffectInstance> effects) {
        // Glass style: Compact, clean glass panels
        int titleHeight = showTitle.getValue() ? 20 : 0;
        int entryHeight = 18;
        int padding = 6;
        int width = 150;
        int height = titleHeight + (effects.size() * entryHeight) + padding * 2;
        
        // Glass morphism panel
        int accentColor = getPotionColor();
        RenderUtil2.drawGlassMorphismPanel(context, x, y, width, height, 12, backgroundColor.getRGB(), accentColor);
        
        int contentY = y + padding;
        
        // Title if enabled
        if (showTitle.getValue()) {
            String title = "EFFECTS";
            context.drawText(mc.textRenderer, title, x + padding + 2, contentY + 2, accentColor, false);
            
            String count = String.valueOf(effects.size());
            int countX = x + width - padding - mc.textRenderer.getWidth(count) - 2;
            context.drawText(mc.textRenderer, count, countX, contentY + 2, textColor.getRGB() & 0x88FFFFFF, false);
            
            contentY += 20;
        }
        
        // Effects list - compact
        for (int i = 0; i < effects.size(); i++) {
            StatusEffectInstance effect = effects.get(i);
            int entryY = contentY + (i * entryHeight);
            
            // Effect color indicator (thin line)
            int effectColor = effect.getEffectType().value().getColor();
            RenderUtil2.drawRoundedRect(context, x + padding, entryY + 3, 2, 12, 1, effectColor);
            
            // Effect name - shortened
            String name = effect.getEffectType().value().getName().getString();
            if (name.length() > 10) name = name.substring(0, 8) + "..";
            
            if (showAmplifier.getValue() && effect.getAmplifier() > 0) {
                name += " " + (effect.getAmplifier() + 1);
            }
            
            context.drawText(mc.textRenderer, name, x + padding + 6, entryY + 4, textColor.getRGB(), false);
            
            // Duration - compact
            if (showDuration.getValue()) {
                String duration = StatusEffectUtil.getDurationText(effect, 1.0f, mc.world.getTickManager().getTickRate()).getString();
                // Shorten duration format
                duration = duration.replace(":", "");
                if (duration.length() > 4) duration = duration.substring(0, 4);
                
                int durationX = x + width - padding - mc.textRenderer.getWidth(duration) - 2;
                context.drawText(mc.textRenderer, duration, durationX, entryY + 4, 0x88FFFFFF, false);
            }
        }
    }
    
    private void renderModern(DrawContext context, List<StatusEffectInstance> effects) {
        int titleHeight = showTitle.getValue() ? 20 : 0;
        int entryH = entryHeight.getValue().intValue();
        int padding = 6;
        int width = panelWidth.getValue().intValue();
        int height = titleHeight + (effects.size() * entryH) + padding * 2;
        
        // Draw glow effect
        if (enableGlow.getValue()) {
            int glowColor = (accentColor.getRGB() & 0x00FFFFFF) | 0x30000000;
            RenderUtil2.drawGlow(context, x - 3, y - 3, width + 6, height + 6, 15, glowColor);
        }
        
        // TRUE Glass Morphism Panel - Nursultan style
        RenderUtil2.drawGlassMorphismPanel(context, x, y, width, height, 14, 0x2D000000, getPotionColor());
        
        // Border outline (NO left vertical bar)
        if (enableBorder.getValue()) {
            RenderUtil2.drawRoundedRectOutline(context, x, y, width, height, 14, 1, applyAlpha(getPotionColor(), 0.6f));
        }
        
        int contentY = y + padding;
        
        // Draw title if enabled
        if (showTitle.getValue()) {
            // Title background gradient
            int titleBg1 = (accentColor.getRGB() & 0x00FFFFFF) | 0x40000000;
            int titleBg2 = (accentColor.getRGB() & 0x00FFFFFF) | 0x10000000;
            RenderUtil2.drawGradientRoundedRect(context, x + 4, contentY, width - 8, 20, 8, titleBg1, titleBg2);
            
            String title = "POTIONS";
            context.drawText(mc.textRenderer, title, x + padding + 4, contentY + 6, accentColor.getRGB(), false);
            
            String count = String.valueOf(effects.size());
            int countX = x + width - padding - mc.textRenderer.getWidth(count) - 4;
            context.drawText(mc.textRenderer, count, countX, contentY + 6, textColor.getRGB() & 0x88FFFFFF, false);
            
            contentY += 24;
        }
        
        // Draw effects - compact and clean
        for (int i = 0; i < effects.size(); i++) {
            StatusEffectInstance effect = effects.get(i);
            int entryY = contentY + (i * entryH);
            
            // Effect color indicator - thin line
            int effectColor = effect.getEffectType().value().getColor();
            RenderUtil2.drawRoundedRect(context, x + padding, entryY + 2, 3, entryH - 4, 2, effectColor);
            
            // Effect name
            String name = effect.getEffectType().value().getName().getString();
            if (name.length() > 10) name = name.substring(0, 8) + "..";
            
            if (showAmplifier.getValue() && effect.getAmplifier() > 0) {
                name += " " + (effect.getAmplifier() + 1);
            }
            
            context.drawText(mc.textRenderer, name, x + padding + 8, entryY + 4, textColor.getRGB(), false);
            
            // Duration - smaller, right-aligned
            if (showDuration.getValue()) {
                String duration = StatusEffectUtil.getDurationText(effect, 1.0f, mc.world.getTickManager().getTickRate()).getString();
                // Shorten duration format
                if (duration.length() > 6) {
                    duration = duration.substring(0, 5);
                }
                int durationX = x + width - padding - mc.textRenderer.getWidth(duration) - 3;
                context.drawText(mc.textRenderer, duration, durationX, entryY + 4, textColor.getRGB() & 0x88FFFFFF, false);
            }
        }
    }
    
    private void renderVertical(DrawContext context, List<StatusEffectInstance> effects) {
        int yOffset = 0;
        
        for (StatusEffectInstance effect : effects) {
            String name = effect.getEffectType().value().getName().getString();
            String amplifier = showAmplifier.getValue() && effect.getAmplifier() > 0 
                ? " " + (effect.getAmplifier() + 1) : "";
            String duration = showDuration.getValue() 
                ? " [" + StatusEffectUtil.getDurationText(effect, 1.0f, mc.world.getTickManager().getTickRate()).getString() + "]" : "";
            
            String text = name + amplifier + duration;
            int width = mc.textRenderer.getWidth(text) + 16;
            int height = 20;
            
            int color = effect.getEffectType().value().getColor();
            
            if (enableGlow.getValue()) {
                int glowColor = (color & 0x00FFFFFF) | 0x33000000;
                RenderUtil2.drawGlow(context, x - 2, y + yOffset - 2, width + 4, height + 4, 10, glowColor);
            }
                    // Glass panel background
        int colorInt = backgroundColor.getRGB();
        int alphaValue = (colorInt >> 24) & 0xFF;
        java.awt.Color base = new java.awt.Color(colorInt);
        java.awt.Color finalColor = new java.awt.Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);
        
        try {
            com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(
                context, x, y + yOffset, width, height, 6, 
                finalColor, 8.0f, 1.0f
            );
        } catch (Exception e) {
            RenderUtil2.drawRoundedRect(context, x, y + yOffset, width, height, 6, backgroundColor.getRGB());
        }
            RenderUtil2.drawRoundedRectOutline(context, x, y + yOffset, width, height, 6, 1, 
                (color & 0x00FFFFFF) | 0x88000000);
            
            context.drawText(mc.textRenderer, text, x + 8, y + yOffset + 6, textColor.getRGB(), true);
            
            yOffset += height + 4;
        }
    }
    
    private void renderHorizontal(DrawContext context, List<StatusEffectInstance> effects) {
        int xOffset = 0;
        
        for (StatusEffectInstance effect : effects) {
            String name = effect.getEffectType().value().getName().getString();
            if (name.length() > 10) name = name.substring(0, 8) + "..";
            
            String amplifier = showAmplifier.getValue() && effect.getAmplifier() > 0 
                ? " " + (effect.getAmplifier() + 1) : "";
            
            String text = name + amplifier;
            int width = mc.textRenderer.getWidth(text) + 12;
            int height = 18;
            
            int color = effect.getEffectType().value().getColor();
            
                    // Glass panel background
        int colorInt = backgroundColor.getRGB();
        int alphaValue = (colorInt >> 24) & 0xFF;
        java.awt.Color base = new java.awt.Color(colorInt);
        java.awt.Color finalColor = new java.awt.Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);
        
        try {
            com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(
                context, x + xOffset, y, width, height, 4, 
                finalColor, 8.0f, 1.0f
            );
        } catch (Exception e) {
            RenderUtil2.drawRoundedRect(context, x + xOffset, y, width, height, 4, backgroundColor.getRGB());
        }
            RenderUtil2.drawRoundedRectOutline(context, x + xOffset, y, width, height, 4, 1, 
                (color & 0x00FFFFFF) | 0xAA000000);
            
            context.drawText(mc.textRenderer, text, x + xOffset + 6, y + 5, textColor.getRGB(), false);
            
            xOffset += width + 4;
        }
    }
    
    private void renderCompact(DrawContext context, List<StatusEffectInstance> effects) {
        String text = "Effects: " + effects.size();
        int width = mc.textRenderer.getWidth(text) + 16;
        int height = 20;
        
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
        context.drawText(mc.textRenderer, text, x + 8, y + 6, textColor.getRGB(), true);
    }
    
    private void renderClassic(DrawContext context, List<StatusEffectInstance> effects) {
        // Classic mode: Simple black background, white text
        int yOffset = 0;
        
        for (StatusEffectInstance effect : effects) {
            String name = effect.getEffectType().value().getName().getString();
            String amplifier = showAmplifier.getValue() && effect.getAmplifier() > 0 
                ? " " + (effect.getAmplifier() + 1) : "";
            String duration = showDuration.getValue() 
                ? " [" + StatusEffectUtil.getDurationText(effect, 1.0f, mc.world.getTickManager().getTickRate()).getString() + "]" : "";
            
            String text = name + amplifier + duration;
            int width = mc.textRenderer.getWidth(text) + 8;
            int height = mc.textRenderer.fontHeight + 4;
            
            // Simple black background
            context.fill(x, y + yOffset, x + width, y + yOffset + height, 0xC0000000);
            
            // White text
            context.drawText(mc.textRenderer, text, x + 4, y + yOffset + 2, 0xFFFFFFFF, false);
            
            yOffset += height + 2;
        }
    }
    
    public int getWidth() { return 150; }
    public int getHeight() { return 80; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 300; }
    
    private int applyAlpha(int color, float alpha) {
        int a = (int) ((color >> 24 & 0xFF) * alpha);
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
