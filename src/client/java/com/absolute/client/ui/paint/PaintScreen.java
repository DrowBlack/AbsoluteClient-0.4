package com.absolute.client.ui.paint;

import com.absolute.client.module.impl.misc.PaintModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Paint Screen - Custom GUI for drawing
 * Allows free-form drawing with mouse input and HSV color picker
 */
public class PaintScreen extends Screen {
    
    private final PaintModule paintModule;
    
    // Drawing state
    private boolean isDrawing = false;
    private PaintModule.DrawStroke currentStroke;
    
    // Drawing settings
    private int currentColor = 0xFFFFFFFF; // White with full opacity
    private int brushThickness = 3;
    
    // Canvas position on screen
    private int canvasX;
    private int canvasY;
    
    // Color picker state
    private float hue = 0f; // 0-360
    private float saturation = 1f; // 0-1
    private float value = 1f; // 0-1
    private boolean isDraggingHue = false;
    private boolean isDraggingSV = false;
    
    // Color picker dimensions
    private static final int PICKER_SIZE = 100; // Küçültüldü 150'den 100'e
    private static final int HUE_BAR_WIDTH = 15; // Küçültüldü 20'den 15'e
    private static final int PICKER_PADDING = 10;
    
    public PaintScreen(PaintModule paintModule) {
        super(Text.literal("Paint"));
        this.paintModule = paintModule;
        updateColorFromHSV();
    }
    
    @Override
    protected void init() {
        super.init();
        
        // Calculate canvas position (centered)
        canvasX = (this.width - paintModule.getCanvasWidth()) / 2;
        canvasY = (this.height - paintModule.getCanvasHeight()) / 2;
    }
    
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Completely transparent - no background, no canvas border
        
        // Render the current drawing
        paintModule.renderOnHud(context, this.width, this.height);
        
        // Draw color picker
        renderColorPicker(context, mouseX, mouseY);
        
        // Draw instructions
        renderInstructions(context);
        
