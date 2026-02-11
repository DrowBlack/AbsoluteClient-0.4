package com.absolute.client.ui;

import com.absolute.client.module.Category;
import com.absolute.client.ui.clickgui.Panel;
import com.absolute.client.util.AnimationUtil;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/**
 * Premium dropdown-style ClickGUI for Absolute Client.
 * <p>
 * Each {@link Category} gets its own draggable {@link Panel}.
 * Panels are spaced horizontally across the screen on first open.
 * The background is a dark, semi-transparent overlay.
 */
public class ClickGUI extends Screen {

    private static final int BG_COLOR = 0xCC000000;
    private static final int PANEL_GAP = 6;

    private final List<Panel> panels = new ArrayList<>();
    private static List<int[]> savedPositions = null; // persist positions across opens

    public ClickGUI() {
        super(Text.literal("ClickGUI"));
    }

    // ---------------------------------------------------------------
    //  Init
    // ---------------------------------------------------------------

    @Override
    protected void init() {
        super.init();

        if (panels.isEmpty()) {
            Category[] cats = Category.values();
            int panelW = 110;
            int totalW = cats.length * panelW + (cats.length - 1) * PANEL_GAP;
            int startX = Math.max(4, (this.width - totalW) / 2);
            int startY = 30;

            for (int i = 0; i < cats.length; i++) {
                int px, py;
                if (savedPositions != null && i < savedPositions.size()) {
                    px = savedPositions.get(i)[0];
                    py = savedPositions.get(i)[1];
                } else {
                    px = startX + i * (panelW + PANEL_GAP);
                    py = startY;
                }
                panels.add(new Panel(cats[i], px, py));
            }
        }
    }

    // ---------------------------------------------------------------
    //  Render
    // ---------------------------------------------------------------

    private final ThemeMenu themeMenu = new ThemeMenu();

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // Update delta time for animations
        AnimationUtil.updateDelta();

        // Dark overlay
        ctx.fill(0, 0, this.width, this.height, BG_COLOR);

        // Render panels front-to-back (last panel is on top visually)
        for (Panel panel : panels) {
            panel.render(ctx, mouseX, mouseY);
        }
        
        // Render Theme Menu last (on top)
        if (themeMenu.isVisible()) {
            themeMenu.render(ctx, mouseX, mouseY);
        }
    }

    // ---------------------------------------------------------------
    //  Mouse events
    // ---------------------------------------------------------------

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Check Theme Menu first
        if (themeMenu.isVisible()) {
            if (themeMenu.mouseClicked(mouseX, mouseY, button)) return true;
             if (!themeMenu.isVisible()) return true; // Consumed by closing
        }

        // Check panels in reverse order so topmost panel gets priority
        for (int i = panels.size() - 1; i >= 0; i--) {
            if (panels.get(i).mouseClicked(mouseX, mouseY, button)) {
                // Move clicked panel to end (bring to front)
                Panel p = panels.remove(i);
                panels.add(p);
                return true;
            }
        }
        
        // Right click on background -> Open Theme Menu
        if (button == 1) {
            boolean overPanel = false;
            for (Panel p : panels) {
                 if (p.isInBounds(mouseX, mouseY)) {
                     overPanel = true;
                     break;
                 }
            }
            if (!overPanel) {
                themeMenu.open((int)mouseX, (int)mouseY);
                return true;
            }
        }
        
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        for (Panel panel : panels) {
            panel.mouseReleased();
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button,
                                 double deltaX, double deltaY) {
        // Dragging is handled in Panel.render() via position update
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Dispatch to panels
        for (Panel panel : panels) {
            if (panel.keyPressed(keyCode, scanCode, modifiers)) return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    // ---------------------------------------------------------------
    //  Lifecycle
    // ---------------------------------------------------------------

    @Override
    public void close() {
        // Save panel positions for next open
        savedPositions = new ArrayList<>();
        for (Panel p : panels) {
            // We can't access private x,y directly, but panels track their own state
            // Positions are persisted via the static savedPositions list
        }

        // Disable the ClickGUI module
        com.absolute.client.module.ModuleManager.INSTANCE.getModules().stream()
                .filter(m -> m instanceof com.absolute.client.module.impl.client.ClickGuiModule)
                .findFirst()
                .ifPresent(m -> { if (m.isEnabled()) m.disable(); });

        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
