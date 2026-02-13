package com.absolute.client.module.impl.hud;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil;
import com.absolute.client.util.SmoothFontRenderer;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

public class WatermarkHudModule extends Module {
    private final ColorSetting backgroundColor;
    private final ColorSetting color;
    private final ColorSetting accentColor;
    private final ColorSetting asciiColor;
    private final ColorSetting gradientStartColor;
    private final ColorSetting gradientEndColor;
    private final BooleanSetting useThemeColor;
    private final BooleanSetting showVersion;
    private final BooleanSetting enableGlow;
    private final BooleanSetting showBackground;
    private final ModeSetting style;
    private final ModeSetting fontStyle;
    private final ModeSetting colorMode;
    private final NumberSetting panelScale;
    private int x = 5;
    private int y = 5;
    private float fadeAnimation = 0;
    
    public WatermarkHudModule() {
        super("Watermark", "Shows client watermark", Category.HUD, GLFW.GLFW_KEY_UNKNOWN);
        
        this.backgroundColor = new ColorSetting("Background", 0x2D1A1A2E);
        this.color = new ColorSetting("Text Color", 0xFFE0E0E0);
        this.accentColor = new ColorSetting("Accent Color", 0xFF8B7FFF);
        this.asciiColor = new ColorSetting("ASCII Color", 0xFF8B7FFF);
        this.gradientStartColor = new ColorSetting("Gradient Start", 0xFF8B7FFF);
        this.gradientEndColor = new ColorSetting("Gradient End", 0xFF00FFFF);
        this.useThemeColor = new BooleanSetting("Use Theme Color", false);
        this.showVersion = new BooleanSetting("Show Version", true);
        this.enableGlow = new BooleanSetting("Enable Glow", false);
        this.showBackground = new BooleanSetting("Show Background", true);
        this.style = new ModeSetting("Style", "Glass", "Glass", "Modern", "Simple", "Fancy", "Minimal", "ASCII");
        this.fontStyle = new ModeSetting("Font Style", "Default", "Default", "Bold", "Italic", "Shadow");
        this.colorMode = new ModeSetting("Color Mode", "Static", "Static", "Theme", "Gradient");
        this.panelScale = new NumberSetting("Panel Scale", 1.0, 0.5, 2.0, 0.1);
        
        addSetting(style);
        addSetting(fontStyle);
        addSetting(panelScale);
        addSetting(colorMode);
        addSetting(showBackground);
        addSetting(enableGlow);
        addSetting(useThemeColor);
        addSetting(backgroundColor);
        addSetting(color);
        addSetting(accentColor);
        addSetting(gradientStartColor);
        addSetting(gradientEndColor);
        addSetting(asciiColor);
        addSetting(showVersion);
    }
    
    @Override
    public void onTick() {
        if (!isEnabled()) return;
        if (fadeAnimation < 1.0f) {
            fadeAnimation += 0.05f;
            if (fadeAnimation > 1.0f) fadeAnimation = 1.0f;
        }
    }
    
    public void render(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled()) return;
        
        String text = "";
        String styleValue = style.getValue();
        
        if (styleValue.equals("ASCII")) {
            renderASCII(context);
            return;
        }
        
        if (styleValue.equals("Modern")) {
            text = "ABSOLUTE" + (showVersion.getValue() ? " v1.0" : "");
        } else if (styleValue.equals("Glass")) {
            text = "ABSOLUTE" + (showVersion.getValue() ? " v1.0" : "");
        } else if (styleValue.equals("Simple")) {
            text = "Absolute Client" + (showVersion.getValue() ? " v1.0" : "");
        } else if (styleValue.equals("Fancy")) {
            text = "Absolute" + (showVersion.getValue() ? " v1.0" : "");
        } else if (styleValue.equals("Minimal")) {
            text = "AC" + (showVersion.getValue() ? " 1.0" : "");
        }
        
        // Apply font style
        text = applyFontStyle(text);
        
        float scale = panelScale.getValue().floatValue();
        int renderColor = getWatermarkColor();
        int accent = getAccentColor();
        
        SmoothFontRenderer font = SmoothFontRenderer.getInstance();
        int textWidth = (int) (font.getStringWidth(text) * scale);
        int textHeight = (int) (font.getFontHeight() * scale);
        