        super.render(context, mouseX, mouseY, delta);
    }
    
    /**
     * Render the HSV color picker
     */
    private void renderColorPicker(DrawContext context, int mouseX, int mouseY) {
        // Sol alt köşe
        int pickerX = PICKER_PADDING;
        int pickerY = this.height - PICKER_SIZE - PICKER_PADDING - 35;
        
        // Clear button (üstte)
        int clearButtonX = pickerX;
        int clearButtonY = pickerY - 25;
        int clearButtonWidth = 50;
        int clearButtonHeight = 18;
        
        boolean clearHovered = mouseX >= clearButtonX && mouseX <= clearButtonX + clearButtonWidth &&
                               mouseY >= clearButtonY && mouseY <= clearButtonY + clearButtonHeight;
        
        int clearBgColor = clearHovered ? 0x80FF4444 : 0x80CC3333;
        context.fill(clearButtonX, clearButtonY, clearButtonX + clearButtonWidth, clearButtonY + clearButtonHeight, clearBgColor);
        context.drawCenteredTextWithShadow(this.textRenderer, "Clear", clearButtonX + clearButtonWidth / 2, clearButtonY + 5, 0xFFFFFFFF);
        
        // Draw SV (Saturation-Value) square
        for (int y = 0; y < PICKER_SIZE; y++) {
            for (int x = 0; x < PICKER_SIZE; x++) {
                float s = (float) x / PICKER_SIZE;
                float v = 1f - (float) y / PICKER_SIZE;
                int color = hsvToRgb(hue, s, v);
                context.fill(pickerX + x, pickerY + y, pickerX + x + 1, pickerY + y + 1, color);
            }
        }
        
        // Draw current selection circle on SV square
        int selX = pickerX + (int)(saturation * PICKER_SIZE);
        int selY = pickerY + (int)((1f - value) * PICKER_SIZE);
        drawCircle(context, selX, selY, 4, 0xFFFFFFFF);
        drawCircle(context, selX, selY, 3, 0xFF000000);
        
        // Draw Hue bar
        int hueBarX = pickerX + PICKER_SIZE + PICKER_PADDING;
        for (int y = 0; y < PICKER_SIZE; y++) {
            float h = (float) y / PICKER_SIZE * 360f;
            int color = hsvToRgb(h, 1f, 1f);
            context.fill(hueBarX, pickerY + y, hueBarX + HUE_BAR_WIDTH, pickerY + y + 1, color);
        }
        
        // Draw hue selection indicator
        int hueSelY = pickerY + (int)(hue / 360f * PICKER_SIZE);
        context.fill(hueBarX - 2, hueSelY - 1, hueBarX + HUE_BAR_WIDTH + 2, hueSelY + 2, 0xFFFFFFFF);
        
        // Draw current color preview
        int previewX = pickerX;
        int previewY = pickerY + PICKER_SIZE + 5;
        int previewSize = 25;
        context.fill(previewX, previewY, previewX + previewSize, previewY + previewSize, currentColor);
        
        context.drawText(this.textRenderer, "Color", previewX + previewSize + 5, previewY + 8, 0xFFFFFFFF, true);
    }
    
    /**
     * Draw a circle outline
     */
    private void drawCircle(DrawContext context, int cx, int cy, int radius, int color) {
        for (int angle = 0; angle < 360; angle += 10) {
            double rad = Math.toRadians(angle);
            int x = cx + (int)(Math.cos(rad) * radius);
            int y = cy + (int)(Math.sin(rad) * radius);
            context.fill(x, y, x + 1, y + 1, color);
        }
    }
    
    /**
     * Convert HSV to RGB color (ARGB format)
     */
    private int hsvToRgb(float h, float s, float v) {
        // Use Java's built-in method which returns ARGB
        int rgb = java.awt.Color.HSBtoRGB(h / 360f, s, v);
        return rgb | 0xFF000000; // Ensure full alpha
    }
    
    /**
     * Update current color from HSV values
     */
    private void updateColorFromHSV() {
        currentColor = hsvToRgb(hue, saturation, value);
    }
    
    /**
     * Render instructions text
     */
    private void renderInstructions(DrawContext context) {
        int instructionsY = 10;
        context.drawText(this.textRenderer, "Left Click & Drag: Draw", 10, instructionsY, 0xFFFFFFFF, true);
        context.drawText(this.textRenderer, "C: Clear Drawing", 10, instructionsY + 12, 0xFFFFFFFF, true);
        context.drawText(this.textRenderer, "ESC: Close (drawing persists on HUD)", 10, instructionsY + 24, 0xFFFFFFFF, true);
        context.drawText(this.textRenderer, "Brush Size: " + brushThickness + " (Scroll to change)", 10, instructionsY + 36, 0xFFFFFFFF, true);
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            int pickerX = PICKER_PADDING;
            int pickerY = this.height - PICKER_SIZE - PICKER_PADDING - 35;
            int hueBarX = pickerX + PICKER_SIZE + PICKER_PADDING;
            
            // Check if clicking on Clear button
            int clearButtonX = pickerX;
            int clearButtonY = pickerY - 25;
            int clearButtonWidth = 50;
            int clearButtonHeight = 18;
            
            if (mouseX >= clearButtonX && mouseX <= clearButtonX + clearButtonWidth &&
                mouseY >= clearButtonY && mouseY <= clearButtonY + clearButtonHeight) {
                paintModule.clearDrawing();
                return true;
            }
            
            // Check if clicking on SV square
            if (mouseX >= pickerX && mouseX <= pickerX + PICKER_SIZE &&
                mouseY >= pickerY && mouseY <= pickerY + PICKER_SIZE) {
                isDraggingSV = true;
                updateSVFromMouse(mouseX, mouseY);
                return true;
            }
            
            // Check if clicking on hue bar
            if (mouseX >= hueBarX && mouseX <= hueBarX + HUE_BAR_WIDTH &&
                mouseY >= pickerY && mouseY <= pickerY + PICKER_SIZE) {
                isDraggingHue = true;
                updateHueFromMouse(mouseY);
                return true;
            }
            
            // Otherwise start drawing (anywhere on screen)
            isDrawing = true;
            currentStroke = new PaintModule.DrawStroke(currentColor, brushThickness);
            
            // Add first point (relative to center of screen where canvas would be)
            int canvasRelativeX = (int) (mouseX - canvasX);
            int canvasRelativeY = (int) (mouseY - canvasY);
            currentStroke.addPoint(canvasRelativeX, canvasRelativeY);
            
            return true;
        }
        
        return super.mouseClicked(mouseX, mouseY, button);
    }
    
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            isDraggingSV = false;
            isDraggingHue = false;
            
            if (isDrawing) {
                isDrawing = false;
                
                // Finalize the stroke
                if (currentStroke != null && !currentStroke.points.isEmpty()) {
                    paintModule.addStroke(currentStroke);
                    currentStroke = null;
                }
                
                return true;
            }
        }
        
        return super.mouseReleased(mouseX, mouseY, button);
    }
    
    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        // Handle color picker dragging
        if (isDraggingSV) {
            updateSVFromMouse(mouseX, mouseY);
        }
        
        if (isDraggingHue) {
            updateHueFromMouse(mouseY);
        }
        
        // Handle drawing (anywhere on screen now)
        if (isDrawing && currentStroke != null) {
            int canvasRelativeX = (int) (mouseX - canvasX);
            int canvasRelativeY = (int) (mouseY - canvasY);
            
            // Add point to current stroke
            currentStroke.addPoint(canvasRelativeX, canvasRelativeY);
            
            // Immediately render to texture for real-time feedback
            if (currentStroke.points.size() >= 2) {
                paintModule.addStroke(new PaintModule.DrawStroke(currentColor, brushThickness) {{
                    int size = currentStroke.points.size();
                    addPoint(currentStroke.points.get(size - 2).x, currentStroke.points.get(size - 2).y);
                    addPoint(currentStroke.points.get(size - 1).x, currentStroke.points.get(size - 1).y);
                }});
            }
        }
        
        super.mouseMoved(mouseX, mouseY);
    }
    
    /**
     * Update saturation and value from mouse position
     */
    private void updateSVFromMouse(double mouseX, double mouseY) {
        int pickerX = PICKER_PADDING;
        int pickerY = this.height - PICKER_SIZE - PICKER_PADDING - 35;
        
        saturation = Math.max(0f, Math.min(1f, (float)(mouseX - pickerX) / PICKER_SIZE));
        value = Math.max(0f, Math.min(1f, 1f - (float)(mouseY - pickerY) / PICKER_SIZE));
        updateColorFromHSV();
    }
    
    /**
     * Update hue from mouse position
     */
    private void updateHueFromMouse(double mouseY) {
        int pickerY = this.height - PICKER_SIZE - PICKER_PADDING - 35;
        
        hue = Math.max(0f, Math.min(360f, (float)(mouseY - pickerY) / PICKER_SIZE * 360f));
        updateColorFromHSV();
    }
    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        // Adjust brush thickness with scroll wheel
        if (verticalAmount > 0) {
            brushThickness = Math.min(20, brushThickness + 1);
        } else if (verticalAmount < 0) {
            brushThickness = Math.max(1, brushThickness - 1);
        }
        
        return true;
    }
    
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Clear drawing with C key
        if (keyCode == GLFW.GLFW_KEY_C) {
            paintModule.clearDrawing();
            return true;
        }
        
        // Close screen with ESC
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            this.close();
            return true;
        }
        
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    
    @Override
    public boolean shouldPause() {
        return false; // Don't pause the game
    }
    
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Don't render any background - keep it transparent so game is visible
        // This also prevents MainMenu's snow particles from showing
    }
}
