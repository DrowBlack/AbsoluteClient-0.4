package com.absolute.client.ui.clickgui;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.module.ModuleManager;
import com.absolute.client.util.AnimationUtil;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

/**
 * A draggable category panel containing module buttons.
 * Gradient-coloured header, rounded body, scissored content.
 */
public class Panel {

    private static final int HEADER_HEIGHT = 22;
    private static final int PANEL_WIDTH = 120;
    private static final int GAP = 1;

    // Colours
    private static final int COLOR_BODY = 0xEE0E0E1E;
    private static final int COLOR_HEADER_L = 0xFF6C63FF;
    private static final int COLOR_HEADER_R = 0xFFB563FF;
    private static final int COLOR_HEADER_TEXT = 0xFFFFFFFF;

    private final Category category;
    private final List<ModuleButton> buttons = new ArrayList<>();

    public int x, y;
    private boolean dragging = false;
    private int dragOffsetX, dragOffsetY;
    private boolean open = true;
    private float openAnimation = 1f;
    
    // Scroll functionality
    private float scrollOffset = 0f;
    private static final int MAX_VISIBLE_HEIGHT = 300; // Maximum height before scrolling is needed

    // Per-category gradient colours
    private int headerColorL;
    private int headerColorR;

    public Panel(Category category, int x, int y) {
        this.category = category;
        this.x = x;
        this.y = y;

        // Assign unique gradient per category
        switch (category) {
            case COMBAT:
                headerColorL = 0xFFFF4D4D;
                headerColorR = 0xFFFF8C42;
                break;
            case RENDER:
                headerColorL = 0xFF6C63FF;
                headerColorR = 0xFFB563FF;
                break;
            case MOVEMENT:
                headerColorL = 0xFF00C9FF;
                headerColorR = 0xFF00FFC8;
                break;
            case MISC:
                headerColorL = 0xFFFF6B6B;
                headerColorR = 0xFFFFBB6B;
                break;
            case CLIENT:
                headerColorL = 0xFF8E2DE2;
                headerColorR = 0xFF4A00E0;
                break;
            case HUD:
                headerColorL = 0xFF11998E;
                headerColorR = 0xFF38EF7D;
                break;
            case GAMES:
                headerColorL = 0xFFF953C6;
                headerColorR = 0xFFB91D73;
                break;
            default:
                headerColorL = COLOR_HEADER_L;
                headerColorR = COLOR_HEADER_R;
                break;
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

    private String searchFilter = "";

    public void setSearchFilter(String filter) {
        this.searchFilter = filter.toLowerCase();
    }

    private boolean isVisible(ModuleButton btn) {
        return searchFilter.isEmpty() || btn.getModule().getName().toLowerCase().contains(searchFilter);
    }

    // ---------------------------------------------------------------
    // Dimensions
    // ---------------------------------------------------------------

    private int getContentHeight() {
        int h = 0;
        for (ModuleButton btn : buttons) {
            if (isVisible(btn))
                h += btn.getHeight() + GAP;
        }
        return h + 4; // bottom padding
    }

    public int getTotalHeight() {
        int contentH = getContentHeight();
        int visibleH = Math.min(contentH, MAX_VISIBLE_HEIGHT);
        return HEADER_HEIGHT + (int) (visibleH * openAnimation);
    }
    
    private int getVisibleContentHeight() {
        int contentH = getContentHeight();
        return Math.min(contentH, MAX_VISIBLE_HEIGHT);
    }
    
    private float getMaxScrollOffset() {
        int contentH = getContentHeight();
        if (contentH <= MAX_VISIBLE_HEIGHT) {
            return 0f;
        }
        return contentH - MAX_VISIBLE_HEIGHT;
    }

    // ---------------------------------------------------------------
    // Render
    // ---------------------------------------------------------------

    public void render(DrawContext ctx, int mouseX, int mouseY) {
        // Ensure clean render state at start
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        // Update drag position
        if (dragging) {
            x = mouseX - dragOffsetX;
            y = mouseY - dragOffsetY;
        }
        openAnimation = AnimationUtil.animate(open ? 1f : 0f, openAnimation, 8f);

        int visibleH = getVisibleContentHeight();
        int totalH = HEADER_HEIGHT + (int)(visibleH * openAnimation);

        // Fetch colors from module
        com.absolute.client.module.impl.client.ClickGuiModule mod = (com.absolute.client.module.impl.client.ClickGuiModule) ModuleManager.INSTANCE
                .getModule(com.absolute.client.module.impl.client.ClickGuiModule.class);

        int bodyCol = COLOR_BODY;
        int headL = headerColorL;
        int headR = headerColorR;

        if (mod != null) {
            String currentTheme = mod.theme.getValue();
            switch (currentTheme) {
                case "Dark":
                    bodyCol = 0xEE111111;
                    headL = 0xFF222222;
                    headR = 0xFF333333;
                    break;
                case "Ocean":
                    bodyCol = 0xEE0B1B2B;
                    headL = 0xFF2193B0;
                    headR = 0xFF6DD5ED;
                    break;
                case "Forest":
                    bodyCol = 0xEE0B210B;
                    headL = 0xFF11998E;
                    headR = 0xFF38EF7D;
                    break;
                case "Sunset":
                    bodyCol = 0xEE2B0B1B;
                    headL = 0xFFEE0979;
                    headR = 0xFFFF6A00;
                    break;
                case "Valentine":
                    bodyCol = 0xEE210B11;
                    headL = 0xFFFF4E50;
                    headR = 0xFFF9D423; // Actually a bit yellow-ish but looks nice with red
                    break;
                case "Custom":
                    bodyCol = mod.bodyColor.getRGB();
                    headL = mod.headerColor.getRGB();
                    headR = mod.accentColor.getRGB();
                    break;
            }

            if (mod.rainbowAccent.getValue()) {
                float hue = (System.currentTimeMillis() % 4000) / 4000f;
                headL = java.awt.Color.HSBtoRGB(hue, 0.7f, 1.0f);
                headR = java.awt.Color.HSBtoRGB((hue + 0.1f) % 1.0f, 0.7f, 1.0f);
            }
        }

        // --- Glow / Shadow ---
        if (mod != null && mod.glowIntensity.getValue() > 0.01) {
            float intensity = ((Double) mod.glowIntensity.getValue()).floatValue();
            int gCol = mod.glowColor.getRGB();
            int alpha = (int) (0x33 * intensity);
            int glowCol = (alpha << 24) | (gCol & 0x00FFFFFF);
            RenderUtil.drawGlow(ctx, x, y, PANEL_WIDTH, totalH, (int) (4 * intensity), glowCol);
        }

        // --- Body background (Glassmorphism) ---
        int finalBodyCol = bodyCol;
        if (mod != null && mod.glassmorphism.getValue()) {
            // Simulate glass by keeping it semi-translucent
            finalBodyCol = (0x99 << 24) | (bodyCol & 0x00FFFFFF);
        }
        RenderUtil.drawRoundedRect(ctx, x, y, PANEL_WIDTH, totalH, 6, finalBodyCol);

        // --- Header gradient ---
        RenderUtil.drawHorizontalGradientRoundedRect(ctx, x, y,
                PANEL_WIDTH, HEADER_HEIGHT, 6, headL, headR);

        // --- Border ---
        RenderUtil.drawRoundedRectOutline(ctx, x, y, PANEL_WIDTH, totalH, 6, 1, 0x44FFFFFF);

        // --- Header text ---
        MinecraftClient mc = MinecraftClient.getInstance();
        float textX = x + (PANEL_WIDTH - mc.textRenderer.getWidth(category.name())) / 2f;
        ctx.drawTextWithShadow(mc.textRenderer, category.name(), (int)textX, (int)y + 4, COLOR_HEADER_TEXT);

        // --- Toggle arrow ---
        String arrow = open ? "v" : ">";
        ctx.drawText(mc.textRenderer, arrow, (int)x + PANEL_WIDTH - 14, (int)y + 4, 0xAAFFFFFF, false);

        // --- Module buttons (scissored) ---
        if (openAnimation > 0.01f) {
            int bodyY = y + HEADER_HEIGHT;
            RenderUtil.scissor(ctx, x, bodyY, PANEL_WIDTH, (int)(visibleH * openAnimation));

            int by = bodyY + 2 - (int)scrollOffset;
            int bw = PANEL_WIDTH - 4;
            int bx = x + 2;
            for (ModuleButton btn : buttons) {
                if (!isVisible(btn))
                    continue;
                btn.render(ctx, bx, by, bw, mouseX, mouseY);
                by += btn.getHeight() + GAP;
            }

            RenderUtil.endScissor(ctx);
            
            // Draw scrollbar if needed
            if (getContentHeight() > MAX_VISIBLE_HEIGHT) {
                drawScrollbar(ctx, bodyY, (int)(visibleH * openAnimation));
            }
        }
        
        // Ensure clean render state at end
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }

    // ---------------------------------------------------------------
    // Mouse interaction
    // ---------------------------------------------------------------

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Header click → toggle open or start drag
        if (mouseX >= x && mouseX <= x + PANEL_WIDTH
                && mouseY >= y && mouseY <= y + HEADER_HEIGHT) {
            if (button == 1) {
                open = !open;
                if (!open) {
                    scrollOffset = 0f; // Reset scroll when closing
                }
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
            int by = y + HEADER_HEIGHT + 2 - (int)scrollOffset;
            int bw = PANEL_WIDTH - 4;
            int bx = x + 2;
            for (ModuleButton btn : buttons) {
                if (!isVisible(btn))
                    continue;
                if (btn.mouseClicked(mouseX, mouseY, button, bx, by, bw))
                    return true;
                by += btn.getHeight() + GAP;
            }
        }
        return false;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (open && openAnimation > 0.5f) {
            for (ModuleButton btn : buttons) {
                if (!isVisible(btn))
                    continue;
                if (btn.keyPressed(keyCode, scanCode, modifiers))
                    return true;
            }
        }
        return false;
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        // First, try to scroll settings if any module button handles it
        if (open && openAnimation > 0.5f) {
            int by = y + HEADER_HEIGHT + 2 - (int)scrollOffset;
            int bw = PANEL_WIDTH - 4;
            int bx = x + 2;
            for (ModuleButton btn : buttons) {
                if (!isVisible(btn))
                    continue;
                if (btn.mouseScrolled(mouseX, mouseY, amount, bx, by, bw))
                    return true;
                by += btn.getHeight() + GAP;
            }
        }
        
        // If no settings handled scroll, try panel scroll
        if (mouseX >= x && mouseX <= x + PANEL_WIDTH
                && mouseY >= y + HEADER_HEIGHT && mouseY <= y + getTotalHeight()) {
            
            float maxScroll = getMaxScrollOffset();
            if (maxScroll > 0) {
                // Smooth scroll with acceleration
                float scrollAmount = (float)(amount * 15); // Increased from 10 to 15 for faster scroll
                scrollOffset -= scrollAmount;
                scrollOffset = Math.max(0, Math.min(scrollOffset, maxScroll));
                return true;
            }
        }
        
        return false;
    }

    public void mouseReleased() {
        dragging = false;
        for (ModuleButton btn : buttons) {
            if (!isVisible(btn))
                continue;
            btn.mouseReleased();
        }
    }

    public boolean isDragging() {
        if (dragging)
            return true;
        for (ModuleButton btn : buttons) {
            if (!isVisible(btn))
                continue;
            if (btn.isDraggingSlider())
                return true;
        }
        return false;
    }

    public boolean isInBounds(double mouseX, double mouseY) {
        return mouseX >= x && mouseX <= x + PANEL_WIDTH
                && mouseY >= y && mouseY <= y + getTotalHeight();
    }
    
    private void drawScrollbar(DrawContext ctx, int bodyY, int visibleH) {
        int contentH = getContentHeight();
        if (contentH <= MAX_VISIBLE_HEIGHT) return;
        
        // Scrollbar dimensions
        int scrollbarWidth = 4;
        int scrollbarX = x + PANEL_WIDTH - scrollbarWidth - 3;
        
        // Calculate scrollbar height and position
        float scrollRatio = (float) MAX_VISIBLE_HEIGHT / contentH;
        int scrollbarHeight = Math.max(20, (int)(visibleH * scrollRatio));
        
        float scrollProgress = scrollOffset / getMaxScrollOffset();
        int scrollbarY = bodyY + (int)((visibleH - scrollbarHeight) * scrollProgress);
        
        // Draw scrollbar track (subtle background)
        RenderUtil.drawRoundedRect(ctx, scrollbarX, bodyY, scrollbarWidth, visibleH, 2, 0x22FFFFFF);
        
        // Draw scrollbar thumb with gradient effect
        int thumbColor = 0xAAFFFFFF;
        
        // Add hover effect if mouse is near scrollbar
        // (This would require mouse position, but we can add a subtle glow)
        RenderUtil.drawRoundedRect(ctx, scrollbarX, scrollbarY, scrollbarWidth, scrollbarHeight, 2, thumbColor);
        
        // Add inner highlight for depth
        RenderUtil.drawRoundedRect(ctx, scrollbarX + 1, scrollbarY + 1, scrollbarWidth - 2, scrollbarHeight - 2, 1, 0x33FFFFFF);
    }
}
