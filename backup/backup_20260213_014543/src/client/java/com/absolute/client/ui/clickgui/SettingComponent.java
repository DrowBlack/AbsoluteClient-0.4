package com.absolute.client.ui.clickgui;

import com.absolute.client.AbsoluteClient;
import com.absolute.client.settings.*;
import com.absolute.client.util.AnimationUtil;
import com.absolute.client.util.FontRenderer;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;

/**
 * Renders an individual Setting within a module's expanded panel.
 * Handles BooleanSetting, NumberSetting, and ModeSetting.
 */
public class SettingComponent {

    private static final int HEIGHT = 14;
    private static final int SLIDER_HEIGHT = 12;
    private static final int PADDING = 4;

    // Colours
    private static final int COLOR_BG = 0xFF1A1A2E;
    private static final int COLOR_BG_HOVER = 0xFF222240;
    private static final int COLOR_ACCENT = 0xFF6C63FF;
    private static final int COLOR_ACCENT_DIM = 0xFF4A4480;
    private static final int COLOR_TEXT = 0xFFE0E0E0;
    private static final int COLOR_TEXT_DIM = 0xFF888888;
    private static final int COLOR_TOGGLE_ON = 0xFF6C63FF;
    private static final int COLOR_TOGGLE_OFF = 0xFF3A3A50;
    private static final int COLOR_SLIDER_BG = 0xFF2A2A40;
    private static final int COLOR_SLIDER_FILL = 0xFF6C63FF;

    private final Setting<?> setting;
    private float hoverAnimation = 0f;
    private boolean draggingSlider = false;

    public SettingComponent(Setting<?> setting) {
        this.setting = setting;
    }

    public Setting<?> getSetting() {
        return setting;
    }

    /**
     * @return the total height this component requires.
     */
    public int getHeight() {
        if (!setting.isVisible())
            return 0;
        if (setting instanceof NumberSetting)
            return HEIGHT + SLIDER_HEIGHT + 2;
        if (setting instanceof ColorSetting) {
            return ((ColorSetting) setting).isOpen() ? HEIGHT + 80 : HEIGHT; // Increased height
        }
        return HEIGHT;
    }

    // ---------------------------------------------------------------
    // Render
    // ---------------------------------------------------------------

    public void render(DrawContext ctx, int x, int y, int width, int mouseX, int mouseY) {
        if (!setting.isVisible())
            return;

        FontRenderer fr = AbsoluteClient.fontRenderer;
        boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + getHeight();
        hoverAnimation = AnimationUtil.animate(hovered ? 1f : 0f, hoverAnimation, 10f);

        int bgColor = lerpColor(COLOR_BG, COLOR_BG_HOVER, hoverAnimation);
        RenderUtil.drawRoundedRect(ctx, x, y, width, getHeight(), 3, bgColor);

        if (setting instanceof BooleanSetting) {
            renderBoolean(ctx, fr, (BooleanSetting) setting, x, y, width);
        } else if (setting instanceof NumberSetting) {
            renderNumber(ctx, fr, (NumberSetting) setting, x, y, width, mouseX);
        } else if (setting instanceof ModeSetting) {
            renderMode(ctx, fr, (ModeSetting) setting, x, y, width);
        } else if (setting instanceof ColorSetting) {
            renderColor(ctx, fr, (ColorSetting) setting, x, y, width, mouseX, mouseY);
        } else {
            // Generic fallback: just show name and value, trimmed to fit
            String nameVal = setting.getName() + ": " + setting.getValue();
            int maxGenericW = width - PADDING * 2;
            if (fr != null) {
                String trimmed = fr.trimToWidth(nameVal, Math.max(10, maxGenericW));
                fr.drawString(ctx, trimmed, x + PADDING, y + 2, COLOR_TEXT);
            } else {
                net.minecraft.client.font.TextRenderer tr = net.minecraft.client.MinecraftClient
                        .getInstance().textRenderer;
                String trimmed = tr.trimToWidth(nameVal, Math.max(10, maxGenericW));
                ctx.drawText(tr, trimmed, x + PADDING, y + 4, COLOR_TEXT, false);
            }
        }
    }

    // ---------------------------------------------------------------
    // Boolean toggle
    // ---------------------------------------------------------------

