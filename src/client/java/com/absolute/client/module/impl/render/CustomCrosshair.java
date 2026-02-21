package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.render.Render2DEngine;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;

/**
 * Custom Crosshair Module for Minecraft 1.21.4+
 * 
 * Features:
 * - Multiple crosshair styles (Cross, Dot, Circle, Square, T-Shape)
 * - Customizable colors with gradient support
 * - Outline support
 * - Center dot option
 * - Dynamic sizing and gap control
 * - Thickness adjustment
 */
public class CustomCrosshair extends Module {
    
    // Style Settings
    private final ModeSetting style = new ModeSetting("Style", "Cross",
        "Cross", "Dot", "Circle", "Square", "T-Shape", "Plus", "Bracket",
        "Arrow", "X-Shape", "Diamond", "Hollow-Cross", "Thick-Dot", "Split-Cross",
        "Lunar-Arrow", "Vape-Circle", "Rise-Cross", "Astolfo-Plus", "Exhibition-Dot");
    
    // Color Settings
    private final BooleanSetting rainbow = new BooleanSetting("Rainbow", false);
    private final BooleanSetting gradient = new BooleanSetting("Gradient", false);
    private final NumberSetting red = new NumberSetting("Red", 255, 0, 255, 1);
    private final NumberSetting green = new NumberSetting("Green", 255, 0, 255, 1);
    private final NumberSetting blue = new NumberSetting("Blue", 255, 0, 255, 1);
    private final NumberSetting alpha = new NumberSetting("Alpha", 255, 0, 255, 1);
    
    // Gradient Color (if enabled)
    private final NumberSetting gradientRed = new NumberSetting("Gradient Red", 0, 0, 255, 1);
    private final NumberSetting gradientGreen = new NumberSetting("Gradient Green", 255, 0, 255, 1);
    private final NumberSetting gradientBlue = new NumberSetting("Gradient Blue", 255, 0, 255, 1);
    
    // Size Settings
    private final NumberSetting size = new NumberSetting("Size", 5, 1, 20, 1);
    private final NumberSetting thickness = new NumberSetting("Thickness", 2, 1, 10, 1);
    private final NumberSetting gap = new NumberSetting("Gap", 3, 0, 10, 1);
    
    // Outline Settings
    private final BooleanSetting outline = new BooleanSetting("Outline", true);
    private final NumberSetting outlineThickness = new NumberSetting("Outline Thickness", 1, 1, 5, 1);
    private final NumberSetting outlineAlpha = new NumberSetting("Outline Alpha", 200, 0, 255, 1);
    
    // Center Dot Settings
    private final BooleanSetting centerDot = new BooleanSetting("Center Dot", false);
    private final NumberSetting dotSize = new NumberSetting("Dot Size", 2, 1, 10, 1);
    
    // Dynamic Settings
    private final BooleanSetting dynamic = new BooleanSetting("Dynamic", false);
    private final NumberSetting dynamicSpeed = new NumberSetting("Dynamic Speed", 2.0, 0.5, 10.0, 0.5);
    
    private long startTime;
    
    public CustomCrosshair() {
        super("CustomCrosshair", "Customizable crosshair with multiple styles", Category.RENDER, GLFW.GLFW_KEY_UNKNOWN);
        
        // Add settings
        addSetting(style);
        addSetting(rainbow);
        addSetting(gradient);
        addSetting(red);
        addSetting(green);
        addSetting(blue);
        addSetting(alpha);
        addSetting(gradientRed);
        addSetting(gradientGreen);
        addSetting(gradientBlue);
        addSetting(size);
        addSetting(thickness);
        addSetting(gap);
        addSetting(outline);
        addSetting(outlineThickness);
        addSetting(outlineAlpha);
        addSetting(centerDot);
        addSetting(dotSize);
        addSetting(dynamic);
        addSetting(dynamicSpeed);
        
        startTime = System.currentTimeMillis();
    }
    
    @Override
    public void onEnable() {
        super.onEnable();
        startTime = System.currentTimeMillis();
    }
    
    @Override
    public void onDisable() {
        super.onDisable();
    }
    
    public void onRenderHud(DrawContext context, RenderTickCounter tickCounter) {
        if (!isEnabled()) return;
        if (mc.options.getPerspective().isFirstPerson() && !mc.options.hudHidden) {
            renderCustomCrosshair(context);
        }
    }
    
