package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.lwjgl.glfw.GLFW;
import java.awt.Color;

public class TotemCounterHudModule extends Module {
    private final ColorSetting bgColor = new ColorSetting("Background Color", new Color(10, 10, 10, 76).getRGB());
    private final NumberSetting bgAlpha = new NumberSetting("Transparency", 76, 0, 255, 1);
    private final ColorSetting backgroundColor;
    private final ColorSetting textColor;
    private final ColorSetting accentColor;
    private final ColorSetting gradientStartColor;
    private final ColorSetting gradientEndColor;
    private final BooleanSetting useThemeColor;
    private final BooleanSetting showIcon;
    private final BooleanSetting enableGlow;
    private final ModeSetting displayMode;
    private final ModeSetting colorMode;
    private final NumberSetting panelScale;
    
    private int x = 10;
    private int y = 500;
    private float fadeAnimation = 0;
    
    public TotemCounterHudModule() {
        super("TotemCounter", "Shows totem count", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0x2D1A1A2E);
        this.textColor = new ColorSetting("Text Color", 0xFFE0E0E0);
        this.accentColor = new ColorSetting("Accent Color", 0xFFFFD700);
        this.gradientStartColor = new ColorSetting("Gradient Start", 0xFFFFD700);
        this.gradientEndColor = new ColorSetting("Gradient End", 0xFFFF8C00);
        this.useThemeColor = new BooleanSetting("Use Theme Color", false);
        this.showIcon = new BooleanSetting("Show Icon", true);
        this.enableGlow = new BooleanSetting("Enable Glow", false);
        this.displayMode = new ModeSetting("Display Mode", "Glass", "Glass", "Modern", "Compact", "Minimal", "Classic");
        this.colorMode = new ModeSetting("Color Mode", "Dynamic", "Dynamic", "Static", "Theme", "Gradient");
        this.panelScale = new NumberSetting("Panel Scale", 1.0, 0.5, 2.0, 0.1);
        
        addSetting(bgColor);
        addSetting(bgAlpha);
        addSetting(displayMode);
        addSetting(panelScale);
        addSetting(colorMode);
        addSetting(showIcon);
        addSetting(enableGlow);
        addSetting(useThemeColor);
        addSetting(backgroundColor);
        addSetting(textColor);
        addSetting(accentColor);
        addSetting(gradientStartColor);
        addSetting(gradientEndColor);
    }
    
    @Override
    public void onTick() {
        if (!isEnabled()) return;
        if (fadeAnimation < 1.0f) {
            fadeAnimation += 0.05f;
            if (fadeAnimation > 1.0f) fadeAnimation = 1.0f;
        }
    }
    
    private float countAnim = 0;
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled() || mc.player == null) return;
        
        context.getMatrices().push();
        
        int totemCount = 0;
        
        // Count totems in inventory
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == Items.TOTEM_OF_UNDYING) {
                totemCount += stack.getCount();
            }
        }
        
        // Smooth animation
        countAnim += (totemCount - countAnim) * 0.05f;
        
        // Totem icon (16x16) + spacing + text
        int iconSize = 16;
        int spacing = 4;
        String value = Math.round(countAnim) + "";
        int valueW = RenderUtil2.getTextWidth(value);
        int panelWidth = iconSize + spacing + valueW + 8;
        int panelHeight = 20; // Slightly taller for icon
        
        // Background
        int baseBgInt = bgColor.getRGB();
        int alphaValue = (int)bgAlpha.getValue().doubleValue();
        Color base = new Color(baseBgInt);
        int bg = new Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue).getRGB();
        
        int displayColor = useThemeColor.getValue() ? 
            com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : 
            accentColor.getRGB();
        
        RenderUtil2.drawRoundedRect(context, x, y, panelWidth, panelHeight, 4, bg);
        
        // Draw totem icon
        ItemStack totemStack = new ItemStack(Items.TOTEM_OF_UNDYING);
        context.drawItem(totemStack, x + 4, y + 2);
        
        // Draw count text
        float textY = y + (panelHeight - RenderUtil2.getFontHeight()) / 2f + 0.5f;
        RenderUtil2.drawText(context, value, x + 4 + iconSize + spacing, textY, displayColor, false);
        
        context.getMatrices().pop();
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return 120; }
    public int getHeight() { return 45; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 10; }
    public int getDefaultY() { return 250; }
}
