package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.world.biome.Biome;
import org.lwjgl.glfw.GLFW;
import java.awt.Color;

public class BiomeHudModule extends Module {
    private final ColorSetting bgColor = new ColorSetting("Background Color", new Color(10, 10, 10, 76).getRGB());
    private final NumberSetting bgAlpha = new NumberSetting("Transparency", 76, 0, 255, 1);
    private final ColorSetting textColor = new ColorSetting("Text Color", 0xFFFFFFFF);
    private final BooleanSetting useThemeColor = new BooleanSetting("Use Theme Color", false);

    private int x = 5;
    private int y = 225;
    
    public BiomeHudModule() {
        super("Biome", "Shows current biome", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(bgColor);
        addSetting(bgAlpha);
        addSetting(textColor);
        addSetting(useThemeColor);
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

        String text = "🌍 " + biomeName;
        int width = mc.textRenderer.getWidth(text) + 20;
        int height = 20;
        
        // Glass panel background
        int colorInt = bgColor.getRGB();
        int alphaValue = (int)bgAlpha.getValue().doubleValue();
        Color base = new Color(colorInt);
        Color finalColor = new Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);
        
        try {
            com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(
                context, x, y, width, height, 8, 
                finalColor, 8.0f, 1.0f
            );
        } catch (Exception e) {
            RenderUtil2.drawRoundedRect(context, x, y, width, height, 8, finalColor.getRGB());
        }
        
        // Text color
        int displayColor = useThemeColor.getValue() ? 
            com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : 
            textColor.getRGB();
        
        context.drawText(mc.textRenderer, text, x + 10, y + 6, displayColor, true);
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
