package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class CpsCounterHudModule extends Module {
    private final ColorSetting backgroundColor;
    private final ColorSetting textColor;
    private final ColorSetting accentColor;
    private final BooleanSetting showRightClick;
    private final ModeSetting displayMode;
    
    private int x = 5;
    private int y = 25;
    
    private final List<Long> leftClicks = new ArrayList<>();
    private final List<Long> rightClicks = new ArrayList<>();
    
    public CpsCounterHudModule() {
        super("CPS Counter", "Shows clicks per second", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0x2D1A1A2E);
        this.textColor = new ColorSetting("Text Color", 0xFFE0E0E0);
        this.accentColor = new ColorSetting("Accent Color", 0xFF8B7FFF);
        this.showRightClick = new BooleanSetting("Show Right Click", true);
        this.displayMode = new ModeSetting("Display Mode", "Glass", "Glass", "Modern", "Minimal");
        
        addSetting(displayMode);
        addSetting(showRightClick);
        addSetting(backgroundColor);
        addSetting(textColor);
        addSetting(accentColor);
    }
    
    public void onLeftClick() {
        leftClicks.add(System.currentTimeMillis());
    }
    
    public void onRightClick() {
        rightClicks.add(System.currentTimeMillis());
    }
    
    private int getLeftCps() {
        long time = System.currentTimeMillis();
        leftClicks.removeIf(clickTime -> clickTime + 1000 < time);
        return leftClicks.size();
    }
    
    private int getRightCps() {
        long time = System.currentTimeMillis();
        rightClicks.removeIf(clickTime -> clickTime + 1000 < time);
        return rightClicks.size();
    }
    
    @Override
    public void onTick() {
        if (!isEnabled()) return;
        // Clean up clicks even if we don't render to prevent memory leak
        getLeftCps();
        getRightCps();
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
        context.getMatrices().push();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        int lCps = getLeftCps();
        String value = lCps + " CPS";
        if (showRightClick.getValue()) {
            int rCps = getRightCps();
            value = lCps + " | " + rCps + " CPS";
        }
        
        int valueW = RenderUtil2.getTextWidth(value);
        int panelWidth = valueW + 8;
        int panelHeight = 15;
        
        int baseBgInt = backgroundColor.getRGB();
        int alphaValue = (baseBgInt >> 24) & 0xFF;
        Color bgBase = new Color(baseBgInt);
        int bg = new Color(bgBase.getRed(), bgBase.getGreen(), bgBase.getBlue(), alphaValue).getRGB();
        
        int displayColor = accentColor.getRGB();
        
        float textY = y + (panelHeight - RenderUtil2.getFontHeight()) / 2f + 0.5f;
        
        RenderUtil2.drawRoundedRect(context, x, y, panelWidth, panelHeight, 4, bg);
        RenderUtil2.drawText(context, value, x + 4, textY, displayColor, false);
        
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        context.getMatrices().pop();
    }
    
    public int getWidth() { return 80; }
    public int getHeight() { return 15; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 25; }
}