    private void renderBoolean(DrawContext ctx, FontRenderer fr, BooleanSetting bs,
            int x, int y, int width) {
        // Toggle pill on the right
        int pillW = 20, pillH = 10;
        int px = x + width - pillW - PADDING;
        int py = y + (HEIGHT - pillH) / 2;

        // Trim name so it doesn't overlap the toggle pill
        int maxNameW = width - PADDING * 2 - pillW - 4;
        if (fr != null) {
            String trimmed = fr.trimToWidth(bs.getName(), Math.max(10, maxNameW));
            fr.drawString(ctx, trimmed, x + PADDING, y + 2, COLOR_TEXT);
        } else {
            net.minecraft.client.font.TextRenderer tr = net.minecraft.client.MinecraftClient.getInstance().textRenderer;
            String trimmed = tr.trimToWidth(bs.getName(), Math.max(10, maxNameW));
            ctx.drawText(tr, trimmed, x + PADDING, y + 4, COLOR_TEXT, false);
        }

        int pillColor = bs.getValue() ? COLOR_TOGGLE_ON : COLOR_TOGGLE_OFF;
        RenderUtil.drawRoundedRect(ctx, px, py, pillW, pillH, pillH / 2, pillColor);

        // Knob
        int knobSize = pillH - 2;
        int knobX = bs.getValue() ? px + pillW - knobSize - 1 : px + 1;
        RenderUtil.drawRoundedRect(ctx, knobX, py + 1, knobSize, knobSize,
                knobSize / 2, 0xFFFFFFFF);
    }

    // ---------------------------------------------------------------
    // Number slider
    // ---------------------------------------------------------------

    private void renderNumber(DrawContext ctx, FontRenderer fr, NumberSetting ns,
            int x, int y, int width, int mouseX) {
        double ratio = (ns.getValue() - ns.getMin()) / (ns.getMax() - ns.getMin());
        String valStr = String.format("%.2f", ns.getValue());

        if (fr != null) {
            // Calculate value width first, then trim name to remaining space
            float valW = fr.getWidth(valStr);
            int maxNameW = width - PADDING * 2 - (int) valW - 4;
            String trimmedName = fr.trimToWidth(ns.getName(), Math.max(10, maxNameW));
            fr.drawString(ctx, trimmedName, x + PADDING, y + 1, COLOR_TEXT);
            fr.drawString(ctx, valStr, x + width - valW - PADDING, y + 1, COLOR_ACCENT);
        } else {
            net.minecraft.client.font.TextRenderer tr = net.minecraft.client.MinecraftClient.getInstance().textRenderer;
            int valW = tr.getWidth(valStr);
            int maxNameW = width - PADDING * 2 - valW - 4;
            String trimmedName = tr.trimToWidth(ns.getName(), Math.max(10, maxNameW));
            ctx.drawText(tr, trimmedName, x + PADDING, y + 4, COLOR_TEXT, false);
            ctx.drawText(tr, valStr, x + width - valW - PADDING, y + 4, COLOR_ACCENT, false);
        }

        // Slider bar
        int sx = x + PADDING;
        int sy = y + HEIGHT;
        int sw = width - PADDING * 2;
        int sh = 6;

        RenderUtil.drawRoundedRect(ctx, sx, sy, sw, sh, 3, COLOR_SLIDER_BG);
        int fillW = Math.max(3, (int) (sw * ratio));
        RenderUtil.drawRoundedRect(ctx, sx, sy, fillW, sh, 3, COLOR_SLIDER_FILL);

        // Knob
        int knobX = sx + fillW - 3;
        RenderUtil.drawRoundedRect(ctx, knobX, sy - 1, 6, sh + 2, 3, 0xFFFFFFFF);

        // Handle dragging
        if (draggingSlider) {
            double newRatio = Math.max(0, Math.min(1, (double) (mouseX - sx) / sw));
            double raw = ns.getMin() + (ns.getMax() - ns.getMin()) * newRatio;

            double inc = ns.getIncrement();
            if (inc > 0)
                raw = Math.round(raw / inc) * inc;
            raw = Math.max(ns.getMin(), Math.min(ns.getMax(), raw));
            ns.setValue(raw);
        }
    }

    // ---------------------------------------------------------------
    // Mode selector
    // ---------------------------------------------------------------

