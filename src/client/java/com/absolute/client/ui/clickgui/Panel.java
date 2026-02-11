package com.absolute.client.ui.clickgui;

import com.absolute.client.AbsoluteClient;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.module.ModuleManager;
import com.absolute.client.util.AnimationUtil;
import com.absolute.client.util.FontRenderer;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

/**
 * A draggable category panel containing module buttons.
 * Gradient-coloured header, rounded body, scissored content.
 */
public class Panel {

    private static final int HEADER_HEIGHT = 22;
    private static final int PANEL_WIDTH   = 110;
    private static final int GAP           = 1;

    // Colours
    private static final int COLOR_BODY        = 0xEE0E0E1E;
    private static final int COLOR_HEADER_L    = 0xFF6C63FF;
    private static final int COLOR_HEADER_R    = 0xFFB563FF;
    private static final int COLOR_HEADER_TEXT  = 0xFFFFFFFF;

    private final Category category;
    private final List<ModuleButton> buttons = new ArrayList<>();

    private int x, y;
    private boolean dragging = false;
    private int dragOffsetX, dragOffsetY;
    private boolean open = true;
    private float openAnimation = 1f;

    // Per-category gradient colours
    private int headerColorL;
    private int headerColorR;

    public Panel(Category category, int x, int y) {
        this.category = category;
        this.x = x;
        this.y = y;

        // Assign unique gradient per category
        switch (category) {
            case COMBAT:   headerColorL = 0xFFFF4D4D; headerColorR = 0xFFFF8C42; break;
            case RENDER:   headerColorL = 0xFF6C63FF; headerColorR = 0xFFB563FF; break;
            case MOVEMENT: headerColorL = 0xFF00C9FF; headerColorR = 0xFF00FFC8; break;
            case MISC:     headerColorL = 0xFFFF6B6B; headerColorR = 0xFFFFBB6B; break;
            case CLIENT:   headerColorL = 0xFF8E2DE2; headerColorR = 0xFF4A00E0; break;
            case HUD:      headerColorL = 0xFF11998E; headerColorR = 0xFF38EF7D; break;
            case GAMES:    headerColorL = 0xFFF953C6; headerColorR = 0xFFB91D73; break;
            default:       headerColorL = COLOR_HEADER_L; headerColorR = COLOR_HEADER_R; break;
        }

        // Populate buttons
        List<Module> modules = ModuleManager.INSTANCE.getModulesByCategory(category);
        for (Module m : modules) {
            buttons.add(new ModuleButton(m));
        }
    }

    public Category getCategory() {
        return category;
    }

    // ---------------------------------------------------------------
    //  Dimensions
    // ---------------------------------------------------------------

    private int getContentHeight() {
        int h = 0;
        for (ModuleButton btn : buttons) {
            h += btn.getHeight() + GAP;
        }
        return h + 4; // bottom padding
    }

    public int getTotalHeight() {
        return HEADER_HEIGHT + (int)(getContentHeight() * openAnimation);
    }

    // ---------------------------------------------------------------
    //  Render
    // ---------------------------------------------------------------

    public void render(DrawContext ctx, int mouseX, int mouseY) {
        // Update drag position
        if (dragging) {
            x = mouseX - dragOffsetX;
            y = mouseY - dragOffsetY;
        }
        openAnimation = AnimationUtil.animate(open ? 1f : 0f, openAnimation, 8f);

        int contentH = getContentHeight();
        int visibleH = (int)(contentH * openAnimation);
        int totalH = HEADER_HEIGHT + visibleH;

        // --- Body background ---
        RenderUtil.drawRoundedRect(ctx, x, y, PANEL_WIDTH, totalH, 6, COLOR_BODY);

        // --- Header gradient ---
        RenderUtil.drawHorizontalGradientRoundedRect(ctx, x, y,
                PANEL_WIDTH, HEADER_HEIGHT, 6, headerColorL, headerColorR);

        // --- Header text ---
        FontRenderer fr = AbsoluteClient.fontRenderer;
        if (fr != null) {
            float textX = x + (PANEL_WIDTH - fr.getWidth(category.name())) / 2f;
            fr.drawStringWithShadow(ctx, category.name(), textX, y + 4, COLOR_HEADER_TEXT);
        } else {
            net.minecraft.client.font.TextRenderer tr = net.minecraft.client.MinecraftClient.getInstance().textRenderer;
            int textX = x + (PANEL_WIDTH - tr.getWidth(category.name())) / 2;
            ctx.drawText(tr, category.name(), textX, y + 6, COLOR_HEADER_TEXT, false);
        }

        // --- Toggle arrow ---
        String arrow = open ? "v" : ">";
        if (fr != null) {
            fr.drawString(ctx, arrow, x + PANEL_WIDTH - 14, y + 4, 0xAAFFFFFF);
        } else {
            net.minecraft.client.font.TextRenderer tr = net.minecraft.client.MinecraftClient.getInstance().textRenderer;
            ctx.drawText(tr, arrow, x + PANEL_WIDTH - 14, y + 6, 0xAAFFFFFF, false);
        }

        // --- Module buttons (scissored) ---
        if (openAnimation > 0.01f) {
            int bodyY = y + HEADER_HEIGHT;
            RenderUtil.scissor(ctx, x, bodyY, PANEL_WIDTH, visibleH);

            int by = bodyY + 2;
            int bw = PANEL_WIDTH - 4;
            int bx = x + 2;
            for (ModuleButton btn : buttons) {
                btn.render(ctx, bx, by, bw, mouseX, mouseY);
                by += btn.getHeight() + GAP;
            }

            RenderUtil.endScissor(ctx);
        }
    }

    // ---------------------------------------------------------------
    //  Mouse interaction
    // ---------------------------------------------------------------

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Header click → toggle open or start drag
        if (mouseX >= x && mouseX <= x + PANEL_WIDTH
                && mouseY >= y && mouseY <= y + HEADER_HEIGHT) {
            if (button == 1) {
                open = !open;
                return true;
            }
            if (button == 0) {
                dragging = true;
                dragOffsetX = (int) mouseX - x;
                dragOffsetY = (int) mouseY - y;
                return true;
            }
        }

        // Module buttons
        if (open && openAnimation > 0.5f) {
            int by = y + HEADER_HEIGHT + 2;
            int bw = PANEL_WIDTH - 4;
            int bx = x + 2;
            for (ModuleButton btn : buttons) {
                if (btn.mouseClicked(mouseX, mouseY, button, bx, by, bw)) return true;
                by += btn.getHeight() + GAP;
            }
        }
        return false;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (open && openAnimation > 0.5f) {
            for (ModuleButton btn : buttons) {
                if (btn.keyPressed(keyCode, scanCode, modifiers)) return true;
            }
        }
        return false;
    }

    public void mouseReleased() {
        dragging = false;
        for (ModuleButton btn : buttons) {
            btn.mouseReleased();
        }
    }

    public boolean isDragging() {
        if (dragging) return true;
        for (ModuleButton btn : buttons) {
            if (btn.isDraggingSlider()) return true;
        }
        return false;
    }

    public boolean isInBounds(double mouseX, double mouseY) {
        return mouseX >= x && mouseX <= x + PANEL_WIDTH
                && mouseY >= y && mouseY <= y + getTotalHeight();
    }
}
