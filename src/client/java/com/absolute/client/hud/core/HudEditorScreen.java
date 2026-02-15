package com.absolute.client.hud.core;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.client.ClickGuiModule;
import com.absolute.client.ui.clickgui.Panel;
import com.absolute.client.util.AnimationUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class HudEditorScreen extends Screen {

    private final Panel hudPanel;
    private Module draggingModule = null;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    public HudEditorScreen() {
        super(Text.of("HUD Editor"));
        this.hudPanel = new Panel(Category.HUD, 20, 20);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        AnimationUtil.updateDelta();

        ClickGuiModule mod = (ClickGuiModule) ModuleManager.INSTANCE.getModule(ClickGuiModule.class);
        float sf = getGuiScale();

        // Dark overlay
        ctx.fill(0, 0, this.width, this.height, 0x88000000);

        ctx.getMatrices().push();
        ctx.getMatrices().scale(sf, sf, 1.0f);

        int sx = (int) (mouseX / sf);
        int sy = (int) (mouseY / sf);

        // Render HUD Modules
        List<Module> hudModules = ModuleManager.INSTANCE.getModulesByCategory(Category.HUD);
        for (Module m : hudModules) {
            if (m.isEnabled()) {
                callMethod(m, "render", new Object[] { ctx, (int) (this.width / sf), (int) (this.height / sf) },
                        new Class[] { DrawContext.class, int.class, int.class });
            }
        }

        // Render Panel
        hudPanel.render(ctx, sx, sy);

        // Reset Button
        int rx = 20;
        int ry = hudPanel.getTotalHeight() + 30;
        boolean hoverReset = sx >= rx && sx <= rx + 80 && sy >= ry && sy <= ry + 20;
        com.absolute.client.util.RenderUtil.drawRoundedRect(ctx, rx, ry, 80, 20, 4,
                hoverReset ? 0xAA666666 : 0xAA444444);
        ctx.drawCenteredTextWithShadow(this.textRenderer, "Reset Pos", rx + 40, ry + 6, 0xFFFFFFFF);

        // Render Highlight for dragging
        if (draggingModule != null) {
            int x = ((Number) callMethod(draggingModule, "getX", null, null)).intValue();
            int y = ((Number) callMethod(draggingModule, "getY", null, null)).intValue();
            int w = ((Number) callMethod(draggingModule, "getWidth", null, null)).intValue();
            int h = ((Number) callMethod(draggingModule, "getHeight", null, null)).intValue();
            ctx.fill(x - 1, y - 1, x + w + 1, y, 0xAAFFFFFF);
            ctx.fill(x - 1, y + h, x + w + 1, y + h + 1, 0xAAFFFFFF);
            ctx.fill(x - 1, y - 1, x, y + h + 1, 0xAAFFFFFF);
            ctx.fill(x + w, y - 1, x + w + 1, y + h + 1, 0xAAFFFFFF);
        }

        ctx.getMatrices().pop();

        ctx.drawCenteredTextWithShadow(this.textRenderer, "HUD Editor - Drag modules and use panel for settings",
                this.width / 2, 8, 0xFFAAAAAA);
    }

    private Object callMethod(Object obj, String name, Object[] args, Class[] types) {
        try {
            java.lang.reflect.Method m = obj.getClass().getMethod(name, types == null ? new Class[0] : types);
            return m.invoke(obj, args == null ? new Object[0] : args);
        } catch (Exception e) {
            return 0;
        }
    }

    private float getGuiScale() {
        ClickGuiModule m = (ClickGuiModule) ModuleManager.INSTANCE.getModule(ClickGuiModule.class);
        return m == null ? 1.0f : ((Double) m.getScaleSetting().getValue()).floatValue();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        float f = getGuiScale();
        double sx = mouseX / f;
        double sy = mouseY / f;

        if (hudPanel.mouseClicked(sx, sy, button))
            return true;

        // Reset positions
        int rx = 20;
        int ry = hudPanel.getTotalHeight() + 30;
        if (sx >= rx && sx <= rx + 80 && sy >= ry && sy <= ry + 20) {
            List<Module> hudModules = ModuleManager.INSTANCE.getModulesByCategory(Category.HUD);
            for (Module m : hudModules) {
                int dx = ((Number) callMethod(m, "getDefaultX", null, null)).intValue();
                int dy = ((Number) callMethod(m, "getDefaultY", null, null)).intValue();
                callMethod(m, "setPosition", new Object[] { dx, dy }, new Class[] { int.class, int.class });
            }
            return true;
        }

        if (button == 0) {
            List<Module> hudModules = ModuleManager.INSTANCE.getModulesByCategory(Category.HUD);
            for (Module m : hudModules) {
                if (m.isEnabled()) {
                    int x = ((Number) callMethod(m, "getX", null, null)).intValue();
                    int y = ((Number) callMethod(m, "getY", null, null)).intValue();
                    int w = ((Number) callMethod(m, "getWidth", null, null)).intValue();
                    int h = ((Number) callMethod(m, "getHeight", null, null)).intValue();
                    if (sx >= x && sx <= x + w && sy >= y && sy <= y + h) {
                        draggingModule = m;
                        dragOffsetX = (int) (sx - x);
                        dragOffsetY = (int) (sy - y);
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        hudPanel.mouseReleased();
        draggingModule = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingModule != null && button == 0) {
            float f = getGuiScale();
            int sx = (int) (mouseX / f);
            int sy = (int) (mouseY / f);
            callMethod(draggingModule, "setPosition", new Object[] { sx - dragOffsetX, sy - dragOffsetY },
                    new Class[] { int.class, int.class });
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (hudPanel.keyPressed(keyCode, scanCode, modifiers))
            return true;
        if (keyCode == 256) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        float f = getGuiScale();
        double sx = mouseX / f;
        double sy = mouseY / f;

        if (hudPanel.mouseScrolled(sx, sy, verticalAmount))
            return true;

        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