    /**
     * Main rendering method for custom crosshair
     */
    private void renderCustomCrosshair(DrawContext context) {
        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();
        
        int centerX = screenWidth / 2;
        int centerY = screenHeight / 2;
        
        int currentSize = size.getValue().intValue();
        int currentGap = gap.getValue().intValue();
        int currentThickness = thickness.getValue().intValue();
        
        // Apply dynamic effect
        if (dynamic.getValue()) {
            double time = (System.currentTimeMillis() - startTime) / 1000.0;
            double pulse = Math.sin(time * dynamicSpeed.getValue()) * 0.3 + 1.0;
            currentSize = (int) (currentSize * pulse);
        }
        
        // Get colors
        Color mainColor = getMainColor();
        Color gradColor = getGradientColor();
        
        // Render based on style
        String currentStyle = style.getValue();
        switch (currentStyle) {
            case "Cross" -> renderCross(context, centerX, centerY, currentSize, currentThickness, currentGap, mainColor, gradColor);
            case "Dot" -> renderDot(context, centerX, centerY, currentThickness, mainColor);
            case "Circle" -> renderCircle(context, centerX, centerY, currentSize, currentThickness, mainColor);
            case "Square" -> renderSquare(context, centerX, centerY, currentSize, currentThickness, mainColor);
            case "T-Shape" -> renderTShape(context, centerX, centerY, currentSize, currentThickness, currentGap, mainColor, gradColor);
            case "Plus" -> renderPlus(context, centerX, centerY, currentSize, currentThickness, currentGap, mainColor);
            case "Bracket" -> renderBracket(context, centerX, centerY, currentSize, currentThickness, currentGap, mainColor);
            case "Arrow" -> renderArrow(context, centerX, centerY, currentSize, currentThickness, mainColor);
            case "X-Shape" -> renderXShape(context, centerX, centerY, currentSize, currentThickness, currentGap, mainColor);
            case "Diamond" -> renderDiamond(context, centerX, centerY, currentSize, currentThickness, mainColor);
            case "Hollow-Cross" -> renderHollowCross(context, centerX, centerY, currentSize, currentThickness, currentGap, mainColor);
            case "Thick-Dot" -> renderThickDot(context, centerX, centerY, currentSize, mainColor);
            case "Split-Cross" -> renderSplitCross(context, centerX, centerY, currentSize, currentThickness, currentGap, mainColor);
            case "Lunar-Arrow" -> renderLunarArrow(context, centerX, centerY, currentSize, currentThickness, mainColor, gradColor);
            case "Vape-Circle" -> renderVapeCircle(context, centerX, centerY, currentSize, currentThickness, mainColor, gradColor);
            case "Rise-Cross" -> renderRiseCross(context, centerX, centerY, currentSize, currentThickness, currentGap, mainColor, gradColor);
            case "Astolfo-Plus" -> renderAstolfoPlus(context, centerX, centerY, currentSize, currentThickness, mainColor, gradColor);
            case "Exhibition-Dot" -> renderExhibitionDot(context, centerX, centerY, currentSize, mainColor, gradColor);
        }
        
        // Render center dot if enabled
        if (centerDot.getValue() && !currentStyle.equals("Dot")) {
            int dotSizeValue = dotSize.getValue().intValue();
            renderDot(context, centerX, centerY, dotSizeValue, mainColor);
        }
    }
    
    /**
     * Render cross style (+)
     */
    private void renderCross(DrawContext context, int centerX, int centerY, int size, int thickness, int gap, Color color, Color gradColor) {
        int halfThickness = thickness / 2;
        
        if (gradient.getValue()) {
            // Top line
            Render2DEngine.drawRoundGradient(context.getMatrices(), 
                centerX - halfThickness, centerY - gap - size, 
                thickness, size, 1, color, gradColor);
            
            // Bottom line
            Render2DEngine.drawRoundGradient(context.getMatrices(), 
                centerX - halfThickness, centerY + gap, 
                thickness, size, 1, gradColor, color);
            
            // Left line
            Render2DEngine.drawRoundGradient(context.getMatrices(), 
                centerX - gap - size, centerY - halfThickness, 
                size, thickness, 1, color, gradColor);
            
            // Right line
            Render2DEngine.drawRoundGradient(context.getMatrices(), 
                centerX + gap, centerY - halfThickness, 
                size, thickness, 1, gradColor, color);
        } else {
            // Top line
            drawRect(context, centerX - halfThickness, centerY - gap - size, 
                   centerX + halfThickness, centerY - gap, color);
            
            // Bottom line
            drawRect(context, centerX - halfThickness, centerY + gap, 
                   centerX + halfThickness, centerY + gap + size, color);
            
            // Left line
            drawRect(context, centerX - gap - size, centerY - halfThickness, 
                   centerX - gap, centerY + halfThickness, color);
            
            // Right line
            drawRect(context, centerX + gap, centerY - halfThickness, 
                   centerX + gap + size, centerY + halfThickness, color);
        }
    }
    