    private void renderMode(DrawContext ctx, FontRenderer fr, ModeSetting ms,
            int x, int y, int width) {
        String mode = ms.getValue();
        if (fr != null) {
            // Calculate mode value width, then trim name to remaining space
            float modeW = fr.getWidth(mode);
            int maxNameW = width - PADDING * 2 - (int) modeW - 4;
            String trimmedName = fr.trimToWidth(ms.getName(), Math.max(10, maxNameW));
            fr.drawString(ctx, trimmedName, x + PADDING, y + 2, COLOR_TEXT);
            fr.drawString(ctx, mode, x + width - modeW - PADDING, y + 2, COLOR_ACCENT);
        } else {
            net.minecraft.client.font.TextRenderer tr = net.minecraft.client.MinecraftClient.getInstance().textRenderer;
            int modeW = tr.getWidth(mode);
            int maxNameW = width - PADDING * 2 - modeW - 4;
            String trimmedName = tr.trimToWidth(ms.getName(), Math.max(10, maxNameW));
            ctx.drawText(tr, trimmedName, x + PADDING, y + 4, COLOR_TEXT, false);
            ctx.drawText(tr, mode, x + width - modeW - PADDING, y + 4, COLOR_ACCENT, false);
        }
    }

    // ---------------------------------------------------------------
    // Color Picker
    // ---------------------------------------------------------------

    private void renderColor(DrawContext ctx, FontRenderer fr, ColorSetting cs,
            int x, int y, int width, int mouseX, int mouseY) {
        // Trim name so it doesn't overlap the color preview box
        int previewSize = 10;
        int maxNameW = width - PADDING * 2 - previewSize - 4;
        if (fr != null) {
            String trimmed = fr.trimToWidth(cs.getName(), Math.max(10, maxNameW));
            fr.drawString(ctx, trimmed, x + PADDING, y + 2, COLOR_TEXT);
        } else {
            net.minecraft.client.font.TextRenderer tr = net.minecraft.client.MinecraftClient.getInstance().textRenderer;
            String trimmed = tr.trimToWidth(cs.getName(), Math.max(10, maxNameW));
            ctx.drawText(tr, trimmed, x + PADDING, y + 4, COLOR_TEXT, false);
        }

        int previewX = x + width - previewSize - PADDING;
        int previewY = y + (HEIGHT - previewSize) / 2;

        // Preview box
        RenderUtil.drawRoundedRect(ctx, previewX, previewY, previewSize, previewSize, 2, cs.getRGB());

        // If expanded, render picker
        if (cs.isOpen()) {
            int pickerX = x; // Full width of setting component area
            int pickerY = y + HEIGHT;
            int pickerW = width;
            int pickerH = 80;

            // Background for picker area
            RenderUtil.drawRoundedRect(ctx, pickerX, pickerY, pickerW, pickerH - 2, 3, COLOR_BG_HOVER);

            int padding = 4;
            int hueW = 12;
            int svH = pickerH - (padding * 2) - 2;
            int svW = pickerW - (padding * 3) - hueW; // Dynamic width

            int svX = pickerX + padding;
            int svY = pickerY + padding;

            // Saturation/Value box
            drawSVBox(ctx, svX, svY, svW, svH, cs);

            // Hue Slider
            int hueX = svX + svW + padding;
            int hueY = svY;
            drawHueSlider(ctx, hueX, hueY, hueW, svH, cs);

            // Interactions handled in mouseClicked/mouseDragged
            if (draggingColorSV) {
                updateSV(mouseX, mouseY, svX, svY, svW, svH, cs);
            }
            if (draggingColorHue) {
                updateHue(mouseX, mouseY, hueX, hueY, svH, cs);
            }
        }
    }

    private void drawSVBox(DrawContext ctx, int x, int y, int w, int h, ColorSetting cs) {
        // 1. Fill with pure Hue color
        float[] hsv = new float[3];
        java.awt.Color.RGBtoHSB((cs.getRGB() >> 16) & 0xFF, (cs.getRGB() >> 8) & 0xFF, cs.getRGB() & 0xFF, hsv);
        int hueColor = java.awt.Color.HSBtoRGB(hsv[0], 1.0f, 1.0f);
        ctx.fill(x, y, x + w, y + h, hueColor | 0xFF000000);

        // 2. Horizontal gradient: White -> Transparent
        RenderUtil.drawHorizontalGradientRoundedRect(ctx, x, y, w, h, 0, 0xFFFFFFFF, 0x00FFFFFF);

        // 3. Vertical gradient: Transparent -> Black
        ctx.fillGradient(x, y, x + w, y + h, 0x00000000, 0xFF000000);

        // 4. Cursor
        int cx = x + (int) (hsv[1] * w);
        int cy = y + (int) ((1 - hsv[2]) * h);
        RenderUtil.drawBorder(ctx, cx - 2, cy - 2, 4, 4, 0xFF000000);
        RenderUtil.drawBorder(ctx, cx - 1, cy - 1, 2, 2, 0xFFFFFFFF);
    }

