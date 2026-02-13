package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.module.ModuleManager;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class HotkeysHudModule extends Module {
    private final ColorSetting backgroundColor;
    private final ColorSetting textColor;
    private final ColorSetting accentColor;
    private final ColorSetting keyBackgroundColor;
    private final BooleanSetting showOnlyBound;
    private final BooleanSetting enableGlow;
    private final BooleanSetting showTitle;
    private final BooleanSetting enableBorder;
    private final NumberSetting maxEntries;
    private final NumberSetting panelScale;
    private final ModeSetting displayMode;
    
    private int x = 10;
    private int y = 300;
    
    public HotkeysHudModule() {
        super("Hotkeys", "Shows module keybinds", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0x2D1A1A2E);
        this.textColor = new ColorSetting("Text Color", 0xFFE0E0E0);
        this.accentColor = new ColorSetting("Accent Color", 0xFF8B7FFF);
        this.keyBackgroundColor = new ColorSetting("Key Background", 0xFF2A2A3E);
        this.showOnlyBound = new BooleanSetting("Only Bound", true);
        this.enableGlow = new BooleanSetting("Enable Glow", false);
        this.enableBorder = new BooleanSetting("Enable Border", true);
        this.showTitle = new BooleanSetting("Show Title", true);
        this.maxEntries = new NumberSetting("Max Entries", 6, 3, 15, 1);
        this.panelScale = new NumberSetting("Panel Scale", 1.0, 0.5, 1.5, 0.1);
        this.displayMode = new ModeSetting("Display Mode", "Glass", "Glass", "Modern", "Minimal", "Classic");
        
        addSetting(displayMode);
        addSetting(panelScale);
        addSetting(backgroundColor);
        addSetting(textColor);
        addSetting(accentColor);
        addSetting(keyBackgroundColor);
        addSetting(showOnlyBound);
        addSetting(enableBorder);
        addSetting(enableGlow);
        addSetting(showTitle);
        addSetting(maxEntries);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
        List<Module> modules = new ArrayList<>();
        for (Module module : ModuleManager.INSTANCE.getModules()) {
            if (showOnlyBound.getValue()) {
                if (module.getKey() != GLFW.GLFW_KEY_UNKNOWN) {
                    modules.add(module);
                }
            } else {
                modules.add(module);
            }
        }
        
        // Limit entries
        int maxCount = maxEntries.getValue().intValue();
        if (modules.size() > maxCount) {
            modules = modules.subList(0, maxCount);
        }
        
        if (modules.isEmpty()) return;
        
        // Apply scale
        float scale = panelScale.getValue().floatValue();
        
        // Calculate dimensions based on display mode
        int baseWidth = 160;
        int baseEntryHeight = 18;
        int basePadding = 6;
        
        switch (displayMode.getValue()) {
            case "Glass":
                baseWidth = 150;
                baseEntryHeight = 18;
                break;
            case "Modern":
                baseWidth = 180;
                baseEntryHeight = 22;
                break;
            case "Minimal":
                baseWidth = 120;
                baseEntryHeight = 16;
                break;
            case "Classic":
                baseWidth = 140;
                baseEntryHeight = 16;
                break;
        }
        
        int width = (int)(baseWidth * scale);
        int entryHeight = (int)(baseEntryHeight * scale);
        int padding = (int)(basePadding * scale);
        int titleHeight = showTitle.getValue() ? (int)(20 * scale) : 0;
        int height = titleHeight + (modules.size() * entryHeight) + padding * 2;
        
        // Render based on display mode
        switch (displayMode.getValue()) {
            case "Glass":
                renderGlass(context, modules, width, height, entryHeight, padding, titleHeight, scale);
                break;
            case "Modern":
                renderModern(context, modules, width, height, entryHeight, padding, titleHeight, scale);
                break;
            case "Minimal":
                renderMinimal(context, modules, width, height, entryHeight, padding, scale);
                break;
            case "Classic":
                renderClassic(context, modules, width, height, entryHeight, padding, scale);
                break;
        }
    }
    
    private void renderGlass(DrawContext context, List<Module> modules, int width, int height, int entryHeight, int padding, int titleHeight, float scale) {
        // Draw glow effect
        if (enableGlow.getValue()) {
            int glowColor = (accentColor.getRGB() & 0x00FFFFFF) | 0x30000000;
            RenderUtil.drawGlow(context, x - 3, y - 3, width + 6, height + 6, 15, glowColor);
        }
        
        // TRUE Glass Morphism Panel
        RenderUtil.drawGlassMorphismPanel(context, x, y, width, height, 14, backgroundColor.getRGB(), accentColor.getRGB());
        
        // Border outline (NO left vertical bar)
        if (enableBorder.getValue()) {
            RenderUtil.drawRoundedRectOutline(context, x, y, width, height, 14, 1, applyAlpha(accentColor.getRGB(), 0.6f));
        }
        
        // Draw title bar if enabled
        int contentY = y + padding;
        if (showTitle.getValue()) {
            // Title text
            String title = "HOTKEYS";
            int titleX = x + padding + (int)(4 * scale);
            int titleY = contentY + (int)(6 * scale);
            context.drawText(mc.textRenderer, title, titleX, titleY, accentColor.getRGB(), false);
            
            // Keybind count
            String count = String.valueOf(modules.size());
            int countX = x + width - padding - mc.textRenderer.getWidth(count) - (int)(4 * scale);
            context.drawText(mc.textRenderer, count, countX, titleY, textColor.getRGB() & 0x88FFFFFF, false);
            
            contentY += titleHeight;
        }
        
        // Draw module entries
        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            int entryY = contentY + (i * entryHeight);
            
            // Module name
            String name = module.getName();
            if (name.length() > 12) {
                name = name.substring(0, 10) + "..";
            }
            
            int nameX = x + padding + (int)(3 * scale);
            int nameY = entryY + (int)(4 * scale);
            
            // Draw module name
            int nameColor = module.isEnabled() ? accentColor.getRGB() : (textColor.getRGB() & 0xAAFFFFFF);
            context.drawText(mc.textRenderer, name, nameX, nameY, nameColor, false);
            
            // Draw keybind box
            String keyName = getKeyName(module.getKey());
            int keyWidth = mc.textRenderer.getWidth(keyName) + (int)(8 * scale);
            int keyX = x + width - padding - keyWidth - (int)(3 * scale);
            int keyY = entryY + (int)(2 * scale);
            
            // Key background
            int keyBg = module.isEnabled() ? 
                ((accentColor.getRGB() & 0x00FFFFFF) | 0x30000000) : 
                0x30000000;
            RenderUtil.drawRoundedRect(context, keyX, keyY, keyWidth, (int)(14 * scale), (int)(4 * scale), keyBg);
            
            // Key border
            if (module.isEnabled()) {
                int keyBorderColor = (accentColor.getRGB() & 0x00FFFFFF) | 0x80000000;
                RenderUtil.drawRoundedRectOutline(context, keyX, keyY, keyWidth, (int)(14 * scale), (int)(4 * scale), 1, keyBorderColor);
            }
            
            // Key text
            int keyTextX = keyX + (int)(4 * scale);
            int keyTextY = keyY + (int)(3 * scale);
            int keyTextColor = module.isEnabled() ? 0xFFFFFFFF : 0x88FFFFFF;
            context.drawText(mc.textRenderer, keyName, keyTextX, keyTextY, keyTextColor, false);
        }
    }
    
    private void renderModern(DrawContext context, List<Module> modules, int width, int height, int entryHeight, int padding, int titleHeight, float scale) {
        // Similar to Glass but with more spacing
        renderGlass(context, modules, width, height, entryHeight, padding, titleHeight, scale);
    }
    
    private void renderClassic(DrawContext context, List<Module> modules, int width, int height, int entryHeight, int padding, float scale) {
        // Classic mode: Simple black background, white text, no effects
        int contentY = y + padding;
        
        // Background
        context.fill(x, y, x + width, y + height, 0xC0000000);
        
        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            int entryY = contentY + (i * entryHeight);
            
            String name = module.getName();
            if (name.length() > 12) {
                name = name.substring(0, 10) + "..";
            }
            
            String keyName = getKeyName(module.getKey());
            String text = name + " [" + keyName + "]";
            
            int textColor = module.isEnabled() ? 0xFFFFFFFF : 0x88FFFFFF;
            context.drawText(mc.textRenderer, text, x + padding, entryY + 2, textColor, false);
        }
    }
    
    private void renderMinimal(DrawContext context, List<Module> modules, int width, int height, int entryHeight, int padding, float scale) {
        // Minimal: just text, no background
        int contentY = y + padding;
        
        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            int entryY = contentY + (i * entryHeight);
            
            String name = module.getName();
            if (name.length() > 10) {
                name = name.substring(0, 8) + "..";
            }
            
            String keyName = getKeyName(module.getKey());
            String text = name + " [" + keyName + "]";
            
            int nameColor = module.isEnabled() ? accentColor.getRGB() : (textColor.getRGB() & 0x88FFFFFF);
            context.drawText(mc.textRenderer, text, x, entryY, nameColor, true);
        }
    }
    
    private String getKeyName(int key) {
        if (key == GLFW.GLFW_KEY_UNKNOWN) {
            return "None";
        }
        
        String name = InputUtil.fromKeyCode(key, 0).getLocalizedText().getString();
        
        // Shorten common key names
        name = name.replace("Left ", "L");
        name = name.replace("Right ", "R");
        name = name.replace("Control", "Ctrl");
        name = name.replace("Shift", "Shft");
        
        if (name.length() > 6) {
            name = name.substring(0, 5) + ".";
        }
        
        return name.toUpperCase();
    }
    
    public int getWidth() { return 180; }
    public int getHeight() { return 200; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 10; }
    public int getDefaultY() { return 50; }
    
    private int applyAlpha(int color, float alpha) {
        int a = (int) ((color >> 24 & 0xFF) * alpha);
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
