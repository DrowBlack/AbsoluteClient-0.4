package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class InventoryViewerHudModule extends Module {
    private final ColorSetting bgColor;
    private final NumberSetting bgAlpha;
    private final BooleanSetting showBackground;
    private final NumberSetting scale;
    private int x = 5;
    private int y = 100;
    
    public InventoryViewerHudModule() {
        super("Inventory Viewer", "Shows your inventory", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.bgColor = new ColorSetting("Background Color", new java.awt.Color(10, 10, 10, 76).getRGB());
        this.bgAlpha = new NumberSetting("Transparency", 76, 0, 255, 1);
        this.showBackground = new BooleanSetting("Show Background", true);
        this.scale = new NumberSetting("Scale", 1.0, 0.5, 2.0, 0.1);
        
        addSetting(bgColor);
        addSetting(bgAlpha);
        addSetting(showBackground);
        addSetting(scale);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled() || mc.player == null) return;
        
        // STRICT SAFETY: Push matrix and reset color
        context.getMatrices().push();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        int slotSize = 18;
        int rows = 3;
        int cols = 9;
        int padding = 8;
        int titleHeight = 18;
        int width = cols * slotSize + padding * 2;
        int height = rows * slotSize + padding * 2 + titleHeight;
        
        // Glass panel background
        int colorInt = bgColor.getRGB();
        int alphaValue = (int)bgAlpha.getValue().doubleValue();
        java.awt.Color base = new java.awt.Color(colorInt);
        java.awt.Color finalColor = new java.awt.Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);
        
        try {
            com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(context, x, y, width, height, 8, 
                finalColor, 8.0f, 1.0f);
        } catch (Exception e) {
            RenderUtil.drawRoundedRect(context, x, y, width, height, 8, finalColor.getRGB());
        }
        
        // Title
        String title = "Inventory";
        int titleX = x + padding;
        int titleY = y + padding;
        context.drawText(mc.textRenderer, title, titleX, titleY, 0xFF8B7FFF, true);
        
        // Draw items (inventory slots 9-35, excluding hotbar)
        // CRITICAL: Items require Depth Test, but Render2DEngine might have disabled it.
        com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
        
        int itemStartY = y + padding + titleHeight;
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int slotIndex = 9 + row * 9 + col;
                
                if (slotIndex < mc.player.getInventory().size()) {
                    ItemStack stack = mc.player.getInventory().getStack(slotIndex);
                    
                    int itemX = x + padding + col * slotSize;
                    int itemY = itemStartY + row * slotSize;
                    
                    // Slot background (Back to 2D need to be careful? No, context.fill handles it)
                    // RenderUtil.drawRoundedRect uses shaders, might need depth disabled? 
                    // Let's keep depth enabled as it shouldn't hurt heavy 2D if Z is same.
                    // Actually, for safety, let's disable depth for the rect, enable for item.
                    
                    com.mojang.blaze3d.systems.RenderSystem.disableDepthTest();
                    RenderUtil.drawRoundedRect(context, itemX, itemY, 16, 16, 2, 0x30000000);
                    com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
                    
                    if (!stack.isEmpty()) {
                        context.drawItem(stack, itemX, itemY);
                        context.drawStackOverlay(mc.textRenderer, stack, itemX, itemY);
                    }
                }
            }
        }
        
        // STRICT SAFETY: Restore state
        com.mojang.blaze3d.systems.RenderSystem.disableDepthTest(); // Reset to Safe 2D Default
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        context.getMatrices().pop();
    }
    
    public int getWidth() {
        return 180;
    }
    
    public int getHeight() {
        return 80;
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 100; }
}