    /**
     * Render dot style
     */
    private void renderDot(DrawContext context, int centerX, int centerY, int size, Color color) {
        int halfSize = size / 2;
        drawRect(context, centerX - halfSize, centerY - halfSize, 
               centerX + halfSize, centerY + halfSize, color);
    }
    
    /**
     * Render circle style
     */
    private void renderCircle(DrawContext context, int centerX, int centerY, int radius, int thickness, Color color) {
        // Draw circle using filled rectangles (approximation)
        int segments = 32;
        for (int i = 0; i < segments; i++) {
            double angle1 = 2 * Math.PI * i / segments;
            double angle2 = 2 * Math.PI * (i + 1) / segments;
            
            int x1 = centerX + (int) (Math.cos(angle1) * radius);
            int y1 = centerY + (int) (Math.sin(angle1) * radius);
            int x2 = centerX + (int) (Math.cos(angle2) * radius);
            int y2 = centerY + (int) (Math.sin(angle2) * radius);
            
            // Draw line segment
            drawThickLine(context, x1, y1, x2, y2, thickness, color);
        }
    }
    
    /**
     * Render square style
     */
    private void renderSquare(DrawContext context, int centerX, int centerY, int size, int thickness, Color color) {
        int halfSize = size / 2;
        
        // Top
        drawRect(context, centerX - halfSize, centerY - halfSize, 
               centerX + halfSize, centerY - halfSize + thickness, color);
        // Bottom
        drawRect(context, centerX - halfSize, centerY + halfSize - thickness, 
               centerX + halfSize, centerY + halfSize, color);
        // Left
        drawRect(context, centerX - halfSize, centerY - halfSize, 
               centerX - halfSize + thickness, centerY + halfSize, color);
        // Right
        drawRect(context, centerX + halfSize - thickness, centerY - halfSize, 
               centerX + halfSize, centerY + halfSize, color);
    }
    
    /**
     * Render T-shape style
     */
    private void renderTShape(DrawContext context, int centerX, int centerY, int size, int thickness, int gap, Color color, Color gradColor) {
        int halfThickness = thickness / 2;
        
        if (gradient.getValue()) {
            // Vertical line (bottom only)
            Render2DEngine.drawRoundGradient(context.getMatrices(), 
                centerX - halfThickness, centerY + gap, 
                thickness, size, 1, gradColor, color);
            
            // Horizontal line (full)
            Render2DEngine.drawRoundGradient(context.getMatrices(), 
                centerX - gap - size, centerY - halfThickness, 
                (gap + size) * 2, thickness, 1, color, gradColor);
        } else {
            // Vertical line (bottom only)
            drawRect(context, centerX - halfThickness, centerY + gap, 
                   centerX + halfThickness, centerY + gap + size, color);
            
            // Horizontal line (full)
            drawRect(context, centerX - gap - size, centerY - halfThickness, 
                   centerX + gap + size, centerY + halfThickness, color);
        }
    }
    
    /**
     * Render plus style (no gap)
     */
    private void renderPlus(DrawContext context, int centerX, int centerY, int size, int thickness, int gap, Color color) {
        int halfThickness = thickness / 2;
        
        // Vertical line
        drawRect(context, centerX - halfThickness, centerY - size, 
               centerX + halfThickness, centerY + size, color);
        
        // Horizontal line
        drawRect(context, centerX - size, centerY - halfThickness, 
               centerX + size, centerY + halfThickness, color);
    }
    
