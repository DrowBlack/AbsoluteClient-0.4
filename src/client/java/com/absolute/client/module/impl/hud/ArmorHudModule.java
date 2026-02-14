package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

public class ArmorHudModule extends Module {
    private final ColorSetting color = new ColorSetting("Color", 0xFFFFFFFF);
    private final com.absolute.client.settings.BooleanSetting useThemeColor = new com.absolute.client.settings.BooleanSetting("Use Theme Color", false);
    private final ModeSetting mode = new ModeSetting("Mode", "Horizontal", "Horizontal", "Vertical");
    private final BooleanSetting showDurability = new BooleanSetting("Show Durability", true);
    
    private int x = 10;
    private int y = 300;
    private int width = 80;
    private int height = 20;
    
    public ArmorHudModule() {
        super("ArmorHud", "Shows armor durability", Category.HUD, org.lwjgl.glfw.GLFW.GLFW_KEY_UNKNOWN);
        addSetting(useThemeColor);
        addSetting(color);
        addSetting(mode);
        addSetting(showDurability);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (mc.player == null) return;
        
        // Armor slots: 36=boots, 37=leggings, 38=chestplate, 39=helmet
        ItemStack boots = mc.player.getInventory().getStack(36);
        ItemStack leggings = mc.player.getInventory().getStack(37);
        ItemStack chestplate = mc.player.getInventory().getStack(38);
        ItemStack helmet = mc.player.getInventory().getStack(39);
        
        if (mode.getValue().equals("Horizontal")) {
            renderHorizontal(context, helmet, chestplate, leggings, boots);
        } else {
            renderVertical(context, helmet, chestplate, leggings, boots);
        }
    }
    
    private void renderHorizontal(DrawContext context, ItemStack helmet, ItemStack chestplate, ItemStack leggings, ItemStack boots) {
        int startX = x;
        int itemSize = 18;
        int spacing = 2;
        
        width = (itemSize + spacing) * 4;
        height = itemSize + (showDurability.getValue() ? 10 : 0);
        
        // Background
        context.fill(x, y, x + width, y + height, 0x88000000);
        
        // Render items
        renderArmorItem(context, boots, startX, y + 1);
        renderArmorItem(context, leggings, startX + itemSize + spacing, y + 1);
        renderArmorItem(context, chestplate, startX + (itemSize + spacing) * 2, y + 1);
        renderArmorItem(context, helmet, startX + (itemSize + spacing) * 3, y + 1);
    }
    
    private void renderVertical(DrawContext context, ItemStack helmet, ItemStack chestplate, ItemStack leggings, ItemStack boots) {
        int itemSize = 18;
        int spacing = 2;
        
        width = itemSize + (showDurability.getValue() ? 30 : 0);
        height = (itemSize + spacing) * 4;
        
        // Background
        context.fill(x, y, x + width, y + height, 0x88000000);
        
        // Render items
        renderArmorItem(context, helmet, x + 1, y);
        renderArmorItem(context, chestplate, x + 1, y + itemSize + spacing);
        renderArmorItem(context, leggings, x + 1, y + (itemSize + spacing) * 2);
        renderArmorItem(context, boots, x + 1, y + (itemSize + spacing) * 3);
    }
    
    private void renderArmorItem(DrawContext context, ItemStack stack, int x, int y) {
        if (!stack.isEmpty()) {
            context.drawItem(stack, x, y);
            
            if (showDurability.getValue() && stack.isDamageable()) {
                int durability = stack.getMaxDamage() - stack.getDamage();
                int maxDurability = stack.getMaxDamage();
                int percent = (int)((durability / (float)maxDurability) * 100);
                
                String text = percent + "%";
                int textX = mode.getValue().equals("Horizontal") ? x + 9 - mc.textRenderer.getWidth(text) / 2 : x + 20;
                int textY = mode.getValue().equals("Horizontal") ? y + 20 : y + 5;
                
                int textColor = percent > 50 ? 0xFF00FF00 : percent > 25 ? 0xFFFFFF00 : 0xFFFF0000;
                if (useThemeColor.getValue()) {
                    textColor = com.absolute.client.ui.ThemeManager.getCurrentThemeColor();
                }
                context.drawText(mc.textRenderer, text, textX, textY, textColor, true);
            }
        }
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
}
