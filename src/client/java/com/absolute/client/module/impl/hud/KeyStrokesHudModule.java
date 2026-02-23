package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.glfw.GLFW;
import java.awt.Color;

public class KeyStrokesHudModule extends Module {
    private final ColorSetting bgColor = new ColorSetting("Background Color", new Color(10, 10, 10, 76).getRGB());
    private final NumberSetting bgAlpha = new NumberSetting("Transparency", 76, 0, 255, 1);
    private final ColorSetting pressedColor;
    private final ColorSetting releasedColor;
    private final ColorSetting backgroundColor;
    private final ColorSetting textColor;
    private final BooleanSetting showSpace;
    private final BooleanSetting showMouse;
    private final ModeSetting displayMode;
    private final NumberSetting panelScale;
    
    private int x = 10;
    private int y = 150;
    
    public KeyStrokesHudModule() {
        super("KeyStrokes", "Shows key presses", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.pressedColor = new ColorSetting("Pressed Color", 0xFF8B7FFF);
        this.releasedColor = new ColorSetting("Released Color", 0x2D1A1A2E);
        this.backgroundColor = new ColorSetting("Background", 0x2D1A1A2E);
        this.textColor = new ColorSetting("Text Color", 0xFFE0E0E0);
        this.showSpace = new BooleanSetting("Show Space", true);
        this.showMouse = new BooleanSetting("Show Mouse", true);
        this.displayMode = new ModeSetting("Display Mode", "Glass", 
            "Glass", "Modern", "Minimal");
        this.panelScale = new NumberSetting("Panel Scale", 1.0, 0.5, 2.0, 0.1);
        
        addSetting(bgColor);
        addSetting(bgAlpha);
        addSetting(displayMode);
        addSetting(panelScale);
        addSetting(showSpace);
        addSetting(showMouse);
        addSetting(pressedColor);
        addSetting(releasedColor);
        addSetting(backgroundColor);
        addSetting(textColor);
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
        switch (displayMode.getValue()) {
            case "Glass":
                renderGlass(context);
                break;
            case "Modern":
                renderModern(context);
                break;
            case "Minimal":
                renderMinimal(context);
                break;
        }
    }
    
    private void renderGlass(DrawContext context) {
        float scale = panelScale.getValue().floatValue();
        int keySize = (int)(35 * scale);
        int gap = (int)(3 * scale);
        int radius = 8;
        
        KeyBinding forward = mc.options.forwardKey;
        KeyBinding back = mc.options.backKey;
        KeyBinding left = mc.options.leftKey;
        KeyBinding right = mc.options.rightKey;
        KeyBinding jump = mc.options.jumpKey;
        
        // W key (top center)
        drawGlassKey(context, x + keySize + gap, y, keySize, keySize, "W", forward.isPressed(), radius);
        
        // A S D keys (middle row)
        drawGlassKey(context, x, y + keySize + gap, keySize, keySize, "A", left.isPressed(), radius);
        drawGlassKey(context, x + keySize + gap, y + keySize + gap, keySize, keySize, "S", back.isPressed(), radius);
        drawGlassKey(context, x + (keySize + gap) * 2, y + keySize + gap, keySize, keySize, "D", right.isPressed(), radius);
        
        // Space bar (bottom, full width)
        if (showSpace.getValue()) {
            int spaceWidth = keySize * 3 + gap * 2;
            drawGlassKey(context, x, y + (keySize + gap) * 2, spaceWidth, keySize, "SPACE", jump.isPressed(), radius);
        }
        
        // Mouse buttons (below space)
        if (showMouse.getValue()) {
            int mouseY = showSpace.getValue() ? y + (keySize + gap) * 3 : y + (keySize + gap) * 2;
            boolean leftClick = mc.options.attackKey.isPressed();
            boolean rightClick = mc.options.useKey.isPressed();
            
            int mouseWidth = (keySize * 3 + gap * 2) / 2 - gap / 2;
            drawGlassKey(context, x, mouseY, mouseWidth, keySize, "LMB", leftClick, radius);
            drawGlassKey(context, x + mouseWidth + gap, mouseY, mouseWidth, keySize, "RMB", rightClick, radius);
        }
    }
    
    private void renderModern(DrawContext context) {
        float scale = panelScale.getValue().floatValue();
        int keySize = (int)(40 * scale);
        int gap = (int)(4 * scale);
        int radius = 10;
        
        KeyBinding forward = mc.options.forwardKey;
        KeyBinding back = mc.options.backKey;
        KeyBinding left = mc.options.leftKey;
        KeyBinding right = mc.options.rightKey;
        KeyBinding jump = mc.options.jumpKey;
        
        // W key
        drawModernKey(context, x + keySize + gap, y, keySize, keySize, "W", forward.isPressed(), radius);
        
        // A S D keys
        drawModernKey(context, x, y + keySize + gap, keySize, keySize, "A", left.isPressed(), radius);
        drawModernKey(context, x + keySize + gap, y + keySize + gap, keySize, keySize, "S", back.isPressed(), radius);
        drawModernKey(context, x + (keySize + gap) * 2, y + keySize + gap, keySize, keySize, "D", right.isPressed(), radius);
        
        // Space bar
        if (showSpace.getValue()) {
            int spaceWidth = keySize * 3 + gap * 2;
            drawModernKey(context, x, y + (keySize + gap) * 2, spaceWidth, keySize, "SPACE", jump.isPressed(), radius);
        }
        
        // Mouse buttons
        if (showMouse.getValue()) {
            int mouseY = showSpace.getValue() ? y + (keySize + gap) * 3 : y + (keySize + gap) * 2;
            boolean leftClick = mc.options.attackKey.isPressed();
            boolean rightClick = mc.options.useKey.isPressed();
            
            int mouseWidth = (keySize * 3 + gap * 2) / 2 - gap / 2;
            drawModernKey(context, x, mouseY, mouseWidth, keySize, "LMB", leftClick, radius);
            drawModernKey(context, x + mouseWidth + gap, mouseY, mouseWidth, keySize, "RMB", rightClick, radius);
        }
    }
    
    private void renderMinimal(DrawContext context) {
        float scale = panelScale.getValue().floatValue();
        int textY = y;
        
        KeyBinding forward = mc.options.forwardKey;
        KeyBinding back = mc.options.backKey;
        KeyBinding left = mc.options.leftKey;
        KeyBinding right = mc.options.rightKey;
        
        String text = "";
        if (forward.isPressed()) text += "W ";
        if (left.isPressed()) text += "A ";
        if (back.isPressed()) text += "S ";
        if (right.isPressed()) text += "D ";
        
        if (!text.isEmpty()) {
            int color = pressedColor.getRGB();
            context.drawText(mc.textRenderer, text.trim(), x, textY, color, true);
        }
    }
    
    private void drawGlassKey(DrawContext context, int x, int y, int width, int height, String text, boolean pressed, int radius) {
        // Glass panel background
        int colorInt = pressed ? pressedColor.getRGB() : bgColor.getRGB();
        int alphaValue = (int)bgAlpha.getValue().doubleValue();
        Color base = new Color(colorInt);
        Color finalColor = new Color(base.getRed(), base.getGreen(), base.getBlue(), alphaValue);
        
        try {
            com.absolute.client.util.glass.GlassRenderUtil.drawGlassRect(
                context, x, y, width, height, radius, 
                finalColor, 8.0f, 1.0f
            );
        } catch (Exception e) {
            RenderUtil2.drawRoundedRect(context, x, y, width, height, radius, finalColor.getRGB());
        }
        
        // Text
        int textWidth = mc.textRenderer.getWidth(text);
        int textX = x + (width - textWidth) / 2;
        int textY = y + (height - mc.textRenderer.fontHeight) / 2;
        context.drawText(mc.textRenderer, text, textX, textY, textColor.getRGB(), false);
    }
    
    private void drawModernKey(DrawContext context, int x, int y, int width, int height, String text, boolean pressed, int radius) {
        int bgColorInt = pressed ? pressedColor.getRGB() : backgroundColor.getRGB();
        
        // Solid background with glow effect
        RenderUtil2.drawRoundedRect(context, x, y, width, height, radius, bgColorInt);
        
        // Glow when pressed
        if (pressed) {
            int glowColor = (pressedColor.getRGB() & 0x00FFFFFF) | 0x40000000;
            RenderUtil2.drawRoundedRect(context, x - 2, y - 2, width + 4, height + 4, radius + 2, glowColor);
            RenderUtil2.drawRoundedRect(context, x, y, width, height, radius, bgColorInt);
        }
        
        // Border
        int borderColor = pressed ? (pressedColor.getRGB() & 0x00FFFFFF) | 0xAA000000 : 0x44FFFFFF;
        RenderUtil2.drawRoundedRectOutline(context, x, y, width, height, radius, 2, borderColor);
        
        // Text
        int textWidth = mc.textRenderer.getWidth(text);
        int textX = x + (width - textWidth) / 2;
        int textY = y + (height - mc.textRenderer.fontHeight) / 2;
        int textColorInt = pressed ? 0xFFFFFFFF : textColor.getRGB();
        context.drawText(mc.textRenderer, text, textX, textY, textColorInt, false);
    }
    
    public int getWidth() { return 150; }
    public int getHeight() { return 150; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 150; }
}
