package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class TotemCounterHudModule extends Module {
    private final ColorSetting color = new ColorSetting("Color", 0xFFFFD700);
    private final com.absolute.client.settings.BooleanSetting useThemeColor = new com.absolute.client.settings.BooleanSetting("Use Theme Color", false);
    private final NumberSetting scale = new NumberSetting("Scale", 2.0, 1.0, 4.0, 0.5);
    private final BooleanSetting showIcon = new BooleanSetting("Show Icon", true);
    
    private int x = 10;
    private int y = 500;
    private int width = 60;
    private int height = 40;
    
    public TotemCounterHudModule() {
        super("TotemCounter", "Shows totem count with large icon", Category.HUD, org.lwjgl.glfw.GLFW.GLFW_KEY_UNKNOWN);
        addSetting(useThemeColor);
        addSetting(color);
        addSetting(scale);
        addSetting(showIcon);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (mc.player == null) return;
        
        int totemCount = 0;
        
        // Count totems in inventory
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == Items.TOTEM_OF_UNDYING) {
                totemCount += stack.getCount();
            }
        }
        
        int iconSize = (int)(16 * scale.getValue().doubleValue());
        String countText = String.valueOf(totemCount);
        int textWidth = mc.textRenderer.getWidth(countText);
        
        width = showIcon.getValue() ? iconSize + textWidth + 6 : textWidth + 4;
        height = Math.max(iconSize, 12) + 4;
        
        // Background
        context.fill(x, y, x + width, y + height, 0x88000000);
        
        int xOffset = 2;
        
        // Draw totem icon (simplified - just draw item without scaling)
        if (showIcon.getValue()) {
            ItemStack totemStack = new ItemStack(Items.TOTEM_OF_UNDYING);
            context.drawItem(totemStack, x + xOffset, y + 2);
            xOffset += 18;
        }
        
        // Draw count
        int textY = y + (height - 8) / 2;
        int textColor;
        if (useThemeColor.getValue()) {
            textColor = com.absolute.client.ui.ThemeManager.getCurrentThemeColor();
        } else {
            textColor = totemCount == 0 ? 0xFFFF0000 : totemCount < 5 ? 0xFFFFFF00 : color.getRGB();
        }
        context.drawText(mc.textRenderer, countText, x + xOffset, textY, textColor, true);
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
}
