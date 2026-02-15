package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import net.minecraft.world.biome.Biome;
import org.lwjgl.glfw.GLFW;

public class BiomeHudModule extends Module {
    private final ColorSetting backgroundColor;
    private final ColorSetting textColor;
    private final ColorSetting accentColor;
    private final BooleanSetting showIcon;
    private final BooleanSetting enableGlow;
    
    private int x = 5;
    private int y = 225;
    
    public BiomeHudModule() {
        super("Biome HUD", "Shows current biome", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0xDD000000);
        this.textColor = new ColorSetting("Text Color", 0xFFFFFFFF);
        this.accentColor = new ColorSetting("Accent Color", 0xFF88FF00);
        this.showIcon = new BooleanSetting("Show Icon", true);
        this.enableGlow = new BooleanSetting("Enable Glow", false);
        
        addSetting(backgroundColor);
        addSetting(textColor);
        addSetting(accentColor);
        addSetting(showIcon);
        addSetting(enableGlow);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled() || mc.player == null || mc.world == null) return;
        
        RegistryEntry<Biome> biome = mc.world.getBiome(mc.player.getBlockPos());
        String biomeName = "Unknown";
        
        try {
            biomeName = biome.getKey().map(key -> {
                String path = key.getValue().getPath();
                return path.replace("_", " ");
            }).orElse("Unknown");
            biomeName = capitalize(biomeName);
        } catch (Exception e) {
            biomeName = "Unknown";
        }
        
        String icon = showIcon.getValue() ? "🌍 " : "";
        String text = icon + biomeName;
        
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
    
    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        String[] words = str.split(" ");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty()) {
                result.append(Character.toUpperCase(word.charAt(0)))
                      .append(word.substring(1).toLowerCase())
                      .append(" ");
            }
        }
        return result.toString().trim();
    }
    
    public int getWidth() { return 150; }
    public int getHeight() { return 20; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 225; }
}
