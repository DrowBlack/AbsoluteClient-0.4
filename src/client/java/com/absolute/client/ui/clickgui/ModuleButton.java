package com.absolute.client.ui.clickgui;

import com.absolute.client.module.Module;
import com.absolute.client.settings.Setting;
import com.absolute.client.util.AnimationUtil;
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
    private static final int COLOR_BG = 0xFF16162A;
    private static final int COLOR_BG_HOVER = 0xFF1E1E3A;
    private static final int COLOR_ENABLED = 0xFF6C63FF;
    private static final int COLOR_ENABLED_HOVER = 0xFF8078FF;
    private static final int COLOR_TEXT = 0xFFE0E0E0;
    private static final int COLOR_TEXT_ENABLED = 0xFFFFFFFF;
    private static final int COLOR_DOT = 0xFF6C63FF;
    private static final int COLOR_ACCENT = 0xFF6C63FF;

    private final Module module;
    private final List<SettingComponent> settingComponents = new ArrayList<>();

    private boolean expanded = false;
    private boolean binding = false;
    private float expandAnimation = 0f; // 0 = collapsed, 1 = fully open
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
    // Height calculation
    // ---------------------------------------------------------------

    /**
     * Total rendered height including animated settings area.
     */
    private static final int MAX_SETTINGS_HEIGHT = 200;
    private float scrollY = 0;

    // ...

    /**
     * Total rendered height including animated settings area.
     */
    public int getHeight() {
        int settingsH = getSettingsHeight();
        int realH = Math.min(settingsH, MAX_SETTINGS_HEIGHT);
        int animatedH = (int) (realH * expandAnimation);
        return HEIGHT + animatedH;
    }

    // ...

    private int getSettingsHeight() {
        if (settingComponents.isEmpty())
            return 0;
        int h = 2; // top padding
        for (SettingComponent sc : settingComponents) {
            h += sc.getHeight();
        }
        return h + 2; // bottom padding
    }

    public void render(DrawContext ctx, int x, int y, int width, int mouseX, int mouseY) {
        // Ensure clean render state
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        net.minecraft.client.MinecraftClient mc = net.minecraft.client.MinecraftClient.getInstance();

        // Animate
        expandAnimation = AnimationUtil.animate(expanded ? 1f : 0f, expandAnimation, 12f);
        enableAnimation = AnimationUtil.animate(module.isEnabled() ? 1f : 0f, enableAnimation, 10f);

        boolean headerHovered = mouseX >= x && mouseX <= x + width
                && mouseY >= y && mouseY <= y + HEIGHT;
        hoverAnimation = AnimationUtil.animate(headerHovered ? 1f : 0f, hoverAnimation, 10f);

        // Get toggle colors from ClickGuiModule
        com.absolute.client.module.impl.client.ClickGuiModule guiMod = 
            (com.absolute.client.module.impl.client.ClickGuiModule) com.absolute.client.module.ModuleManager.INSTANCE
                .getModule(com.absolute.client.module.impl.client.ClickGuiModule.class);
        
        int toggleColor = COLOR_ENABLED;
        int toggleHoverColor = COLOR_ENABLED_HOVER;
        int dotColor = COLOR_DOT;
        int disabledColor = COLOR_BG;
        int disabledHoverColor = COLOR_BG_HOVER;
        int disabledDotColor = COLOR_DOT;
        
        if (guiMod != null) {
            // Use enabled toggle colors for enabled modules
            if (guiMod.enabledToggleColor != null && guiMod.enabledToggleDot != null) {
                toggleColor = guiMod.enabledToggleColor.getRGB();
                dotColor = guiMod.enabledToggleDot.getRGB();
            }
            
            // Disabled module colors
            if (guiMod.disabledToggleColor != null && guiMod.disabledToggleDot != null) {
                disabledColor = guiMod.disabledToggleColor.getRGB();
                disabledDotColor = guiMod.disabledToggleDot.getRGB();
            }
            
            toggleHoverColor = brightenColor(toggleColor, 1.2f);
            disabledHoverColor = brightenColor(disabledColor, 1.2f);
        }

        // --- Module header row ---
        int bgColor = lerpColor(
                lerpColor(disabledColor, disabledHoverColor, hoverAnimation),
                lerpColor(toggleColor, toggleHoverColor, hoverAnimation),
                enableAnimation);
        RenderUtil.drawRoundedRect(ctx, x, y, width, HEIGHT, 3, bgColor);

        // Enabled indicator dot - use appropriate color based on enabled state
        if (enableAnimation > 0.05f) {
            int dotAlpha = (int) (255 * enableAnimation);
            int finalDotColor = (dotAlpha << 24) | (dotColor & 0x00FFFFFF);
            RenderUtil.drawCircle(ctx, x + 6, y + HEIGHT / 2f, 2, finalDotColor);
        } else if (guiMod != null && guiMod.disabledToggleDot != null) {
            // Show disabled dot even when module is off
            int dotAlpha = (int) (255 * (1f - enableAnimation) * 0.3f); // Subtle dot for disabled
            int finalDotColor = (dotAlpha << 24) | (disabledDotColor & 0x00FFFFFF);
            RenderUtil.drawCircle(ctx, x + 6, y + HEIGHT / 2f, 2, finalDotColor);
        }

        // Calculate available widths to prevent overlap
        int leftPadding = 12;
        int rightPadding = 6;
        int arrowWidth = settingComponents.isEmpty() ? 0 : 12;

        // Keybind label - calculate first to know its width
        String bindStr = binding ? "..."
                : (module.getKey() == 0 || module.getKey() == -1 ? "" : org.lwjgl.glfw.GLFW.glfwGetKeyName(module.getKey(), 0));
        if (bindStr == null && module.getKey() != 0 && module.getKey() != -1)
            bindStr = "KEY_" + module.getKey();

        int bindWidth = 0;
        if (bindStr != null && !bindStr.isEmpty()) {
            bindWidth = (int) mc.textRenderer.getWidth(bindStr) + 4; // 4px spacing
        }

        // Module name - trim to fit available space
        int availableNameWidth = width - leftPadding - rightPadding - arrowWidth - bindWidth;
        int textColor = lerpColor(COLOR_TEXT, COLOR_TEXT_ENABLED, enableAnimation);

        String name = module.getName();
        if (binding)
            name = "> " + name + " <";
        String trimmed = mc.textRenderer.trimToWidth(name, Math.max(20, availableNameWidth));
        ctx.drawText(mc.textRenderer, trimmed, (int)x + leftPadding, (int)y + 2, textColor, false);

        // Keybind label - render if exists
        if (bindStr != null && !bindStr.isEmpty()) {
            int bindColor = binding ? COLOR_ACCENT : 0xFF888888;
            int bindX = x + width - rightPadding - arrowWidth - bindWidth + 2;
            ctx.drawText(mc.textRenderer, bindStr, (int)bindX, (int)y + 2, bindColor, false);
        }

        // Expand arrow (if has settings)
        if (!settingComponents.isEmpty()) {
            String arrow = expanded ? "v" : ">";
            int arrowX = x + width - rightPadding - 8;
            ctx.drawText(mc.textRenderer, arrow, (int)arrowX, (int)y + 2, 0xFF888888, false);
        }

        // --- Settings area (scissored & animated) ---
        if (expandAnimation > 0.01f) {
            int settingsY = y + HEIGHT;
            int totalSettingsH = getSettingsHeight();
            int visibleH = (int) (Math.min(totalSettingsH, MAX_SETTINGS_HEIGHT) * expandAnimation);

            RenderUtil.scissor(ctx, x, settingsY, width, visibleH);

            int sy = settingsY + 2 + (int) scrollY;
            int sw = width - SETTING_INDENT * 2;
            int sx = x + SETTING_INDENT;

            for (SettingComponent sc : settingComponents) {
                if (sc.getHeight() == 0)
                    continue;

                // Culling optimization
                if (sy + sc.getHeight() < settingsY || sy > settingsY + visibleH) {
                    sy += sc.getHeight();
                    continue;
                }

                sc.render(ctx, sx, sy, sw, mouseX, mouseY);
                sy += sc.getHeight();
            }

            RenderUtil.endScissor(ctx);
            
            // Draw scrollbar if needed
            if (totalSettingsH > MAX_SETTINGS_HEIGHT) {
                drawSettingsScrollbar(ctx, x, settingsY, width, visibleH, totalSettingsH);
            }
        }
        
        // Ensure clean render state at end
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }

    // ---------------------------------------------------------------
    // Mouse interaction
    // ---------------------------------------------------------------

    public boolean mouseClicked(double mouseX, double mouseY, int button,
            int x, int y, int width) {
        // Header click
        if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + HEIGHT) {
            if (button == 0) {
                module.toggle();
                return true;
            }
            if (button == 1) {
                if (module instanceof com.absolute.client.module.impl.client.HudEditorModule) {
                    module.enable();
                    return true;
                }
                // Shortcuts
                if (module instanceof com.absolute.client.module.impl.client.MusicPlayerModule) {
                    net.minecraft.client.MinecraftClient.getInstance()
                            .setScreen(new com.absolute.client.ui.MusicPlayerScreen());
                    return true;
                }
                if (module instanceof com.absolute.client.module.impl.client.TerminalModule) {
                    module.enable();
                    net.minecraft.client.MinecraftClient.getInstance()
                            .setScreen(new com.absolute.client.ui.terminal.TerminalScreen());
                    return true;
                }
                if (!settingComponents.isEmpty()) {
                    expanded = !expanded;
                    if (!expanded) {
                        scrollY = 0; // Reset scroll when closing settings
                    }
                    return true;
                }
            }
            if (button == 2) {
                binding = !binding;
                return true;
            }
        }

        // Settings area click
        if (expanded && expandAnimation > 0.5f) {
            int settingsY = y + HEIGHT;
            int totalSettingsH = getSettingsHeight();
            int visibleH = (int) (Math.min(totalSettingsH, MAX_SETTINGS_HEIGHT) * expandAnimation);

            // Check if click is inside the visible settings area
            if (mouseX >= x && mouseX <= x + width && mouseY >= settingsY && mouseY <= settingsY + visibleH) {
                int sy = settingsY + 2 + (int) scrollY;
                int sx = x + SETTING_INDENT;
                int sw = width - SETTING_INDENT * 2;

                for (SettingComponent sc : settingComponents) {
                    if (sc.getHeight() == 0)
                        continue;
                    if (sc.mouseClicked(mouseX, mouseY, button, sx, sy, sw))
                        return true;
                    sy += sc.getHeight();
                }
            }
        }
        return false;
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double amount, int x, int y, int width) {
        if (expanded && expandAnimation > 0.9f) {
            int settingsY = y + HEIGHT;
            int totalSettingsH = getSettingsHeight();
            int visibleH = (int) (Math.min(totalSettingsH, MAX_SETTINGS_HEIGHT) * expandAnimation);
            
            // Check if mouse is over settings area
            if (mouseX >= x && mouseX <= x + width 
                    && mouseY >= settingsY && mouseY <= settingsY + visibleH) {
                int settingsH = getSettingsHeight();
                if (settingsH > MAX_SETTINGS_HEIGHT) {
                    // Smooth scroll with better speed
                    scrollY += amount * 15; // Increased from 10 to 15
                    // Clamp
                    int maxScroll = MAX_SETTINGS_HEIGHT - settingsH - 4; // neg value
                    if (scrollY > 0)
                        scrollY = 0;
                    if (scrollY < maxScroll)
                        scrollY = maxScroll;
                    return true;
                }
            }
        }
        return false;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (binding) {
            if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_DELETE
                    || keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_BACKSPACE) {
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
            if (sc.isDragging())
                return true;
        }
        return false;
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------
    
    private void drawSettingsScrollbar(DrawContext ctx, int x, int settingsY, int width, int visibleH, int totalH) {
        if (totalH <= MAX_SETTINGS_HEIGHT) return;
        
        // Scrollbar dimensions - slightly wider for better visibility
        int scrollbarWidth = 3;
        int scrollbarX = x + width - scrollbarWidth - 3;
        
        // Calculate scrollbar height and position
        float scrollRatio = (float) MAX_SETTINGS_HEIGHT / totalH;
        int scrollbarHeight = Math.max(15, (int)(visibleH * scrollRatio));
        
        // Calculate scroll progress (scrollY is negative when scrolled down)
        float maxScroll = Math.abs(MAX_SETTINGS_HEIGHT - totalH - 4);
        float scrollProgress = maxScroll > 0 ? Math.abs(scrollY) / maxScroll : 0;
        int scrollbarY = settingsY + (int)((visibleH - scrollbarHeight) * scrollProgress);
        
        // Draw scrollbar track (subtle background)
        RenderUtil.drawRoundedRect(ctx, scrollbarX, settingsY, scrollbarWidth, visibleH, 1, 0x22FFFFFF);
        
        // Draw scrollbar thumb with better visibility
        RenderUtil.drawRoundedRect(ctx, scrollbarX, scrollbarY, scrollbarWidth, scrollbarHeight, 1, 0xBBFFFFFF);
        
        // Add inner highlight for depth
        RenderUtil.drawRoundedRect(ctx, scrollbarX + 1, scrollbarY + 1, scrollbarWidth - 2, Math.max(1, scrollbarHeight - 2), 1, 0x44FFFFFF);
    }

    private static int lerpColor(int c1, int c2, float t) {
        int a1 = (c1 >> 24) & 0xFF, r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >> 24) & 0xFF, r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        int a = (int) (a1 + (a2 - a1) * t), r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t), b = (int) (b1 + (b2 - b1) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
    
    private static int brightenColor(int color, float factor) {
        int a = (color >> 24) & 0xFF;
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        
        r = Math.min(255, (int)(r * factor));
        g = Math.min(255, (int)(g * factor));
        b = Math.min(255, (int)(b * factor));
        
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
