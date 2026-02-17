package com.absolute.client.ui;

import com.absolute.client.module.Category;
import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.client.ClickGuiModule;
import com.absolute.client.ui.clickgui.Panel;
import com.absolute.client.ui.clickgui.GamePanel;
import com.absolute.client.module.impl.games.TetrisModule;
import com.absolute.client.module.impl.games.SnakeModule;
import com.absolute.client.util.AnimationUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/**
 * Premium dropdown-style ClickGUI for Absolute Client.
 */
public class ClickGUI extends Screen {

    private static final int BG_COLOR = 0xCC000000;
    private static final int PANEL_GAP = 6;

    private final List<Panel> panels = new ArrayList<>();
    private final List<GamePanel> gamePanels = new ArrayList<>();
    private static List<int[]> savedPositions = null;
    private final ThemeMenu themeMenu = new ThemeMenu();

    public ClickGUI() {
        super(Text.literal("ClickGUI"));
    }

    private net.minecraft.client.gui.widget.TextFieldWidget searchField;

    @Override
    protected void init() {
        super.init();

        int searchW = 150;
        int searchH = 18;
        searchField = new net.minecraft.client.gui.widget.TextFieldWidget(textRenderer,
                this.width / 2 - searchW / 2, this.height - 25, searchW, searchH, Text.literal("Search"));
        searchField.setChangedListener(text -> {
            for (Panel p : panels) {
                p.setSearchFilter(text);
            }
        });
        this.addSelectableChild(searchField);

        if (panels.isEmpty()) {
            Category[] cats = Category.values();
            int panelW = 120;
            int totalW = cats.length * panelW + (cats.length - 1) * PANEL_GAP;
            int startX = Math.max(4, (this.width - totalW) / 2);
            int startY = 30;

            for (int i = 0; i < cats.length; i++) {
                if (cats[i] == Category.HUD)
                    continue;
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

            gamePanels.add(new GamePanel(ModuleManager.INSTANCE.getModule(TetrisModule.class), 50, 100, 160, 210));
            gamePanels.add(new GamePanel(ModuleManager.INSTANCE.getModule(SnakeModule.class), 250, 100, 180, 180));
        }
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (searchField.charTyped(chr, modifiers))
            return true;

        for (int i = gamePanels.size() - 1; i >= 0; i--) {
            GamePanel gp = gamePanels.get(i);
            if (gp.getModule() != null && gp.getModule().isEnabled()) {
                if (gp.charTyped(chr, modifiers))
                    return true;
            }
        }
        return super.charTyped(chr, modifiers);
    }

    private final com.absolute.client.ui.clickgui.ParticleRenderer particleRenderer = new com.absolute.client.ui.clickgui.ParticleRenderer();

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // STRICT SAFETY RESET START
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

        AnimationUtil.updateDelta();

        ClickGuiModule mod = (ClickGuiModule) ModuleManager.INSTANCE.getModule(ClickGuiModule.class);
        float sf = getGuiScale();

        // Background Blur / Tint
        if (mod.backgroundBlur.getValue()) {
            ctx.fill(0, 0, this.width, this.height, 0x88000000);
        } else {
            ctx.fill(0, 0, this.width, this.height, BG_COLOR);
        }

        // Background Particles
        particleRenderer.render(ctx, this.width, this.height, mod.backgroundEffect.getValue(),
                (float) (double) mod.particleSpeed.getValue());

        // Simulated Shaders
        if (mod.bloom.getValue())
            renderBloom(ctx);
        if (mod.vignette.getValue())
            renderVignette(ctx);
        if (mod.scanlines.getValue())
            renderScanlines(ctx);
        if (mod.grayscale.getValue())
            renderGrayscale(ctx);
        if (mod.sepia.getValue())
            renderSepia(ctx);
        if (mod.grain.getValue())
            renderGrain(ctx);

        ctx.getMatrices().push();
        ctx.getMatrices().scale(sf, sf, 1.0f);

        int sx = (int) (mouseX / sf);
        int sy = (int) (mouseY / sf);

        // Render panels
        for (Panel p : panels) {
            p.render(ctx, sx, sy);
        }

        // Render game panels with extra safety (they use complex rendering)
        for (GamePanel gp : gamePanels) {
            if (gp.getModule() != null && gp.getModule().isEnabled()) {
                ctx.getMatrices().push();
                com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
                gp.render(ctx, sx, sy);
                ctx.getMatrices().pop();
                com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            }
        }

        if (themeMenu.isVisible()) {
            themeMenu.render(ctx, sx, sy);
        }

        ctx.getMatrices().pop();
        
        // STRICT SAFETY RESET END
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }

    private void renderBloom(DrawContext ctx) {
        // Simple bloom simulation by overlaying a bright, blurred-like layer
        ctx.fillGradient(0, 0, this.width, this.height, 0x11FFFFFF, 0x00FFFFFF);
    }

