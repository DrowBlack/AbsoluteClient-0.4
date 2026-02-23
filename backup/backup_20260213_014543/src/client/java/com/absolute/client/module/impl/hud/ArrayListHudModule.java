package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.module.ModuleManager;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ArrayListHudModule extends Module {
    private final ModeSetting colorMode;
    private final BooleanSetting sortByLength;
    private int x = 0;
    private int y = 0;
    
    public ArrayListHudModule() {
        super("ArrayList", "Shows active modules", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.colorMode = new ModeSetting("Color Mode", "Rainbow", "Rainbow", "Static", "Theme");
        this.sortByLength = new BooleanSetting("Sort by Length", true);
        
        addSetting(colorMode);
        addSetting(sortByLength);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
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
        int yOffset = 0;
        
        for (int i = 0; i < enabledModules.size(); i++) {
            Module module = enabledModules.get(i);
            String name = module.getName();
            int textWidth = mc.textRenderer.getWidth(name);
            int textHeight = mc.textRenderer.fontHeight;
            
            int color = getColor(i, enabledModules.size());
            
            // Right aligned
            int textX = startX - textWidth - 4;
            int textY = startY + yOffset + 2;
            
            // Draw background with gradient
            int bgColor1 = 0xA0000000;
            int bgColor2 = 0x50000000;
            context.fillGradient(textX - 2, startY + yOffset, startX, startY + yOffset + textHeight + 4, bgColor1, bgColor2);
            
            // Draw colored side bar
            context.fill(startX - 2, startY + yOffset, startX, startY + yOffset + textHeight + 4, color);
            
            // Draw text with shadow
            context.drawText(mc.textRenderer, name, textX, textY, color, true);
            
            yOffset += textHeight + 4;
        }
    }
    
    private int getColor(int index, int total) {
        String mode = colorMode.getValue();
        
        if (mode.equals("Rainbow")) {
            float hue = (System.currentTimeMillis() % 10000) / 10000.0f + (index * 0.1f);
            return java.awt.Color.HSBtoRGB(hue % 1.0f, 0.8f, 1.0f);
        } else if (mode.equals("Theme")) {
            return com.absolute.client.ui.ThemeManager.getCurrentThemeColor();
        } else {
            return 0xFFFFFFFF;
        }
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
        return enabledModules.size() * (mc.textRenderer.fontHeight + 4);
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
