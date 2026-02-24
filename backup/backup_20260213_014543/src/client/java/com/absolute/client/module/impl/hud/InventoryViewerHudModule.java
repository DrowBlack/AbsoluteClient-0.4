package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class InventoryViewerHudModule extends Module {
    private final BooleanSetting showBackground;
    private final NumberSetting scale;
    private int x = 5;
    private int y = 100;
    
    public InventoryViewerHudModule() {
        super("Inventory Viewer", "Shows your inventory", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.showBackground = new BooleanSetting("Show Background", true);
        this.scale = new NumberSetting("Scale", 1.0, 0.5, 2.0, 0.1);
        
        addSetting(showBackground);
        addSetting(scale);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled() || mc.player == null) return;
        
        int slotSize = 18;
        int rows = 3;
        int cols = 9;
        int width = cols * slotSize;
        int height = rows * slotSize;
        
        // Draw background
        if (showBackground.getValue()) {
            context.fill(x, y, x + width, y + height, 0xCC000000);
            
            // Draw border
            int borderColor = com.absolute.client.ui.ThemeManager.getCurrentThemeColor();
            context.fill(x, y, x + width, y + 1, borderColor);
            context.fill(x, y + height - 1, x + width, y + height, borderColor);
            context.fill(x, y, x + 1, y + height, borderColor);
            context.fill(x + width - 1, y, x + width, y + height, borderColor);
        }
        
        // Draw items (inventory slots 9-35, excluding hotbar)
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int slotIndex = 9 + row * 9 + col;
                
                if (slotIndex < mc.player.getInventory().size()) {
                    ItemStack stack = mc.player.getInventory().getStack(slotIndex);
                    
                    if (!stack.isEmpty()) {
                        int itemX = x + col * slotSize + 1;
                        int itemY = y + row * slotSize + 1;
                        
                        context.drawItem(stack, itemX, itemY);
                        context.drawStackOverlay(mc.textRenderer, stack, itemX, itemY);
                    }
                }
            }
        }
    }
    
    public int getWidth() {
        return 9 * 18;
    }
    
    public int getHeight() {
        return 3 * 18;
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
