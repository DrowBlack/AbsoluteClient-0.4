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
import org.lwjgl.glfw.GLFW;
import java.awt.Color;

public class ArmorHudModule extends Module {
    private final ColorSetting bgColor = new ColorSetting("Background Color", new Color(10, 10, 10, 76).getRGB());
    private final NumberSetting bgAlpha = new NumberSetting("Transparency", 76, 0, 255, 1);
    private final ColorSetting textColor = new ColorSetting("Text Color", 0xFFFFFFFF);
    private final BooleanSetting useThemeColor = new BooleanSetting("Use Theme Color", false);
    private final ModeSetting mode = new ModeSetting("Mode", "Horizontal", "Horizontal", "Vertical");
    private final BooleanSetting showDurability = new BooleanSetting("Show Durability", true);

    private int x = 10;
    private int y = 300;
    
    public ArmorHudModule() {
        super("Armor", "Shows armor durability", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(bgColor);
        addSetting(bgAlpha);
        addSetting(textColor);
        addSetting(useThemeColor);
        addSetting(mode);
        addSetting(showDurability);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (mc.player == null) return;
        
        // STRICT SAFETY: Push matrix and reset color
        context.getMatrices().push();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        // Armor slots: 36=boots, 37=leggings, 38=chestplate, 39=helmet
        ItemStack boots = mc.player.getInventory().getStack(36);
        ItemStack leggings = mc.player.getInventory().getStack(37);
        ItemStack chestplate = mc.player.getInventory().getStack(38);
        ItemStack helmet = mc.player.getInventory().getStack(39);
        
        // CRITICAL: Items require Depth Test
        com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
        
        if (mode.getValue().equals("Horizontal")) {
            renderHorizontal(context, helmet, chestplate, leggings, boots);
        } else {
            renderVertical(context, helmet, chestplate, leggings, boots);
        }
        
        // STRICT SAFETY: Restore state
        com.mojang.blaze3d.systems.RenderSystem.disableDepthTest();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        context.getMatrices().pop();
    }
    
    private void renderHorizontal(DrawContext context, ItemStack helmet, ItemStack chestplate, ItemStack leggings, ItemStack boots) {
        int itemSize = 18;
        int spacing = 2;
        int padding = 6;
        
        int width = (itemSize + spacing) * 4 + padding * 2;
        int height = itemSize + padding * 2 + (showDurability.getValue() ? 10 : 0);
        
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
            com.absolute.client.util.render.Render2DEngine.drawRound(context.getMatrices(), x, y, width, height, 8, finalColor);
        }
        
        // Render items
        int startX = x + padding;
        renderArmorItem(context, boots, startX, y + padding);
        renderArmorItem(context, leggings, startX + itemSize + spacing, y + padding);
        renderArmorItem(context, chestplate, startX + (itemSize + spacing) * 2, y + padding);
        renderArmorItem(context, helmet, startX + (itemSize + spacing) * 3, y + padding);
    }
    
    private void renderVertical(DrawContext context, ItemStack helmet, ItemStack chestplate, ItemStack leggings, ItemStack boots) {
        int itemSize = 18;
        int spacing = 2;
        int padding = 6;
        
        int width = itemSize + padding * 2 + (showDurability.getValue() ? 30 : 0);
        int height = (itemSize + spacing) * 4 + padding * 2;
        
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
        
        // Render items
        int startY = y + padding;
        renderArmorItem(context, helmet, x + padding, startY);
        renderArmorItem(context, chestplate, x + padding, startY + itemSize + spacing);
        renderArmorItem(context, leggings, x + padding, startY + (itemSize + spacing) * 2);
        renderArmorItem(context, boots, x + padding, startY + (itemSize + spacing) * 3);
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
                
                int displayColor = useThemeColor.getValue() ? 
                    com.absolute.client.ui.ThemeManager.getCurrentThemeColor() : 
                    textColor.getRGB();
                
                context.drawText(mc.textRenderer, text, textX, textY, displayColor, true);
            }
        }
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    
    public int getWidth() { 
        return mode.getValue().equals("Horizontal") ? 100 : 50;
    }
    
    public int getHeight() { 
        return mode.getValue().equals("Horizontal") ? 30 : 90;
    }
    
    public void setPosition(int x, int y) { 
        this.x = x; 
        this.y = y; 
    }
    
    public int getDefaultX() { return 10; }
    public int getDefaultY() { return 300; }
}
