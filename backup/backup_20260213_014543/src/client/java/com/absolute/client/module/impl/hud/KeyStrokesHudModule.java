package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.glfw.GLFW;

public class KeyStrokesHudModule extends Module {
    private final ColorSetting pressedColor;
    private final ColorSetting releasedColor;
    private final BooleanSetting showMouse;
    private int x = 100;
    private int y = 100;

    public KeyStrokesHudModule() {
        super("KeyStrokes", "Shows key presses", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);

        this.pressedColor = new ColorSetting("Pressed Color", 0xFF00FF00);
        this.releasedColor = new ColorSetting("Released Color", 0xFF333333);
        this.showMouse = new BooleanSetting("Show Mouse", true);

        addSetting(pressedColor);
        addSetting(releasedColor);
        addSetting(showMouse);
    }

    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled())
            return;

        int keySize = 30;
        int spacing = 3;

        // W key (top center)
        drawKey(context, x + keySize + spacing, y, keySize, "W", mc.options.forwardKey);

        // A key (middle left)
        drawKey(context, x, y + keySize + spacing, keySize, "A", mc.options.leftKey);

        // S key (middle center)
        drawKey(context, x + keySize + spacing, y + keySize + spacing, keySize, "S", mc.options.backKey);

        // D key (middle right)
        drawKey(context, x + (keySize + spacing) * 2, y + keySize + spacing, keySize, "D", mc.options.rightKey);

        // Space (bottom, wide)
        drawKey(context, x, y + (keySize + spacing) * 2, keySize * 3 + spacing * 2, "Space", mc.options.jumpKey);

        if (showMouse.getValue()) {
            // LMB/RMB
            int mouseW = (keySize * 3 + spacing * 2 - spacing) / 2;
            drawKey(context, x, y + (keySize + spacing) * 3, mouseW, "LMB", mc.options.attackKey);
            drawKey(context, x + mouseW + spacing, y + (keySize + spacing) * 3, mouseW, "RMB", mc.options.useKey);
        }
    }

    private void drawKey(DrawContext context, int x, int y, int width, String label, KeyBinding key) {
        boolean pressed = key.isPressed();
        int accent = com.absolute.client.ui.ThemeManager.getCurrentThemeColor();
        int bgColor = pressed ? (accent & 0x00FFFFFF) | 0xAA000000 : 0x88000000;
        int textColor = pressed ? accent : 0xFFFFFFFF;

        // Background
        com.absolute.client.util.RenderUtil.drawRoundedRect(context, x, y, width, 30, 6, bgColor);

        // Border / Accent line on bottom if pressed
        if (pressed) {
            com.absolute.client.util.RenderUtil.drawRoundedRect(context, x, y + 28, width, 2, 1, accent);
        } else {
            com.absolute.client.util.RenderUtil.drawRoundedRectOutline(context, x, y, width, 30, 6, 1, 0x44FFFFFF);
        }

        // Text
        int textX = x + (width - mc.textRenderer.getWidth(label)) / 2;
        int textY = y + (30 - mc.textRenderer.fontHeight) / 2;
        context.drawText(mc.textRenderer, label, textX, textY, textColor, false);
    }

    public int getWidth() {
        int keySize = 30;
        int spacing = 3;
        return keySize * 3 + spacing * 2;
    }

    public int getHeight() {
        int keySize = 30;
        int spacing = 3;
        return showMouse.getValue() ? (keySize + spacing) * 4 : (keySize + spacing) * 3;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getDefaultX() {
        return 100;
    }

    public int getDefaultY() {
        return 100;
    }
}