    private void renderChromaticAberration(DrawContext ctx) {
        // Simulate CA by drawing thin red/blue lines at the very edges or overlaying
        ctx.fill(0, 0, 1, this.height, 0x33FF0000);
        ctx.fill(this.width - 1, 0, this.width, this.height, 0x330000FF);
    }

    private void renderVignette(DrawContext ctx) {
        int vColor = 0xBB000000;
        ctx.fillGradient(0, 0, this.width, 60, vColor, 0x00000000); // top
        ctx.fillGradient(0, this.height - 60, this.width, this.height, 0x00000000, vColor); // bottom
    }

    private void renderScanlines(DrawContext ctx) {
        for (int i = 0; i < this.height; i += 2) {
            ctx.fill(0, i, this.width, i + 1, 0x0AFFFFFF);
        }
    }

    private void renderGrayscale(DrawContext ctx) {
        ctx.fill(0, 0, this.width, this.height, 0x33000000); // Overlay to dim
        // Real grayscale requires a shader, but we can simulate it by tinting
    }

    private void renderSepia(DrawContext ctx) {
        ctx.fill(0, 0, this.width, this.height, 0x22704214); // Sepia tint
    }

    private void renderGrain(DrawContext ctx) {
        java.util.Random r = new java.util.Random();
        for (int i = 0; i < 1000; i++) {
            int gx = r.nextInt(this.width);
            int gy = r.nextInt(this.height);
            ctx.fill(gx, gy, gx + 1, gy + 1, 0x11FFFFFF);
        }
    }

    private float prevScale = -1;

    private float getGuiScale() {
        ClickGuiModule m = (ClickGuiModule) ModuleManager.INSTANCE.getModule(ClickGuiModule.class);
        if (m == null || m.getScaleSetting() == null)
            return 1.0f;
        float currentScale = ((Double) m.getScaleSetting().getValue()).floatValue();

        if (prevScale != -1 && prevScale != currentScale) {
            float ratio = currentScale / prevScale;
            for (Panel p : panels) {
                p.x = (int) (p.x / ratio); // Simple adjustment, can be improved
                p.y = (int) (p.y / ratio);
            }
        }
        prevScale = currentScale;
        return currentScale;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (searchField.mouseClicked(mouseX, mouseY, button))
            return true;

        float f = getGuiScale();
        double sx = mouseX / f;
        double sy = mouseY / f;

        if (themeMenu.isVisible()) {
            if (themeMenu.mouseClicked(sx, sy, button))
                return true;
        }

        for (int i = gamePanels.size() - 1; i >= 0; i--) {
            GamePanel gp = gamePanels.get(i);
            if (gp.getModule() != null && gp.getModule().isEnabled()) {
                if (gp.mouseClicked(sx, sy, button)) {
                    gamePanels.remove(i);
                    gamePanels.add(gp);
                    return true;
                }
            }
        }

        for (int i = panels.size() - 1; i >= 0; i--) {
            if (panels.get(i).mouseClicked(sx, sy, button)) {
                Panel p = panels.remove(i);
                panels.add(p);
                return true;
            }
        }

        if (button == 1) {
            boolean over = false;
            for (Panel p : panels) {
                if (p.isInBounds(sx, sy)) {
                    over = true;
                    break;
                }
            }
            if (!over) {
                themeMenu.open((int) sx, (int) sy);
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        float f = getGuiScale();
        double sx = mouseX / f;
        double sy = mouseY / f;

        if (themeMenu.isVisible()) {
            if (themeMenu.mouseScrolled(sx, sy, verticalAmount))
                return true;
        }

        for (GamePanel gp : gamePanels) {
            // GamePanel needs mouseScrolled? It extends Panel?
            // Let's assume Panel triggers it?
            // Wait, GamePanel might NOT extend Panel.
            // Let's check GamePanel later. For now, normal panels.
        }

        for (Panel p : panels) {
            if (p.mouseScrolled(sx, sy, verticalAmount))
                return true;
        }

        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        for (Panel p : panels)
            p.mouseReleased();
        for (GamePanel gp : gamePanels)
            gp.mouseReleased();
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (searchField.keyPressed(keyCode, scanCode, modifiers))
            return true;

        for (GamePanel gp : gamePanels) {
            if (gp.getModule() != null && gp.getModule().isEnabled()) {
                if (gp.keyPressed(keyCode, scanCode, modifiers))
                    return true;
            }
        }
        for (Panel p : panels) {
            if (p.keyPressed(keyCode, scanCode, modifiers))
                return true;
        }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE && !themeMenu.isVisible()) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        savedPositions = new ArrayList<>();
        // No need to disable module here if handled elsewhere, but keeping for safety
        ModuleManager.INSTANCE.getModules().stream()
                .filter(m -> m instanceof ClickGuiModule)
                .findFirst()
                .ifPresent(m -> {
                    if (m.isEnabled())
                        m.disable();
                });
        super.close();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    public ThemeMenu getThemeMenu() {
        return themeMenu;
    }
}
