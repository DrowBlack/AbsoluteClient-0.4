package com.absolute.client.ui.clickgui;

import com.absolute.client.AbsoluteClient;
import com.absolute.client.module.Module;
import com.absolute.client.settings.Setting;
import com.absolute.client.util.AnimationUtil;
import com.absolute.client.util.FontRenderer;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

/**
 * A single module row inside a {@link Panel}.
 * Left-click toggles, right-click expands settings.
 */
public class ModuleButton {

    private static final int HEIGHT = 16;
    private static final int SETTING_INDENT = 6;

    // Colours
    private static final int COLOR_BG            = 0xFF16162A;
    private static final int COLOR_BG_HOVER      = 0xFF1E1E3A;
    private static final int COLOR_ENABLED       = 0xFF6C63FF;
    private static final int COLOR_ENABLED_HOVER = 0xFF8078FF;
    private static final int COLOR_TEXT           = 0xFFE0E0E0;
    private static final int COLOR_TEXT_ENABLED   = 0xFFFFFFFF;
    private static final int COLOR_DOT            = 0xFF6C63FF;
    private static final int COLOR_ACCENT         = 0xFF6C63FF;

    private final Module module;
    private final List<SettingComponent> settingComponents = new ArrayList<>();

    private boolean expanded = false;
    private boolean binding = false;
    private float expandAnimation = 0f;   // 0 = collapsed, 1 = fully open
    private float hoverAnimation = 0f;
    private float enableAnimation = 0f;

    public ModuleButton(Module module) {
        this.module = module;
        for (Setting<?> s : module.getSettings()) {
            settingComponents.add(new SettingComponent(s));
        }
    }

    public Module getModule() {
        return module;
    }

    // ---------------------------------------------------------------
    //  Height calculation
    // ---------------------------------------------------------------

    /**
     * Total rendered height including animated settings area.
     */
    public int getHeight() {
        int settingsH = getSettingsHeight();
        int animatedH = (int)(settingsH * expandAnimation);
        return HEIGHT + animatedH;
    }

    private int getSettingsHeight() {
        if (settingComponents.isEmpty()) return 0;
        int h = 2; // top padding
        for (SettingComponent sc : settingComponents) {
            h += sc.getHeight();
        }
        return h + 2; // bottom padding
    }

    // ---------------------------------------------------------------
    //  Render
    // ---------------------------------------------------------------

