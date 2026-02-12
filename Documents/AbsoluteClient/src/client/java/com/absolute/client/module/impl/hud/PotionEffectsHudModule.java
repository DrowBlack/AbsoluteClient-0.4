package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.util.RenderUtil;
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
    private final BooleanSetting showDuration;
    private final BooleanSetting showAmplifier;
    private final ModeSetting displayMode;
    private final BooleanSetting enableGlow;
    
    private int x = 5;
    private int y = 300;
    
    public PotionEffectsHudModule() {
        super("Potion Effects", "Shows active potion effects", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0xDD000000);
        this.textColor = new ColorSetting("Text Color", 0xFFFFFFFF);
        this.showDuration = new BooleanSetting("Show Duration", true);
        this.showAmplifier = new BooleanSetting("Show Amplifier", true);
        this.displayMode = new ModeSetting("Display Mode", "Vertical", "Vertical", "Horizontal", "Compact");
        this.enableGlow = new BooleanSetting("Enable Glow", false);
        
        addSetting(backgroundColor);
        addSetting(textColor);
        addSetting(showDuration);
        addSetting(showAmplifier);
        addSetting(displayMode);
        addSetting(enableGlow);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled() || mc.player == null) return;
        
        Collection<StatusEffectInstance> effects = mc.player.getStatusEffects();
        if (effects.isEmpty()) return;
        
        List<StatusEffectInstance> effectList = new ArrayList<>(effects);
        
        switch (displayMode.getValue()) {
            case "Vertical":
                renderVertical(context, effectList);
                break;
            case "Horizontal":
                renderHorizontal(context, effectList);
                break;
            case "Compact":
                renderCompact(context, effectList);
                break;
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
                RenderUtil.drawGlow(context, x - 2, y + yOffset - 2, width + 4, height + 4, 10, glowColor);
            }
            RenderUtil.drawRoundedRect(context, x, y + yOffset, width, height, 6, backgroundColor.getRGB());
            RenderUtil.drawRoundedRectOutline(context, x, y + yOffset, width, height, 6, 1, 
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
            
            RenderUtil.drawRoundedRect(context, x + xOffset, y, width, height, 4, backgroundColor.getRGB());
            RenderUtil.drawRoundedRectOutline(context, x + xOffset, y, width, height, 4, 1, 
                (color & 0x00FFFFFF) | 0xAA000000);
            
            context.drawText(mc.textRenderer, text, x + xOffset + 6, y + 5, textColor.getRGB(), false);
            
            xOffset += width + 4;
        }
    }
    
    private void renderCompact(DrawContext context, List<StatusEffectInstance> effects) {
        String text = "Effects: " + effects.size();
        int width = mc.textRenderer.getWidth(text) + 16;
        int height = 20;
        
        RenderUtil.drawRoundedRect(context, x, y, width, height, 6, backgroundColor.getRGB());
        context.drawText(mc.textRenderer, text, x + 8, y + 6, textColor.getRGB(), true);
    }
    
    public int getWidth() { return 150; }
    public int getHeight() { return 80; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 300; }
}