    private void drawHueSlider(DrawContext ctx, int x, int y, int w, int h, ColorSetting cs) {
        // Rainbow vertical gradient?
        // ctx.fillGradient only supports 2 colors.
        // We can draw segments.
        for (int i = 0; i < h; i++) {
            float hue = (float) i / h;
            int color = java.awt.Color.HSBtoRGB(hue, 1f, 1f);
            ctx.fill(x, y + i, x + w, y + i + 1, color | 0xFF000000);
        }

        float[] hsv = new float[3];
        java.awt.Color.RGBtoHSB((cs.getRGB() >> 16) & 0xFF, (cs.getRGB() >> 8) & 0xFF, cs.getRGB() & 0xFF, hsv);
        int cy = y + (int) (hsv[0] * h);
        ctx.fill(x, cy - 1, x + w, cy + 1, 0xFFFFFFFF);
    }

    private void updateSV(int mouseX, int mouseY, int x, int y, int w, int h, ColorSetting cs) {
        float s = Math.max(0, Math.min(1, (float) (mouseX - x) / w));
        float v = Math.max(0, Math.min(1, 1 - (float) (mouseY - y) / h));

        float[] hsv = new float[3];
        java.awt.Color.RGBtoHSB((cs.getRGB() >> 16) & 0xFF, (cs.getRGB() >> 8) & 0xFF, cs.getRGB() & 0xFF, hsv);

        int newColor = java.awt.Color.HSBtoRGB(hsv[0], s, v);
        cs.setColor(newColor);
    }

    private void updateHue(int mouseX, int mouseY, int x, int y, int h, ColorSetting cs) {
        float hue = Math.max(0, Math.min(1, (float) (mouseY - y) / h));
        float[] hsv = new float[3];
        java.awt.Color.RGBtoHSB((cs.getRGB() >> 16) & 0xFF, (cs.getRGB() >> 8) & 0xFF, cs.getRGB() & 0xFF, hsv);

        int newColor = java.awt.Color.HSBtoRGB(hue, hsv[1], hsv[2]);
        cs.setColor(newColor);
    }

    // ---------------------------------------------------------------
    // Mouse interaction
    // ---------------------------------------------------------------

    private boolean draggingColorSV = false;
    private boolean draggingColorHue = false;

    public boolean mouseClicked(double mouseX, double mouseY, int button,
            int x, int y, int width) {
        if (!setting.isVisible())
            return false;

        // Check main area interaction
        boolean inHeader = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + HEIGHT;

        if (setting instanceof ColorSetting) {
            ColorSetting cs = (ColorSetting) setting;
            if (inHeader && button == 1) { // Right click to expand/collapse
                cs.setOpen(!cs.isOpen());
                return true;
            }

            if (cs.isOpen()) {
                int pickerX = x + PADDING;
                int pickerY = y + HEIGHT; // Offset!
                int svSize = 40;
                int svX = pickerX + 4;
                int svY = pickerY + 4;

                if (mouseX >= svX && mouseX <= svX + svSize && mouseY >= svY && mouseY <= svY + svSize && button == 0) {
                    draggingColorSV = true;
                    return true;
                }

                int hueX = svX + svSize + 4;
                int hueY = svY;
                int hueW = 10;
                int hueH = svSize; // Same as SV box height

                if (mouseX >= hueX && mouseX <= hueX + hueW && mouseY >= hueY && mouseY <= hueY + hueH && button == 0) {
                    draggingColorHue = true;
                    return true;
                }
            }
        }

        if (mouseX < x || mouseX > x + width || mouseY < y || mouseY > y + getHeight())
            return false;

        if (setting instanceof BooleanSetting && button == 0) {
            ((BooleanSetting) setting).toggle();
            return true;
        }
        if (setting instanceof ModeSetting && button == 0) {
            ((ModeSetting) setting).cycle();
            return true;
        }
        if (setting instanceof NumberSetting && button == 0) {
            int sx = x + PADDING;
            int sy = y + HEIGHT;
            int sw = width - PADDING * 2;
            if (mouseY >= sy - 2 && mouseY <= sy + 10) {
                draggingSlider = true;
                return true;
            }
        }
        return false;
    }

    public void mouseReleased() {
        draggingSlider = false;
        draggingColorSV = false;
        draggingColorHue = false;
    }

    public boolean isDragging() {
        return draggingSlider || draggingColorSV || draggingColorHue;
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private static int lerpColor(int c1, int c2, float t) {
        int a1 = (c1 >> 24) & 0xFF, r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >> 24) & 0xFF, r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        int a = (int) (a1 + (a2 - a1) * t), r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t), b = (int) (b1 + (b2 - b1) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