    /**
     * Render bracket style []
     */
    private void renderBracket(DrawContext context, int centerX, int centerY, int size, int thickness, int gap, Color color) {
        // Left bracket
        drawRect(context, centerX - gap - size, centerY - size, 
               centerX - gap - size + thickness, centerY + size, color);
        drawRect(context, centerX - gap - size, centerY - size, 
               centerX - gap, centerY - size + thickness, color);
        drawRect(context, centerX - gap - size, centerY + size - thickness, 
               centerX - gap, centerY + size, color);
        
        // Right bracket
        drawRect(context, centerX + gap + size - thickness, centerY - size, 
               centerX + gap + size, centerY + size, color);
        drawRect(context, centerX + gap, centerY - size, 
               centerX + gap + size, centerY - size + thickness, color);
        drawRect(context, centerX + gap, centerY + size - thickness, 
               centerX + gap + size, centerY + size, color);
    }
    
    /**
     * Draw a rectangle with outline support
     */
    private void drawRect(DrawContext context, int x1, int y1, int x2, int y2, Color color) {
        // Draw outline first
        if (outline.getValue()) {
            int outlineT = outlineThickness.getValue().intValue();
            Color outlineColor = new Color(0, 0, 0, outlineAlpha.getValue().intValue());
            context.fill(x1 - outlineT, y1 - outlineT, x2 + outlineT, y2 + outlineT, outlineColor.getRGB());
        }
        
        // Draw main rectangle
        context.fill(x1, y1, x2, y2, color.getRGB());
    }
    
    /**
     * Draw thick line between two points
     */
    private void drawThickLine(DrawContext context, int x1, int y1, int x2, int y2, int thickness, Color color) {
        int halfThickness = thickness / 2;
        
        // Simple thick line using rectangles
        double length = Math.sqrt((x2 - x1) * (x2 - x1) + (y2 - y1) * (y2 - y1));
        if (length == 0) return;
        
        double dx = (x2 - x1) / length;
        double dy = (y2 - y1) / length;
        
        // Perpendicular vector
        double px = -dy * halfThickness;
        double py = dx * halfThickness;
        
        // Draw filled quad
        context.fill((int) (x1 + px), (int) (y1 + py), (int) (x2 + px), (int) (y2 + py), color.getRGB());
        context.fill((int) (x1 - px), (int) (y1 - py), (int) (x2 - px), (int) (y2 - py), color.getRGB());
    }
    
    /**
     * Get main color with rainbow support
     */
    private Color getMainColor() {
        if (rainbow.getValue()) {
            long time = System.currentTimeMillis();
            float hue = (time % 3000) / 3000.0f;
            return Color.getHSBColor(hue, 1.0f, 1.0f);
        }
        
        return new Color(
            red.getValue().intValue(),
            green.getValue().intValue(),
            blue.getValue().intValue(),
            alpha.getValue().intValue()
        );
    }
    
    /**
     * Get gradient color
     */
    private Color getGradientColor() {
        if (rainbow.getValue()) {
            long time = System.currentTimeMillis();
            float hue = ((time + 1500) % 3000) / 3000.0f;
            return Color.getHSBColor(hue, 1.0f, 1.0f);
        }
        
        return new Color(
            gradientRed.getValue().intValue(),
            gradientGreen.getValue().intValue(),
            gradientBlue.getValue().intValue(),
            alpha.getValue().intValue()
        );
    }
    
    /**
     * Render arrow style (↑)
     */
    private void renderArrow(DrawContext context, int centerX, int centerY, int size, int thickness, Color color) {
        int halfThickness = thickness / 2;
        
        // Vertical line
        drawRect(context, centerX - halfThickness, centerY - size, 
               centerX + halfThickness, centerY + size / 2, color);
        
        // Arrow head (left)
        drawRect(context, centerX - size / 2, centerY - size / 2, 
               centerX, centerY - size / 2 + thickness, color);
        
        // Arrow head (right)
        drawRect(context, centerX, centerY - size / 2, 
               centerX + size / 2, centerY - size / 2 + thickness, color);
    }
    
    /**
     * Render X-shape style
     */
    private void renderXShape(DrawContext context, int centerX, int centerY, int size, int thickness, int gap, Color color) {
        // Diagonal lines forming X
        int offset = gap + 2;
        
        // Top-left to bottom-right
        for (int i = 0; i < size; i++) {
            int x = centerX - offset - size / 2 + i;
            int y = centerY - offset - size / 2 + i;
            drawRect(context, x, y, x + thickness, y + thickness, color);
        }
        
        // Top-right to bottom-left
        for (int i = 0; i < size; i++) {
            int x = centerX + offset + size / 2 - i;
            int y = centerY - offset - size / 2 + i;
            drawRect(context, x, y, x + thickness, y + thickness, color);
        }
    }
    
