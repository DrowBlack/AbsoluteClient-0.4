package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.glfw.GLFW;

public class KeyStrokesHudModule extends Module {
    private final ColorSetting pressedColor;
    private final ColorSetting releasedColor;
    private final ColorSetting backgroundColor;
    private final ColorSetting textColor;
    private final BooleanSetting showSpace;
    private final BooleanSetting showMouse;
    private final BooleanSetting enableGlow;
    private final BooleanSetting enableBlur;
    private final BooleanSetting motionBlur;
    private final ModeSetting displayMode;
    private final NumberSetting panelScale;
    private final NumberSetting cornerRadius;
    private final NumberSetting blurStrength;
    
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
        this.enableGlow = new BooleanSetting("Enable Glow", false);
        this.enableBlur = new BooleanSetting("Blur Effect", true);
        this.motionBlur = new BooleanSetting("Motion Blur", false);
        this.displayMode = new ModeSetting("Display Mode", "Glass", 
            "Glass", "Modern", "Compact", "Minimal", "Classic", "Circular", "Hexagon", "Diamond");
        this.panelScale = new NumberSetting("Panel Scale", 1.0, 0.5, 2.0, 0.1);
        this.cornerRadius = new NumberSetting("Corner Radius", 8, 0, 20, 1);
        this.blurStrength = new NumberSetting("Blur Strength", 3, 1, 10, 1);
        