    public void render(DrawContext ctx, int x, int y, int width, int mouseX, int mouseY) {
        FontRenderer fr = AbsoluteClient.fontRenderer;

        // Animate
        expandAnimation = AnimationUtil.animate(expanded ? 1f : 0f, expandAnimation, 8f);
        enableAnimation = AnimationUtil.animate(module.isEnabled() ? 1f : 0f, enableAnimation, 10f);

        boolean headerHovered = mouseX >= x && mouseX <= x + width
                && mouseY >= y && mouseY <= y + HEIGHT;
        hoverAnimation = AnimationUtil.animate(headerHovered ? 1f : 0f, hoverAnimation, 10f);

        // --- Module header row ---
        int bgColor = lerpColor(
                lerpColor(COLOR_BG, COLOR_BG_HOVER, hoverAnimation),
                lerpColor(COLOR_ENABLED, COLOR_ENABLED_HOVER, hoverAnimation),
                enableAnimation);
        RenderUtil.drawRoundedRect(ctx, x, y, width, HEIGHT, 3, bgColor);

        // Enabled indicator dot
        if (enableAnimation > 0.05f) {
            int dotAlpha = (int)(255 * enableAnimation);
            int dotColor = (dotAlpha << 24) | (COLOR_DOT & 0x00FFFFFF);
            RenderUtil.drawCircle(ctx, x + 6, y + HEIGHT / 2f, 2, dotColor);
        }

        // Module name
        int textColor = lerpColor(COLOR_TEXT, COLOR_TEXT_ENABLED, enableAnimation);
        if (fr != null) {
            String name = module.getName();
            // Available width = total width - left padding (12) - arrow area (approx 15)
            String trimmed = fr.trimToWidth(name, width - 27);
            fr.drawString(ctx, trimmed, x + 12, y + 2, textColor);
        } else {
            net.minecraft.client.font.TextRenderer tr = net.minecraft.client.MinecraftClient.getInstance().textRenderer;
            String name = module.getName();
            if (binding) name = "> " + name + " <"; // Visual feedback for binding
            String trimmed = tr.trimToWidth(name, width - 27);
            ctx.drawText(tr, trimmed, x + 12, y + 4, textColor, true);
        }

        // Keybind label
        String bindStr = binding ? "..." : (module.getKey() == 0 ? "NONE" : org.lwjgl.glfw.GLFW.glfwGetKeyName(module.getKey(), 0));
        if (bindStr == null && module.getKey() != 0) bindStr = "KEY_" + module.getKey();
        if (bindStr != null) {
            int bindColor = binding ? COLOR_ACCENT : 0xFF888888;
            if (fr != null) {
                float bindW = fr.getWidth(bindStr);
                fr.drawString(ctx, bindStr, x + width - bindW - (settingComponents.isEmpty() ? 6 : 20), y + 2, bindColor);
            } else {
                net.minecraft.client.font.TextRenderer tr = net.minecraft.client.MinecraftClient.getInstance().textRenderer;
                int bindW = tr.getWidth(bindStr);
                ctx.drawText(tr, bindStr, x + width - bindW - (settingComponents.isEmpty() ? 6 : 20), y + 4, bindColor, false);
            }
        }

        // Expand arrow (if has settings)
        if (!settingComponents.isEmpty()) {
            String arrow = expanded ? "v" : ">";
            if (fr != null) {
                float arrowW = fr.getWidth(arrow);
                fr.drawString(ctx, arrow, x + width - arrowW - 6, y + 2, 0xFF888888);
            } else {
                net.minecraft.client.font.TextRenderer tr = net.minecraft.client.MinecraftClient.getInstance().textRenderer;
                int arrowW = tr.getWidth(arrow);
                ctx.drawText(tr, arrow, x + width - arrowW - 6, y + 4, 0xFF888888, false);
            }
        }

        // --- Settings area (scissored & animated) ---
        if (expandAnimation > 0.01f) {
            int settingsY = y + HEIGHT;
            int totalSettingsH = getSettingsHeight();
            int visibleH = (int)(totalSettingsH * expandAnimation);

            RenderUtil.scissor(ctx, x, settingsY, width, visibleH);

            int sy = settingsY + 2;
            int sw = width - SETTING_INDENT * 2;
            int sx = x + SETTING_INDENT;

            for (SettingComponent sc : settingComponents) {
                if (sc.getHeight() == 0) continue;
                sc.render(ctx, sx, sy, sw, mouseX, mouseY);
                sy += sc.getHeight();
            }

            RenderUtil.endScissor(ctx);
        }
    }

    // ---------------------------------------------------------------
    //  Mouse interaction
    // ---------------------------------------------------------------

    public boolean mouseClicked(double mouseX, double mouseY, int button,
                                 int x, int y, int width) {
        // Header click
        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + HEIGHT) {
            if (button == 0) {
                module.toggle();
                return true;
            }
            if (button == 1 && !settingComponents.isEmpty()) {
                expanded = !expanded;
                return true;
            }
            if (button == 2) {
                binding = !binding;
                return true;
            }
        }

        // Settings area click
        if (expanded && expandAnimation > 0.5f) {
            int sy = y + HEIGHT + 2;
            int sx = x + SETTING_INDENT;
            int sw = width - SETTING_INDENT * 2;

            for (SettingComponent sc : settingComponents) {
                if (sc.getHeight() == 0) continue;
                if (sc.mouseClicked(mouseX, mouseY, button, sx, sy, sw)) return true;
                sy += sc.getHeight();
            }
        }
        return false;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (binding) {
            if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_DELETE || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_BACKSPACE) {
                module.setKey(0);
            } else {
                module.setKey(keyCode);
            }
            binding = false;
            return true;
        }
        return false;
    }

    public void mouseReleased() {
        for (SettingComponent sc : settingComponents) {
            sc.mouseReleased();
        }
    }

    public boolean isDraggingSlider() {
        for (SettingComponent sc : settingComponents) {
            if (sc.isDragging()) return true;
        }
        return false;
    }

    // ---------------------------------------------------------------
    //  Helpers
    // ---------------------------------------------------------------

    private static int lerpColor(int c1, int c2, float t) {
        int a1 = (c1 >> 24) & 0xFF, r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >> 24) & 0xFF, r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        int a = (int)(a1 + (a2 - a1) * t), r = (int)(r1 + (r2 - r1) * t);
        int g = (int)(g1 + (g2 - g1) * t), b = (int)(b1 + (b2 - b1) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