    /**
     * Render diamond style (◇)
     */
    private void renderDiamond(DrawContext context, int centerX, int centerY, int size, int thickness, Color color) {
        // Draw diamond using 4 lines
        int halfSize = size / 2;
        
        // Top to right
        drawThickLine(context, centerX, centerY - halfSize, centerX + halfSize, centerY, thickness, color);
        // Right to bottom
        drawThickLine(context, centerX + halfSize, centerY, centerX, centerY + halfSize, thickness, color);
        // Bottom to left
        drawThickLine(context, centerX, centerY + halfSize, centerX - halfSize, centerY, thickness, color);
        // Left to top
        drawThickLine(context, centerX - halfSize, centerY, centerX, centerY - halfSize, thickness, color);
    }
    
    /**
     * Render hollow cross (cross with gap in center)
     */
    private void renderHollowCross(DrawContext context, int centerX, int centerY, int size, int thickness, int gap, Color color) {
        int halfThickness = thickness / 2;
        int innerGap = gap + 2;
        
        // Top line
        drawRect(context, centerX - halfThickness, centerY - size - innerGap, 
               centerX + halfThickness, centerY - innerGap, color);
        
        // Bottom line
        drawRect(context, centerX - halfThickness, centerY + innerGap, 
               centerX + halfThickness, centerY + size + innerGap, color);
        
        // Left line
        drawRect(context, centerX - size - innerGap, centerY - halfThickness, 
               centerX - innerGap, centerY + halfThickness, color);
        
        // Right line
        drawRect(context, centerX + innerGap, centerY - halfThickness, 
               centerX + size + innerGap, centerY + halfThickness, color);
    }
    
    /**
     * Render thick dot (larger dot)
     */
    private void renderThickDot(DrawContext context, int centerX, int centerY, int size, Color color) {
        int halfSize = size;
        
        if (outline.getValue()) {
            int outlineT = outlineThickness.getValue().intValue();
            Color outlineColor = new Color(0, 0, 0, outlineAlpha.getValue().intValue());
            Render2DEngine.drawRound(context.getMatrices(), 
                centerX - halfSize - outlineT, centerY - halfSize - outlineT, 
                (halfSize * 2) + (outlineT * 2), (halfSize * 2) + (outlineT * 2), 
                halfSize + outlineT, outlineColor);
        }
        
        Render2DEngine.drawRound(context.getMatrices(), 
            centerX - halfSize, centerY - halfSize, 
            halfSize * 2, halfSize * 2, 
            halfSize, color);
    }
    
    /**
     * Render split cross (cross with split lines)
     */
    private void renderSplitCross(DrawContext context, int centerX, int centerY, int size, int thickness, int gap, Color color) {
        int halfThickness = thickness / 2;
        int splitGap = 2;
        
        // Top line (split)
        drawRect(context, centerX - halfThickness - splitGap, centerY - gap - size, 
               centerX - splitGap, centerY - gap, color);
        drawRect(context, centerX + splitGap, centerY - gap - size, 
               centerX + halfThickness + splitGap, centerY - gap, color);
        
        // Bottom line (split)
        drawRect(context, centerX - halfThickness - splitGap, centerY + gap, 
               centerX - splitGap, centerY + gap + size, color);
        drawRect(context, centerX + splitGap, centerY + gap, 
               centerX + halfThickness + splitGap, centerY + gap + size, color);
        
        // Left line (split)
        drawRect(context, centerX - gap - size, centerY - halfThickness - splitGap, 
               centerX - gap, centerY - splitGap, color);
        drawRect(context, centerX - gap - size, centerY + splitGap, 
               centerX - gap, centerY + halfThickness + splitGap, color);
        
        // Right line (split)
        drawRect(context, centerX + gap, centerY - halfThickness - splitGap, 
               centerX + gap + size, centerY - splitGap, color);
        drawRect(context, centerX + gap, centerY + splitGap, 
               centerX + gap + size, centerY + halfThickness + splitGap, color);
    }
    
