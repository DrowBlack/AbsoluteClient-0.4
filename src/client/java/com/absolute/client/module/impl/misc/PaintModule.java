package com.absolute.client.module.impl.misc;

import com.absolute.client.mixin.invoker.NativeImageInvoker;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.ui.paint.PaintScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Paint Module - Allows players to draw on their HUD
 * Opens a custom drawing screen and persists the drawing as a HUD overlay
 */
public class PaintModule extends Module {
    
    private static PaintModule INSTANCE;
    
    // Drawing data storage
    private final List<DrawStroke> strokes = new ArrayList<>();
    private NativeImage drawingImage;
    private NativeImageBackedTexture drawingTexture;
    private Identifier drawingTextureId;
    private boolean textureNeedsUpdate = false;
    
    // Drawing canvas dimensions
    private static final int CANVAS_WIDTH = 800;
    private static final int CANVAS_HEIGHT = 600;
    
    public PaintModule() {
        super("Paint", "Draw on your HUD", Category.CLIENT, GLFW.GLFW_KEY_UNKNOWN);
        INSTANCE = this;
    }
    
    public static PaintModule getInstance() {
        return INSTANCE;
    }
    
    @Override
    public void onEnable() {
        // Initialize drawing resources if needed
        if (drawingImage == null) {
            initializeDrawing();
        }
        
        // Open the paint screen
        if (mc.player != null) {
            mc.setScreen(new PaintScreen(this));
        }
    }
    
    @Override
    public void onDisable() {
        // Keep the drawing but close any open screen
        if (mc.currentScreen instanceof PaintScreen) {
            mc.setScreen(null);
        }
    }
    
    /**
     * Initialize the drawing canvas and texture
     */
    private void initializeDrawing() {
        drawingImage = new NativeImage(CANVAS_WIDTH, CANVAS_HEIGHT, true);
        
        // Fill with transparent pixels
        for (int x = 0; x < CANVAS_WIDTH; x++) {
            for (int y = 0; y < CANVAS_HEIGHT; y++) {
                ((NativeImageInvoker) (Object) drawingImage).invokeSetColor(x, y, 0x00000000);
            }
        }
        
        drawingTexture = new NativeImageBackedTexture(drawingImage);
        drawingTextureId = Identifier.of("absolute", "paint_canvas");
        mc.getTextureManager().registerTexture(drawingTextureId, drawingTexture);
    }
    
    /**
     * Add a stroke to the drawing
     */
    public void addStroke(DrawStroke stroke) {
        strokes.add(stroke);
        renderStrokeToTexture(stroke);
        textureNeedsUpdate = true;
    }
    
    /**
     * Render a stroke directly to the texture
     */
    private void renderStrokeToTexture(DrawStroke stroke) {
        if (drawingImage == null) return;
        
        for (int i = 0; i < stroke.points.size() - 1; i++) {
            Point p1 = stroke.points.get(i);
            Point p2 = stroke.points.get(i + 1);
            drawLine(p1.x, p1.y, p2.x, p2.y, stroke.color, stroke.thickness);
        }
    }
    
    /**
     * Draw a line on the canvas using Bresenham's algorithm
     */
    private void drawLine(int x0, int y0, int x1, int y1, int color, int thickness) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;
        
        while (true) {
            drawThickPixel(x0, y0, color, thickness);
            
            if (x0 == x1 && y0 == y1) break;
            
            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x0 += sx;
            }
            if (e2 < dx) {
                err += dx;
                y0 += sy;
            }
        }
    }
    
    /**
     * Draw a thick pixel (circle) at the given position
     */
    private void drawThickPixel(int cx, int cy, int color, int thickness) {
        int radius = thickness / 2;
        // Convert ARGB to ABGR for NativeImage
        int abgrColor = argbToAbgr(color);
        
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                if (x * x + y * y <= radius * radius) {
                    int px = cx + x;
                    int py = cy + y;
                    if (px >= 0 && px < CANVAS_WIDTH && py >= 0 && py < CANVAS_HEIGHT) {
                        ((NativeImageInvoker) (Object) drawingImage).invokeSetColor(px, py, abgrColor);
                    }
                }
            }
        }
    }
    
    /**
     * Convert ARGB to ABGR format for NativeImage
     */
    private int argbToAbgr(int argb) {
        int a = (argb >> 24) & 0xFF;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        return (a << 24) | (b << 16) | (g << 8) | r;
    }
    
    /**
     * Clear the entire drawing
     */
    public void clearDrawing() {
        strokes.clear();
        if (drawingImage != null) {
            for (int x = 0; x < CANVAS_WIDTH; x++) {
                for (int y = 0; y < CANVAS_HEIGHT; y++) {
                    ((NativeImageInvoker) (Object) drawingImage).invokeSetColor(x, y, 0x00000000);
                }
            }
            textureNeedsUpdate = true;
        }
    }
    
    /**
     * Render the drawing on the HUD
     */
    public void renderOnHud(DrawContext context, int screenWidth, int screenHeight) {
        if (!isEnabled() || drawingTextureId == null) return;
        
        // Update texture if needed
        if (textureNeedsUpdate && drawingTexture != null) {
            drawingTexture.upload();
            textureNeedsUpdate = false;
        }
        
        // Render the drawing texture on the HUD
        // Position it in the center of the screen
        int x = (screenWidth - CANVAS_WIDTH) / 2;
        int y = (screenHeight - CANVAS_HEIGHT) / 2;
        
        // Use the proper drawTexture method with RenderLayer
        context.drawTexture(
            identifier -> net.minecraft.client.render.RenderLayer.getGuiTexturedOverlay(identifier),
            drawingTextureId,
            x, y,
            0.0f, 0.0f,
            CANVAS_WIDTH, CANVAS_HEIGHT,
            CANVAS_WIDTH, CANVAS_HEIGHT
        );
    }
    
    public int getCanvasWidth() {
        return CANVAS_WIDTH;
    }
    
    public int getCanvasHeight() {
        return CANVAS_HEIGHT;
    }
    
    /**
     * Represents a single drawing stroke
     */
    public static class DrawStroke {
        public final List<Point> points = new ArrayList<>();
        public final int color;
        public final int thickness;
        
        public DrawStroke(int color, int thickness) {
            this.color = color;
            this.thickness = thickness;
        }
        
        public void addPoint(int x, int y) {
            points.add(new Point(x, y));
        }
    }
    
    /**
     * Represents a point in 2D space
     */
    public static class Point {
        public final int x;
        public final int y;
        
        public Point(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }
}