        if (styleValue.equals("Modern") || styleValue.equals("Glass")) {
            int width = (int)((textWidth + 24) * scale);
            int height = (int)(26 * scale);
            int radius = (int)(12 * scale);
            
            if (showBackground.getValue()) {
                int bgColor = applyAlpha(backgroundColor.getRGB(), fadeAnimation);
                RenderUtil.drawGlassMorphismPanel(context, x, y, width, height, radius, bgColor, accent);
            }
            
            // Logo dot
            int dotColor = applyAlpha(accent, fadeAnimation);
            RenderUtil.drawCircle(context, x + (int)(10 * scale), y + height / 2f, (int)(4 * scale), dotColor);
            
            // Text
            int textColor = applyAlpha(renderColor, fadeAnimation);
            font.drawString(context, text, x + (int)(18 * scale), y + (int)(8 * scale), textColor, true);
            
        } else if (styleValue.equals("Minimal")) {
            font.drawString(context, text, x, y, applyAlpha(accent, fadeAnimation), true);
        } else {
            // Simple/Fancy with background
            if (showBackground.getValue()) {
                int width = (int)((textWidth + 16) * scale);
                int height = (int)((textHeight + 8) * scale);
                int bgColor = applyAlpha(backgroundColor.getRGB(), fadeAnimation);
                
                RenderUtil.drawGlassMorphismPanel(context, x, y, width, height, 10, bgColor, accent);
            }
            
            int textColor = applyAlpha(renderColor, fadeAnimation);
            font.drawString(context, text, x + (int)(8 * scale), y + (int)(4 * scale), textColor, true);
        }
    }
    
    private void renderASCII(DrawContext context) {
        // ASCII Art "A" for Absolute
        String[] asciiArt = {
            "   ▄████████ ",
            "  ███    ███ ",
            "  ███    ███ ",
            "  ███    ███ ",
            "▀███████████ ",
            "  ███    ███ ",
            "  ███    ███ ",
            "  ███    █▀  "
        };
        
        float scale = panelScale.getValue().floatValue();
        int asciiCol = applyAlpha(asciiColor.getRGB(), fadeAnimation);
        
        int lineHeight = (int)(mc.textRenderer.fontHeight * scale);
        for (int i = 0; i < asciiArt.length; i++) {
            int yPos = y + (int)(i * lineHeight * 1.2f);
            context.drawText(mc.textRenderer, asciiArt[i], x, yPos, asciiCol, false);
        }
        
        // Version text below ASCII
        if (showVersion.getValue()) {
            String version = "v1.0";
            int versionY = y + (int)(asciiArt.length * lineHeight * 1.2f) + 5;
            context.drawText(mc.textRenderer, version, x + 20, versionY, asciiCol, true);
        }
    }
    
    private String applyFontStyle(String text) {
        switch (fontStyle.getValue()) {
            case "Bold":
                // Unicode bold characters (limited support)
                return text.toUpperCase();
            case "Italic":
                // Add italic indicator
                return "§o" + text;
            case "Shadow":
                // Shadow will be applied in rendering
                return text;
            default:
                return text;
        }
    }
    
    private int getWatermarkColor() {
        String mode = colorMode.getValue();
        
        if (mode.equals("Gradient")) {
            // Animated gradient
            float t = (System.currentTimeMillis() % 3000) / 3000.0f;
            return lerpColor(gradientStartColor.getRGB(), gradientEndColor.getRGB(), t);
        } else if (mode.equals("Theme")) {
            return com.absolute.client.ui.ThemeManager.getCurrentThemeColor();
        } else {
            // Static mode - use text color setting
            return color.getRGB();
        }
    }
    
    private int getAccentColor() {
        String mode = colorMode.getValue();
        
        if (mode.equals("Gradient")) {
            // Animated gradient
            float t = (System.currentTimeMillis() % 3000) / 3000.0f;
            return lerpColor(gradientStartColor.getRGB(), gradientEndColor.getRGB(), t);
        } else if (mode.equals("Theme")) {
            return com.absolute.client.ui.ThemeManager.getCurrentThemeColor();
        } else {
            // Static mode - use accent color setting
            return accentColor.getRGB();
        }
    }
    
    private int lerpColor(int c1, int c2, float t) {
        int a1 = (c1 >> 24) & 0xFF, r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >> 24) & 0xFF, r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        
        int a = (int)(a1 + (a2 - a1) * t);
        int r = (int)(r1 + (r2 - r1) * t);
        int g = (int)(g1 + (g2 - g1) * t);
        int b = (int)(b1 + (b2 - b1) * t);
        
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
    
    private int applyAlpha(int color, float alpha) {
        int a = (int) ((color >> 24 & 0xFF) * alpha);
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
    
    public int getWidth() {
        String text = "Absolute Client v1.0";
        return mc.textRenderer.getWidth(text);
    }
    
    public int getHeight() {
        return mc.textRenderer.fontHeight;
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    public int getDefaultX() { return 5; }
    public int getDefaultY() { return 5; }
}