    /**
     * Render Lunar Client arrow style with gradient
     */
    private void renderLunarArrow(DrawContext context, int centerX, int centerY, int size, int thickness, Color color1, Color color2) {
        int halfThickness = thickness / 2;
        
        // Vertical line with gradient
        if (gradient.getValue()) {
            drawGradientRect(context, centerX - halfThickness, centerY - size, 
                           centerX + halfThickness, centerY + size / 2, color1, color2);
        } else {
            drawRect(context, centerX - halfThickness, centerY - size, 
                   centerX + halfThickness, centerY + size / 2, color1);
        }
        
        // Arrow head with rounded edges
        int arrowSize = size / 2;
        Render2DEngine.drawRound(context.getMatrices(), 
            centerX - arrowSize, centerY - arrowSize, 
            thickness, arrowSize, 1, color1);
        Render2DEngine.drawRound(context.getMatrices(), 
            centerX + arrowSize - thickness, centerY - arrowSize, 
            thickness, arrowSize, 1, color1);
    }
    
    /**
     * Render Vape circle style with gradient
     */
    private void renderVapeCircle(DrawContext context, int centerX, int centerY, int size, int thickness, Color color1, Color color2) {
        // Outer circle
        renderCircle(context, centerX, centerY, size, thickness, color1);
        
        // Inner circle with gradient
        if (gradient.getValue()) {
            renderCircle(context, centerX, centerY, size - thickness - 2, thickness, color2);
        }
        
        // Center dot
        renderDot(context, centerX, centerY, thickness, color1);
    }
    
    /**
     * Render Rise client cross style with gradient
     */
    private void renderRiseCross(DrawContext context, int centerX, int centerY, int size, int thickness, int gap, Color color1, Color color2) {
        int halfThickness = thickness / 2;
        
        // Use Render2DEngine for gradient rectangles
        if (gradient.getValue()) {
            // Top line
            Render2DEngine.drawRoundGradient(context.getMatrices(), 
                centerX - halfThickness, centerY - gap - size, 
                thickness, size, 1, color1, color2);
            
            // Bottom line
            Render2DEngine.drawRoundGradient(context.getMatrices(), 
                centerX - halfThickness, centerY + gap, 
                thickness, size, 1, color2, color1);
            
            // Left line
            Render2DEngine.drawRoundGradient(context.getMatrices(), 
                centerX - gap - size, centerY - halfThickness, 
                size, thickness, 1, color1, color2);
            
            // Right line
            Render2DEngine.drawRoundGradient(context.getMatrices(), 
                centerX + gap, centerY - halfThickness, 
                size, thickness, 1, color2, color1);
        } else {
            renderCross(context, centerX, centerY, size, thickness, gap, color1, color2);
        }
    }
    
    /**
     * Render Astolfo plus style with gradient
     */
    private void renderAstolfoPlus(DrawContext context, int centerX, int centerY, int size, int thickness, Color color1, Color color2) {
        int halfThickness = thickness / 2;
        
        if (gradient.getValue()) {
            // Vertical line with gradient
            Render2DEngine.drawRoundGradient(context.getMatrices(), 
                centerX - halfThickness, centerY - size, 
                thickness, size * 2, 2, color1, color2);
            
            // Horizontal line with gradient
            Render2DEngine.drawRoundGradient(context.getMatrices(), 
                centerX - size, centerY - halfThickness, 
                size * 2, thickness, 2, color2, color1);
        } else {
            renderPlus(context, centerX, centerY, size, thickness, 0, color1);
        }
    }
    
    /**
     * Render Exhibition dot style with gradient ring
     */
    private void renderExhibitionDot(DrawContext context, int centerX, int centerY, int size, Color color1, Color color2) {
        // Outer gradient ring
        if (gradient.getValue()) {
            renderCircle(context, centerX, centerY, size + 2, 2, color2);
        }
        
        // Main dot with rounded edges
        Render2DEngine.drawRound(context.getMatrices(), 
            centerX - size / 2, centerY - size / 2, 
            size, size, size / 2, color1);
    }
    
    /**
     * Draw gradient rectangle using Render2DEngine
     */
    private void drawGradientRect(DrawContext context, int x1, int y1, int x2, int y2, Color color1, Color color2) {
        if (outline.getValue()) {
            int outlineT = outlineThickness.getValue().intValue();
            Color outlineColor = new Color(0, 0, 0, outlineAlpha.getValue().intValue());
            context.fill(x1 - outlineT, y1 - outlineT, x2 + outlineT, y2 + outlineT, outlineColor.getRGB());
        }
        
        int width = x2 - x1;
        int height = y2 - y1;
        
        // Use Render2DEngine for smooth gradient
        Render2DEngine.drawRoundGradient(context.getMatrices(), x1, y1, width, height, 0, color1, color2);
    }
}
