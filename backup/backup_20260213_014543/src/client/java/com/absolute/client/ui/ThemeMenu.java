package com.absolute.client.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.util.List;

public class ThemeMenu {
    private final List<String> themes;
    private int x, y;
    private int width = 200;
    private int itemHeight = 20;
    private float animationProgress = 0f;
    private long lastTime = 0;
    private boolean visible = false;

    public ThemeMenu() {
        this.themes = ThemeManager.getThemeNames();
    }

    public void open(int x, int y) {
        // Adjust position to keep menu on screen
        MinecraftClient mc = MinecraftClient.getInstance();
        if (x + width > mc.getWindow().getWidth()) {
            x = mc.getWindow().getWidth() - width - 10;
        }
        if (x < 0)
            x = 10;

        this.x = x;
        this.y = y;
        this.visible = true;
        this.animationProgress = 0f;
        this.lastTime = System.currentTimeMillis();
    }

    public void close() {
        this.visible = false;
    }

    public boolean isVisible() {
        return visible;
    }

    public void render(DrawContext context, int mouseX, int mouseY) {
        if (!visible)
            return;

        long time = System.currentTimeMillis();
        if (lastTime == 0)
            lastTime = time;
        long diff = time - lastTime;
        lastTime = time;

        float speed = 0.01f * diff;
        animationProgress = Math.min(1.0f, animationProgress + speed);

        int totalHeight = (int) (themes.size() * itemHeight * animationProgress);

        // Background
        context.fill(x, y, x + width, y + totalHeight, 0xCC1a1a1a);

        // Border
        int borderColor = ThemeManager.getCurrentThemeColor();
        context.fill(x, y, x + width, y + 1, borderColor);
        context.fill(x, y + totalHeight - 1, x + width, y + totalHeight, borderColor);
        context.fill(x, y, x + 1, y + totalHeight, borderColor);
        context.fill(x + width - 1, y, x + width, y + totalHeight, borderColor);

        // Items with animation
        MinecraftClient mc = MinecraftClient.getInstance();
        for (int i = 0; i < themes.size(); i++) {
            String themeName = themes.get(i);
            int itemY = y + (i * itemHeight);

            // Calculate animation offset - items slide down
            float itemProgress = Math.max(0, animationProgress - (i * 0.08f));
            if (itemProgress <= 0)
                continue;

            int displayY = (int) (itemY - (itemHeight * (1 - itemProgress)));

            // Hover effect
            boolean hovered = mouseX >= x && mouseX <= x + width &&
                    mouseY >= displayY && mouseY <= displayY + itemHeight;

            if (hovered) {
                context.fill(x + 1, displayY, x + width - 1, displayY + itemHeight, 0x44FFFFFF);
            }

            // Theme color indicator
            Theme theme = ThemeManager.getTheme(themeName);
            int themeColor = theme != null ? (theme.isAnimated() ? theme.getAnimatedColor() : theme.getPrimaryColor())
                    : 0xFFFFFFFF;
            context.fill(x + 3, displayY + 4, x + 8, displayY + 16, themeColor);

            // Theme name
            context.drawText(mc.textRenderer, themeName, x + 12, displayY + 6, 0xFFFFFFFF, false);
        }
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!visible)
            return false;

        int totalHeight = (int) (themes.size() * itemHeight * animationProgress);

        if (mouseX < x || mouseX > x + width || mouseY < y || mouseY > y + totalHeight) {
            close();
            return false;
        }

        for (int i = 0; i < themes.size(); i++) {
            String themeName = themes.get(i);
            int itemY = y + (i * itemHeight);

            float itemProgress = Math.max(0, animationProgress - (i * 0.1f));
            if (itemProgress <= 0)
                continue;

            int displayY = (int) (itemY + (itemHeight * (1 - itemProgress)));

            if (mouseX >= x && mouseX <= x + width && mouseY >= displayY && mouseY <= displayY + itemHeight) {
                if (themeName.equals("Client Color")) {
                    // This is special: it uses the custom color set in ThemeManager
                    // We might want to open a color picker here?
                    // Or just apply the current 'Custom' theme mode?
                    ThemeManager.applyTheme("Client Color");
                } else {
                    ThemeManager.applyTheme(themeName);
                }
                close();
                return true;
            }
        }

        return false;
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        return false;
    }
}