        addSetting(displayMode);
        addSetting(panelScale);
        addSetting(cornerRadius);
        addSetting(showSpace);
        addSetting(showMouse);
        addSetting(pressedColor);
        addSetting(releasedColor);
        addSetting(backgroundColor);
        addSetting(textColor);
        addSetting(enableGlow);
        addSetting(enableBlur);
        addSetting(blurStrength);
        addSetting(motionBlur);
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
            case "Compact":
                renderCompact(context);
                break;
            case "Minimal":
                renderMinimal(context);
                break;
            case "Classic":
                renderClassic(context);
                break;
            case "Circular":
                renderCircular(context);
                break;
            case "Hexagon":
                renderHexagon(context);
                break;
            case "Diamond":
                renderDiamond(context);
                break;
        }
    }
    
    private void renderGlass(DrawContext context) {
        float scale = panelScale.getValue().floatValue();
        int keySize = (int)(35 * scale);
        int gap = (int)(3 * scale);
        int radius = cornerRadius.getValue().intValue();
        
        KeyBinding forward = mc.options.forwardKey;
        KeyBinding back = mc.options.backKey;
        KeyBinding left = mc.options.leftKey;
        KeyBinding right = mc.options.rightKey;
        KeyBinding jump = mc.options.jumpKey;
        
        // W key (top center)
        drawKey(context, x + keySize + gap, y, keySize, keySize, "W", forward.isPressed(), radius);
        
        // A S D keys (middle row)
        drawKey(context, x, y + keySize + gap, keySize, keySize, "A", left.isPressed(), radius);
        drawKey(context, x + keySize + gap, y + keySize + gap, keySize, keySize, "S", back.isPressed(), radius);
        drawKey(context, x + (keySize + gap) * 2, y + keySize + gap, keySize, keySize, "D", right.isPressed(), radius);
        
        // Space bar (bottom, full width)
        if (showSpace.getValue()) {
            int spaceWidth = keySize * 3 + gap * 2;
            drawKey(context, x, y + (keySize + gap) * 2, spaceWidth, keySize, "SPACE", jump.isPressed(), radius);
        }
        
        // Mouse buttons (below space)
        if (showMouse.getValue()) {
            int mouseY = showSpace.getValue() ? y + (keySize + gap) * 3 : y + (keySize + gap) * 2;
            boolean leftClick = mc.options.attackKey.isPressed();
            boolean rightClick = mc.options.useKey.isPressed();
            
            int mouseWidth = (keySize * 3 + gap * 2) / 2 - gap / 2;
            drawKey(context, x, mouseY, mouseWidth, keySize, "LMB", leftClick, radius);
            drawKey(context, x + mouseWidth + gap, mouseY, mouseWidth, keySize, "RMB", rightClick, radius);
        }
    }
    
    private void renderModern(DrawContext context) {
        // Similar to Glass but with more effects
        renderGlass(context);
    }
    
    private void renderCompact(DrawContext context) {
        float scale = panelScale.getValue().floatValue();
        int keySize = (int)(30 * scale);
        int gap = (int)(3 * scale);
        int radius = cornerRadius.getValue().intValue();
        
        KeyBinding forward = mc.options.forwardKey;
        KeyBinding back = mc.options.backKey;
        KeyBinding left = mc.options.leftKey;
        KeyBinding right = mc.options.rightKey;
        
        // Compact 2x2 grid
        drawKey(context, x + keySize + gap, y, keySize, keySize, "W", forward.isPressed(), radius);
        drawKey(context, x, y + keySize + gap, keySize, keySize, "A", left.isPressed(), radius);
        drawKey(context, x + keySize + gap, y + keySize + gap, keySize, keySize, "S", back.isPressed(), radius);
        drawKey(context, x + (keySize + gap) * 2, y + keySize + gap, keySize, keySize, "D", right.isPressed(), radius);
    }
    
    private void renderMinimal(DrawContext context) {
        // Just text indicators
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
    
    private void renderClassic(DrawContext context) {
        // Classic Minecraft style - simple black boxes
        int keySize = 35;
        int gap = 3;
        
        KeyBinding forward = mc.options.forwardKey;
        KeyBinding back = mc.options.backKey;
        KeyBinding left = mc.options.leftKey;
        KeyBinding right = mc.options.rightKey;
        
        // W key
        drawClassicKey(context, x + keySize + gap, y, keySize, keySize, "W", forward.isPressed());
        
        // A S D keys
        drawClassicKey(context, x, y + keySize + gap, keySize, keySize, "A", left.isPressed());
        drawClassicKey(context, x + keySize + gap, y + keySize + gap, keySize, keySize, "S", back.isPressed());
        drawClassicKey(context, x + (keySize + gap) * 2, y + keySize + gap, keySize, keySize, "D", right.isPressed());
    }
    
    private void renderCircular(DrawContext context) {
        float scale = panelScale.getValue().floatValue();
        int radius = (int)(20 * scale);
        int centerX = x + (int)(60 * scale);
        int centerY = y + (int)(60 * scale);
        int distance = (int)(35 * scale);
        
        KeyBinding forward = mc.options.forwardKey;
        KeyBinding back = mc.options.backKey;
        KeyBinding left = mc.options.leftKey;
        KeyBinding right = mc.options.rightKey;
        
        // Draw circular keys around center
        drawCircularKey(context, centerX, centerY - distance, radius, "W", forward.isPressed());
        drawCircularKey(context, centerX - distance, centerY, radius, "A", left.isPressed());
        drawCircularKey(context, centerX, centerY + distance, radius, "S", back.isPressed());
        drawCircularKey(context, centerX + distance, centerY, radius, "D", right.isPressed());
    }
    
    private void renderHexagon(DrawContext context) {
        // Hexagonal key layout
        float scale = panelScale.getValue().floatValue();
        int keySize = (int)(35 * scale);
        int gap = (int)(4 * scale);
        
        KeyBinding forward = mc.options.forwardKey;
        KeyBinding back = mc.options.backKey;
        KeyBinding left = mc.options.leftKey;
        KeyBinding right = mc.options.rightKey;
        
        // Hexagon-ish layout
        drawKey(context, x + keySize, y, keySize, keySize, "W", forward.isPressed(), 6);
        drawKey(context, x, y + keySize + gap, keySize, keySize, "A", left.isPressed(), 6);
        drawKey(context, x + keySize + gap, y + keySize + gap, keySize, keySize, "S", back.isPressed(), 6);
        drawKey(context, x + (keySize + gap) * 2, y + keySize + gap, keySize, keySize, "D", right.isPressed(), 6);
    }
    
    private void renderDiamond(DrawContext context) {
        // Diamond/rotated square layout
        float scale = panelScale.getValue().floatValue();
        int keySize = (int)(35 * scale);
        int centerX = x + (int)(50 * scale);
        int centerY = y + (int)(50 * scale);
        int offset = (int)(40 * scale);
        
        KeyBinding forward = mc.options.forwardKey;
        KeyBinding back = mc.options.backKey;
        KeyBinding left = mc.options.leftKey;
        KeyBinding right = mc.options.rightKey;
        
        // Diamond shape
        drawKey(context, centerX - keySize / 2, centerY - offset, keySize, keySize, "W", forward.isPressed(), 8);
        drawKey(context, centerX - offset - keySize / 2, centerY - keySize / 2, keySize, keySize, "A", left.isPressed(), 8);
        drawKey(context, centerX - keySize / 2, centerY, keySize, keySize, "S", back.isPressed(), 8);
        drawKey(context, centerX + offset - keySize / 2, centerY - keySize / 2, keySize, keySize, "D", right.isPressed(), 8);
    }
    
    private void drawKey(DrawContext context, int x, int y, int width, int height, String text, boolean pressed, int radius) {
        int bgColor = pressed ? pressedColor.getRGB() : releasedColor.getRGB();
        
        // Backdrop blur
        if (enableBlur.getValue()) {
            int blurLayers = blurStrength.getValue().intValue();
            for (int i = blurLayers; i >= 1; i--) {
                float expand = i * 1.5f;
                int blurAlpha = (int)(8 + i * 2);
                int blurColor = (blurAlpha << 24) | 0x000000;
                RenderUtil.drawRoundedRect(context, x - expand, y - expand, 
                    width + expand * 2, height + expand * 2, radius + expand * 0.3f, blurColor);
            }
        }
        
        // Glow effect
        if (enableGlow.getValue() && pressed) {
            int glowColor = (pressedColor.getRGB() & 0x00FFFFFF) | 0x40000000;
            RenderUtil.drawGlow(context, x - 2, y - 2, width + 4, height + 4, 12, glowColor);
        }
        
        // Key background
        RenderUtil.drawGlassMorphismPanel(context, x, y, width, height, radius, bgColor, pressedColor.getRGB());
        
        // Text
        int textWidth = mc.textRenderer.getWidth(text);
        int textX = x + (width - textWidth) / 2;
        int textY = y + (height - mc.textRenderer.fontHeight) / 2;
        context.drawText(mc.textRenderer, text, textX, textY, textColor.getRGB(), false);
    }
    
    private void drawClassicKey(DrawContext context, int x, int y, int width, int height, String text, boolean pressed) {
        // Classic style: simple fill
        int bgColor = pressed ? 0xFFFFFFFF : 0xC0000000;
        context.fill(x, y, x + width, y + height, bgColor);
        
        // Border
        int borderColor = pressed ? 0xFF000000 : 0xFFFFFFFF;
        context.fill(x, y, x + width, y + 1, borderColor); // Top
        context.fill(x, y + height - 1, x + width, y + height, borderColor); // Bottom
        context.fill(x, y, x + 1, y + height, borderColor); // Left
        context.fill(x + width - 1, y, x + width, y + height, borderColor); // Right
        
        // Text
        int textColor = pressed ? 0xFF000000 : 0xFFFFFFFF;
        int textWidth = mc.textRenderer.getWidth(text);
        int textX = x + (width - textWidth) / 2;
        int textY = y + (height - mc.textRenderer.fontHeight) / 2;
        context.drawText(mc.textRenderer, text, textX, textY, textColor, false);
    }
    
    private void drawCircularKey(DrawContext context, int centerX, int centerY, int radius, String text, boolean pressed) {
        int bgColor = pressed ? pressedColor.getRGB() : releasedColor.getRGB();
        
        // Glow
        if (enableGlow.getValue() && pressed) {
            int glowColor = (pressedColor.getRGB() & 0x00FFFFFF) | 0x40000000;
            RenderUtil.drawCircle(context, centerX, centerY, radius + 4, glowColor);
        }
        
        // Circle
        RenderUtil.drawCircle(context, centerX, centerY, radius, bgColor);
        
        // Border
        RenderUtil.drawCircle(context, centerX, centerY, radius, (pressedColor.getRGB() & 0x00FFFFFF) | 0x80000000);
        
        // Text
        int textWidth = mc.textRenderer.getWidth(text);
        int textX = centerX - textWidth / 2;
        int textY = centerY - mc.textRenderer.fontHeight / 2;
        context.drawText(mc.textRenderer, text, textX, textY, textColor.getRGB(), false);
    }
    
    public int getWidth() { return 150; }
    public int getHeight() { return 150; }
    public int getX() { return x; }
    public int getY() { return y; }
    public void setPosition(int x, int y) { this.x = x; this.y = y; }
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 150; }
}
