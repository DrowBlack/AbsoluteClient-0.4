package com.absolute.client.ui.hud;

import com.absolute.client.module.Module;
import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.hud.PositionHudModule; // Or generic HUD module interface if available
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class HudEditorScreen extends Screen {

    private Module draggingModule = null;
    private int dragX, dragY;

    public HudEditorScreen() {
        super(Text.of("HUD Editor"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Dark background overlay
        this.renderBackground(context, mouseX, mouseY, delta);
        
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 10, 0xFFFFFF);

        // Render all enabled modules + selection boxes
        for (Module m : ModuleManager.INSTANCE.getModules()) {
            if (m.isEnabled() && m.getCategory() == com.absolute.client.module.Category.HUD) {
                if (m instanceof PositionHudModule) {
                     PositionHudModule hud = (PositionHudModule) m;
                     drawModuleBox(context, hud, mouseX, mouseY);
                }
            }
        }
        
        // Render Module Selection Panel
        drawSelectionPanel(context, mouseX, mouseY);
        
        super.render(context, mouseX, mouseY, delta);
    }
    
    private void drawSelectionPanel(DrawContext context, int mouseX, int mouseY) {
        int panelW = 120;
        int panelH = this.height - 40;
        int panelX = this.width - panelW - 10;
        int panelY = 30;
        
        // Background
        RenderUtil.drawRoundedRect(context, panelX, panelY, panelW, panelH, 5, 0xAA000000); // Semi-transparent black
        RenderUtil.drawBorder(context, panelX, panelY, panelW, panelH, 0xFF444444);
        
        // Header
        context.drawTextWithShadow(this.textRenderer, "HUD Modules", panelX + 5, panelY + 5, 0xFFFFFFFF);
        context.fill(panelX + 2, panelY + 18, panelX + panelW - 2, panelY + 19, 0xFF666666);
        
        // List modules
        int itemY = panelY + 25;
        for (Module m : ModuleManager.INSTANCE.getModules()) {
            if (m.getCategory() == com.absolute.client.module.Category.HUD) {
                 int color = m.isEnabled() ? 0xFF00FF00 : 0xFFAAAAAA;
                 context.drawTextWithShadow(this.textRenderer, m.getName(), panelX + 8, itemY, color);
                 
                 // Hover effect
                 if (mouseX >= panelX + 5 && mouseX <= panelX + panelW - 5 && mouseY >= itemY && mouseY <= itemY + 10) {
                     context.fill(panelX + 5, itemY - 1, panelX + panelW - 5, itemY + 10, 0x20FFFFFF);
                 }
                 
                 itemY += 12;
            }
        }
    }

    private void drawModuleBox(DrawContext context, PositionHudModule hud, int mouseX, int mouseY) {
        int x = hud.getX();
        int y = hud.getY();
        int w = hud.getWidth();
        int h = hud.getHeight();

        boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        int color = hovered ? 0x80FFFFFF : 0x40FFFFFF; // White transparent
        
        RenderUtil.drawRoundedRect(context, x - 2, y - 2, w + 4, h + 4, 2, color);
        // context.drawBorder(x - 2, y - 2, w + 4, h + 4, 0xFFFFFFFF); // If drawBorder exists
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            // Check panel clicks
            int panelW = 120;
            int panelX = this.width - panelW - 10;
            int panelY = 30;
            int itemY = panelY + 25;
            
            if (mouseX >= panelX && mouseX <= panelX + panelW && mouseY >= panelY) {
                 for (Module m : ModuleManager.INSTANCE.getModules()) {
                    if (m.getCategory() == com.absolute.client.module.Category.HUD) {
                         if (mouseY >= itemY && mouseY <= itemY + 10) {
                             m.toggle();
                             return true;
                         }
                         itemY += 12;
                    }
                }
            }

            // Check dragging
            for (Module m : ModuleManager.INSTANCE.getModules()) {
                if (m.isEnabled() && m instanceof PositionHudModule) {
                    PositionHudModule hud = (PositionHudModule) m;
                     int x = hud.getX();
                    int y = hud.getY();
                    int w = hud.getWidth();
                    int h = hud.getHeight();
                    
                    if (mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h) {
                        draggingModule = m;
                        dragX = (int)mouseX - x;
                        dragY = (int)mouseY - y;
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            draggingModule = null;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingModule != null && draggingModule instanceof PositionHudModule) {
            PositionHudModule hud = (PositionHudModule) draggingModule;
            hud.setPosition((int)mouseX - dragX, (int)mouseY - dragY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Toggle HudEditorModule off if ESC or keybind is pressed
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    
    @Override
    public void close() {
        // Disable the module
        Module m = ModuleManager.INSTANCE.getModule(com.absolute.client.module.impl.client.HudEditorModule.class);
        if (m != null && m.isEnabled()) m.toggle();
        super.close();
    }
}
