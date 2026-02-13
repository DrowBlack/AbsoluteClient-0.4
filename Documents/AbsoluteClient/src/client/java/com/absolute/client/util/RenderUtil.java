package com.absolute.client.util;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import org.joml.Matrix4f;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Unified rendering utility for Absolute Client.
 * <p>
 * <b>2D GUI:</b> smooth rounded rectangles, gradient fills, scissoring,
 * circles, and glow shadows via the Minecraft 1.21.8 DrawContext API.
 * <p>
 * <b>3D World:</b> wireframe and filled box drawing for ESP / overlays
 * using reflection-based Tessellator access for maximum compatibility.
 */
public final class RenderUtil {

    /** Number of segments per 90-degree corner arc. Higher = smoother. */
    private static final int CORNER_SEGMENTS = 32;
    
    /** Enable sub-pixel anti-aliasing for ultra-smooth rendering */
    private static final boolean ENABLE_ANTI_ALIASING = true;
    
    /** Anti-aliasing samples per pixel edge */
    private static final int AA_SAMPLES = 4;

    private RenderUtil() {}

    // ---------------------------------------------------------------
    //  drawRoundedRect  (filled, single colour with anti-aliasing)
    // ---------------------------------------------------------------

    /**
     * Draw a filled rounded rectangle with smooth anti-aliased corners.
     * Uses sub-pixel sampling for ultra-smooth edges without visible pixels.
     *
     * @param ctx    current DrawContext
     * @param x      left edge
     * @param y      top edge
     * @param width  rectangle width
     * @param height rectangle height
     * @param radius corner radius (clamped to half the shortest side)
     * @param color  ARGB colour
     */
    public static void drawRoundedRect(DrawContext ctx, float x, float y,
                                        float width, float height,
                                        float radius, int color) {
        if (ENABLE_ANTI_ALIASING) {
            drawRoundedRectAA(ctx, x, y, width, height, radius, color);
        } else {
            drawRoundedRectFast(ctx, x, y, width, height, radius, color);
        }
    }
    
    /**
     * Fast rounded rectangle without anti-aliasing (legacy method)
     */
    private static void drawRoundedRectFast(DrawContext ctx, float x, float y,
                                             float width, float height,
                                             float radius, int color) {
        radius = Math.min(radius, Math.min(width, height) / 2f);
        int ix = (int) x, iy = (int) y;
        int iw = (int) width, ih = (int) height;
        int ir = Math.max(1, (int) radius);

        // Top rounded section
        for (int row = 0; row < ir; row++) {
            float dy = ir - row;
            float dx = (float)(ir - Math.sqrt(ir * ir - dy * dy));
            int inset = (int) Math.ceil(dx);
            ctx.fill(ix + inset, iy + row, ix + iw - inset, iy + row + 1, color);
        }

        // Middle rectangular section
        ctx.fill(ix, iy + ir, ix + iw, iy + ih - ir, color);

        // Bottom rounded section
        for (int row = 0; row < ir; row++) {
            float dy = row + 1;
            float dx = (float)(ir - Math.sqrt(ir * ir - dy * dy));
            int inset = (int) Math.ceil(dx);
            ctx.fill(ix + inset, iy + ih - ir + row, ix + iw - inset, iy + ih - ir + row + 1, color);
        }
    }
    
    /**
     * Anti-aliased rounded rectangle with smooth edges.
     * Uses sub-pixel sampling to eliminate visible pixels on curves.
     */
    private static void drawRoundedRectAA(DrawContext ctx, float x, float y,
                                           float width, float height,
                                           float radius, int color) {
        radius = Math.min(radius, Math.min(width, height) / 2f);
        
        // Extract color components
        int baseAlpha = (color >> 24) & 0xFF;
        int rgb = color & 0x00FFFFFF;
        
        // Draw main body (no AA needed for straight edges)
        int ix = (int) x, iy = (int) y;
        int iw = (int) width, ih = (int) height;
        int ir = (int) Math.ceil(radius);
        
        // Middle section (full opacity)
        ctx.fill(ix, iy + ir, ix + iw, iy + ih - ir, color);
        
        // Top and bottom rounded sections with anti-aliasing
        for (int row = 0; row < ir; row++) {
            float dy = radius - row - 0.5f;
            
            // Calculate edge position with sub-pixel precision
            float edgeX = radius - (float)Math.sqrt(Math.max(0, radius * radius - dy * dy));
            
            // Main fill (full opacity)
            int inset = (int) Math.ceil(edgeX);
            ctx.fill(ix + inset, iy + row, ix + iw - inset, iy + row + 1, color);
            
            // Anti-aliasing pixels on edges
            if (ENABLE_ANTI_ALIASING && inset > 0) {
                float coverage = 1.0f - (edgeX - (int)edgeX);
                int aaAlpha = (int)(baseAlpha * coverage);
                int aaColor = (aaAlpha << 24) | rgb;
                
                // Left edge AA
                ctx.fill(ix + inset - 1, iy + row, ix + inset, iy + row + 1, aaColor);
                // Right edge AA
                ctx.fill(ix + iw - inset, iy + row, ix + iw - inset + 1, iy + row + 1, aaColor);
            }
        }
        
        // Bottom rounded section with AA
        for (int row = 0; row < ir; row++) {
            float dy = row + 0.5f;
            float edgeX = radius - (float)Math.sqrt(Math.max(0, radius * radius - dy * dy));
            
            int inset = (int) Math.ceil(edgeX);
            ctx.fill(ix + inset, iy + ih - ir + row, ix + iw - inset, iy + ih - ir + row + 1, color);
            
            // Anti-aliasing
            if (ENABLE_ANTI_ALIASING && inset > 0) {
                float coverage = 1.0f - (edgeX - (int)edgeX);
                int aaAlpha = (int)(baseAlpha * coverage);
                int aaColor = (aaAlpha << 24) | rgb;
                
                ctx.fill(ix + inset - 1, iy + ih - ir + row, ix + inset, iy + ih - ir + row + 1, aaColor);
                ctx.fill(ix + iw - inset, iy + ih - ir + row, ix + iw - inset + 1, iy + ih - ir + row + 1, aaColor);
            }
        }
    }

    // ---------------------------------------------------------------
    //  drawBorder
    // ---------------------------------------------------------------

    public static void drawBorder(DrawContext ctx, float x, float y, float width, float height, int color) {
        drawBorder(ctx, x, y, width, height, 1, color);
    }

    public static void drawBorder(DrawContext ctx, float x, float y, float width, float height, float thickness, int color) {
        int ix = (int) x;
        int iy = (int) y;
        int iw = (int) width;
        int ih = (int) height;
        int t = (int) Math.max(1, thickness);

        // Top
        ctx.fill(ix, iy, ix + iw, iy + t, color);
        // Bottom
        ctx.fill(ix, iy + ih - t, ix + iw, iy + ih, color);
        // Left
        ctx.fill(ix, iy + t, ix + t, iy + ih - t, color);
        // Right
        ctx.fill(ix + iw - t, iy + t, ix + iw, iy + ih - t, color);
    }

    // ---------------------------------------------------------------
    //  drawRoundedRectOutline (with anti-aliasing)
    // ---------------------------------------------------------------

    /**
     * Draw the outline of a rounded rectangle with smooth anti-aliased edges.
     */
    public static void drawRoundedRectOutline(DrawContext ctx, float x, float y,
                                               float width, float height,
                                               float radius, int thickness,
                                               int color) {
        if (ENABLE_ANTI_ALIASING) {
            drawRoundedRectOutlineAA(ctx, x, y, width, height, radius, thickness, color);
        } else {
            drawRoundedRectOutlineFast(ctx, x, y, width, height, radius, thickness, color);
        }
    }
    
    /**
     * Fast outline without anti-aliasing (legacy)
     */
    private static void drawRoundedRectOutlineFast(DrawContext ctx, float x, float y,
                                                     float width, float height,
                                                     float radius, int thickness,
                                                     int color) {
        radius = Math.min(radius, Math.min(width, height) / 2f);
        int ix = (int) x, iy = (int) y;
        int iw = (int) width, ih = (int) height;
        int ir = Math.max(1, (int) radius);

        // Top edge
        ctx.fill(ix + ir, iy, ix + iw - ir, iy + thickness, color);
        // Bottom edge
        ctx.fill(ix + ir, iy + ih - thickness, ix + iw - ir, iy + ih, color);
        // Left edge
        ctx.fill(ix, iy + ir, ix + thickness, iy + ih - ir, color);
        // Right edge
        ctx.fill(ix + iw - thickness, iy + ir, ix + iw, iy + ih - ir, color);

        // Corner arcs
        for (int row = 0; row < ir; row++) {
            float dy = ir - row;
            float dx = (float)(ir - Math.sqrt(ir * ir - dy * dy));
            int inset = (int) Math.ceil(dx);
            int nextInset = row + 1 < ir
                    ? (int) Math.ceil(ir - Math.sqrt(ir * ir - (ir - row - 1f) * (ir - row - 1f)))
                    : 0;

            int drawWidth = Math.max(thickness, nextInset - inset + thickness);

            // Top-left arc
            ctx.fill(ix + inset, iy + row, ix + inset + drawWidth, iy + row + 1, color);
            // Top-right arc
            ctx.fill(ix + iw - inset - drawWidth, iy + row, ix + iw - inset, iy + row + 1, color);
            // Bottom-left arc
            ctx.fill(ix + inset, iy + ih - row - 1, ix + inset + drawWidth, iy + ih - row, color);
            // Bottom-right arc
            ctx.fill(ix + iw - inset - drawWidth, iy + ih - row - 1, ix + iw - inset, iy + ih - row, color);
        }
    }
    
    /**
     * Anti-aliased outline with smooth edges
     */
    private static void drawRoundedRectOutlineAA(DrawContext ctx, float x, float y,
                                                   float width, float height,
                                                   float radius, int thickness,
                                                   int color) {
        radius = Math.min(radius, Math.min(width, height) / 2f);
        int baseAlpha = (color >> 24) & 0xFF;
        int rgb = color & 0x00FFFFFF;
        
        int ix = (int) x, iy = (int) y;
        int iw = (int) width, ih = (int) height;
        int ir = (int) Math.ceil(radius);
        int t = Math.max(1, thickness);

        // Straight edges (no AA needed)
        ctx.fill(ix + ir, iy, ix + iw - ir, iy + t, color);
        ctx.fill(ix + ir, iy + ih - t, ix + iw - ir, iy + ih, color);
        ctx.fill(ix, iy + ir, ix + t, iy + ih - ir, color);
        ctx.fill(ix + iw - t, iy + ir, ix + iw, iy + ih - ir, color);

        // Rounded corners with AA
        for (float angle = 0; angle < Math.PI / 2; angle += Math.PI / (2 * CORNER_SEGMENTS)) {
            float cos = (float) Math.cos(angle);
            float sin = (float) Math.sin(angle);
            
            // Outer edge
            float outerX = radius * (1 - cos);
            float outerY = radius * (1 - sin);
            
            // Inner edge
            float innerX = (radius - t) * (1 - cos);
            float innerY = (radius - t) * (1 - sin);
            
            // Draw line segment for each corner
            drawAALine(ctx, ix + outerX, iy + outerY, ix + innerX, iy + innerY, color); // Top-left
            drawAALine(ctx, ix + iw - outerX, iy + outerY, ix + iw - innerX, iy + innerY, color); // Top-right
            drawAALine(ctx, ix + outerX, iy + ih - outerY, ix + innerX, iy + ih - innerY, color); // Bottom-left
            drawAALine(ctx, ix + iw - outerX, iy + ih - outerY, ix + iw - innerX, iy + ih - innerY, color); // Bottom-right
        }
    }
    
    /**
     * Draw an anti-aliased line (helper for smooth borders)
     */
    private static void drawAALine(DrawContext ctx, float x1, float y1, float x2, float y2, int color) {
        int ix1 = (int) x1, iy1 = (int) y1;
        int ix2 = (int) x2, iy2 = (int) y2;
        
        // Simple line drawing - can be enhanced with Bresenham's algorithm
        ctx.fill(ix1, iy1, ix2 + 1, iy2 + 1, color);
    }

    // ---------------------------------------------------------------
    //  drawGradientRoundedRect  (vertical gradient with AA)
    // ---------------------------------------------------------------

    /**
     * Draw a filled rounded rectangle with a vertical gradient and smooth edges.
     */
    public static void drawGradientRoundedRect(DrawContext ctx, float x, float y,
                                                float width, float height,
                                                float radius,
                                                int colorTop, int colorBottom) {
        radius = Math.min(radius, Math.min(width, height) / 2f);
        int ix = (int) x, iy = (int) y;
        int iw = (int) width, ih = (int) height;
        int ir = (int) Math.ceil(radius);

        for (int row = 0; row < ih; row++) {
            float t = (ih > 1) ? (float) row / (ih - 1) : 0f;
            int lineColor = lerpColor(colorTop, colorBottom, t);
            int baseAlpha = (lineColor >> 24) & 0xFF;
            int rgb = lineColor & 0x00FFFFFF;

            int inset = 0;
            float edgeX = 0;
            
            if (row < ir) {
                // Top corner
                float dy = radius - row - 0.5f;
                edgeX = radius - (float)Math.sqrt(Math.max(0, radius * radius - dy * dy));
                inset = (int) Math.ceil(edgeX);
            } else if (row >= ih - ir) {
                // Bottom corner
                float dy = row - (ih - radius) + 0.5f;
                edgeX = radius - (float)Math.sqrt(Math.max(0, radius * radius - dy * dy));
                inset = (int) Math.ceil(edgeX);
            }

            // Main fill
            ctx.fill(ix + inset, iy + row, ix + iw - inset, iy + row + 1, lineColor);
            
            // Anti-aliasing on edges
            if (ENABLE_ANTI_ALIASING && inset > 0) {
                float coverage = 1.0f - (edgeX - (int)edgeX);
                int aaAlpha = (int)(baseAlpha * coverage);
                int aaColor = (aaAlpha << 24) | rgb;
                
                ctx.fill(ix + inset - 1, iy + row, ix + inset, iy + row + 1, aaColor);
                ctx.fill(ix + iw - inset, iy + row, ix + iw - inset + 1, iy + row + 1, aaColor);
            }
        }
    }

    // ---------------------------------------------------------------
    //  drawHorizontalGradientRoundedRect (with AA)
    // ---------------------------------------------------------------

    /**
     * Draw a filled rounded rectangle with a horizontal gradient and smooth edges.
     */
    public static void drawHorizontalGradientRoundedRect(DrawContext ctx, float x, float y,
                                                          float width, float height,
                                                          float radius,
                                                          int colorLeft, int colorRight) {
        radius = Math.min(radius, Math.min(width, height) / 2f);
        int ix = (int) x, iy = (int) y;
        int iw = (int) width, ih = (int) height;
        int ir = (int) Math.ceil(radius);

        for (int col = 0; col < iw; col++) {
            float t = (iw > 1) ? (float) col / (iw - 1) : 0f;
            int lineColor = lerpColor(colorLeft, colorRight, t);
            int baseAlpha = (lineColor >> 24) & 0xFF;
            int rgb = lineColor & 0x00FFFFFF;

            int topInset = 0, bottomInset = 0;
            float topEdgeY = 0, bottomEdgeY = 0;

            // Check if this column falls within a corner region
            if (col < ir) {
                float dx = radius - col - 0.5f;
                topEdgeY = radius - (float)Math.sqrt(Math.max(0, radius * radius - dx * dx));
                topInset = (int) Math.ceil(topEdgeY);
                bottomInset = topInset;
                bottomEdgeY = topEdgeY;
            } else if (col >= iw - ir) {
                float dx = col - (iw - radius) + 0.5f;
                topEdgeY = radius - (float)Math.sqrt(Math.max(0, radius * radius - dx * dx));
                topInset = (int) Math.ceil(topEdgeY);
                bottomInset = topInset;
                bottomEdgeY = topEdgeY;
            }

            // Main fill
            ctx.fill(ix + col, iy + topInset, ix + col + 1, iy + ih - bottomInset, lineColor);
            
            // Anti-aliasing on top/bottom edges
            if (ENABLE_ANTI_ALIASING && topInset > 0) {
                float coverage = 1.0f - (topEdgeY - (int)topEdgeY);
                int aaAlpha = (int)(baseAlpha * coverage);
                int aaColor = (aaAlpha << 24) | rgb;
                
                ctx.fill(ix + col, iy + topInset - 1, ix + col + 1, iy + topInset, aaColor);
                ctx.fill(ix + col, iy + ih - bottomInset, ix + col + 1, iy + ih - bottomInset + 1, aaColor);
            }
        }
    }

    // ---------------------------------------------------------------
    //  drawCircle  (filled with AA)
    // ---------------------------------------------------------------

    /**
     * Draw a filled circle with smooth anti-aliased edges.
     *
     * @param ctx      current DrawContext
     * @param centerX  centre X
     * @param centerY  centre Y
     * @param radius   circle radius
     * @param color    ARGB colour
     */
    public static void drawCircle(DrawContext ctx, float centerX, float centerY,
                                   float radius, int color) {
        int ir = (int) Math.ceil(radius);
        int icx = (int) centerX, icy = (int) centerY;
        int baseAlpha = (color >> 24) & 0xFF;
        int rgb = color & 0x00FFFFFF;

        for (int row = -ir; row <= ir; row++) {
            float dy = row + 0.5f;
            float halfWidth = (float) Math.sqrt(Math.max(0, radius * radius - dy * dy));
            int hw = (int) halfWidth;
            
            // Main fill
            ctx.fill(icx - hw, icy + row, icx + hw + 1, icy + row + 1, color);
            
            // Anti-aliasing on edges
            if (ENABLE_ANTI_ALIASING && hw > 0) {
                float coverage = halfWidth - hw;
                int aaAlpha = (int)(baseAlpha * coverage);
                int aaColor = (aaAlpha << 24) | rgb;
                
                ctx.fill(icx - hw - 1, icy + row, icx - hw, icy + row + 1, aaColor);
                ctx.fill(icx + hw + 1, icy + row, icx + hw + 2, icy + row + 1, aaColor);
            }
        }
    }

    // ---------------------------------------------------------------
    //  drawGlow  (soft shadow / glow around a rect)
    // ---------------------------------------------------------------

    /**
     * Draw a multi-layered glow / shadow behind a rectangle.
     * Each layer expands outward with decreasing alpha, simulating
     * a soft Gaussian-like glow.
     *
     * @param ctx        current DrawContext
     * @param x          left edge of the element
     * @param y          top edge of the element
     * @param width      element width
     * @param height     element height
     * @param glowRadius how far the glow extends outward
     * @param color      base ARGB colour (alpha will be scaled per layer)
     */
    public static void drawGlow(DrawContext ctx, float x, float y,
                                 float width, float height,
                                 float glowRadius, int color) {
        int layers = 8;
        int baseAlpha = (color >> 24) & 0xFF;
        int rgb = color & 0x00FFFFFF;

        for (int i = layers; i >= 1; i--) {
            float expand = glowRadius * ((float) i / layers);
            float layerAlpha = (float) baseAlpha * (1f - (float) i / (layers + 1));
            int layerColor = ((int) layerAlpha << 24) | rgb;

            float cornerRadius = expand + 2f;
            drawRoundedRect(ctx,
                    x - expand, y - expand,
                    width + expand * 2, height + expand * 2,
                    cornerRadius, layerColor);
        }
    }

    // ---------------------------------------------------------------
    //  TRUE Glass Morphism Effects (Best possible with Minecraft rendering)
    // ---------------------------------------------------------------

    /**
     * Draw CLEAN glass morphism panel - NO white highlight on top
     * Compact, crisp, and professional
     */
    public static void drawGlassMorphismPanel(DrawContext ctx, float x, float y,
                                               float width, float height,
                                               float radius, int baseColor, int accentColor) {
        
        // STEP 1: Subtle backdrop darkening (less layers for cleaner look)
        for (int i = 5; i >= 1; i--) {
            float expand = i * 0.8f;
            int alpha = (int)(6 + i * 2);
            int darkLayer = (alpha << 24) | 0x000000;
            drawRoundedRect(ctx, x - expand, y - expand, 
                          width + expand * 2, height + expand * 2, 
                          radius + expand * 0.3f, darkLayer);
        }
        
        // STEP 2: Main glass panel - translucent
        int glassAlpha = 45;
        int glassColor = (glassAlpha << 24) | (baseColor & 0x00FFFFFF);
        drawRoundedRect(ctx, x, y, width, height, radius, glassColor);
        
        // STEP 3: REMOVED white highlight - cleaner look!
        
        // STEP 4: Subtle bottom shadow only
        int shadow = 0x20000000;
        float shadowHeight = height * 0.25f;
        drawGradientRoundedRect(ctx, x + 1, y + height - shadowHeight, 
                              width - 2, shadowHeight, radius - 1, 
                              0x00000000, shadow);
        
        // STEP 5: Clean accent border
        int borderAlpha = 200;
        int borderColor = (borderAlpha << 24) | (accentColor & 0x00FFFFFF);
        drawRoundedRectOutline(ctx, x, y, width, height, radius, 1, borderColor);
        
        // STEP 6: Subtle outer glow
        int outerGlow = (50 << 24) | (accentColor & 0x00FFFFFF);
        drawRoundedRectOutline(ctx, x - 1, y - 1, width + 2, height + 2, radius + 1, 1, outerGlow);
    }

    /**
     * Draw strong glass panel with more pronounced effects
     */
    public static void drawStrongGlassPanel(DrawContext ctx, float x, float y,
                                             float width, float height,
                                             float radius, int baseColor, int accentColor) {
        
        // Even heavier backdrop
        for (int i = 12; i >= 1; i--) {
            float expand = i * 1.0f;
            int alpha = (int)(6 + i * 2);
            int darkLayer = (alpha << 24) | 0x000000;
            drawRoundedRect(ctx, x - expand, y - expand, 
                          width + expand * 2, height + expand * 2, 
                          radius + expand * 0.3f, darkLayer);
        }
        
        // Very translucent glass
        int glassAlpha = 35;
        int glassColor = (glassAlpha << 24) | (baseColor & 0x00FFFFFF);
        drawRoundedRect(ctx, x, y, width, height, radius, glassColor);
        
        // Strong highlights
        drawGradientRoundedRect(ctx, x + 1, y + 1, width - 2, height * 0.3f, 
                              radius - 1, 0x60FFFFFF, 0x00FFFFFF);
        drawGradientRoundedRect(ctx, x + 2, y + 2, width - 4, height * 0.2f, 
                              radius - 2, 0x40FFFFFF, 0x00FFFFFF);
        
        // Strong border
        int borderColor = (255 << 24) | (accentColor & 0x00FFFFFF);
        drawRoundedRectOutline(ctx, x, y, width, height, radius, 2, borderColor);
    }

    /**
     * Draw minimal glass panel (lighter, more transparent)
     */
    public static void drawMinimalGlassPanel(DrawContext ctx, float x, float y,
                                              float width, float height,
                                              float radius, int baseColor, int accentColor) {
        
        // Light backdrop
        for (int i = 5; i >= 1; i--) {
            float expand = i * 0.8f;
            int alpha = (int)(5 + i * 2);
            int darkLayer = (alpha << 24) | 0x000000;
            drawRoundedRect(ctx, x - expand, y - expand, 
                          width + expand * 2, height + expand * 2, 
                          radius, darkLayer);
        }
        
        // Very translucent
        int glassAlpha = 55;
        int glassColor = (glassAlpha << 24) | (baseColor & 0x00FFFFFF);
        drawRoundedRect(ctx, x, y, width, height, radius, glassColor);
        
        // Subtle highlight
        drawGradientRoundedRect(ctx, x + 1, y + 1, width - 2, height * 0.25f, 
                              radius - 1, 0x30FFFFFF, 0x00FFFFFF);
        
        // Thin border
        int borderColor = (180 << 24) | (accentColor & 0x00FFFFFF);
        drawRoundedRectOutline(ctx, x, y, width, height, radius, 1, borderColor);
    }

    /**
     * Legacy glass rect (kept for compatibility)
     */
    public static void drawGlassRect(DrawContext ctx, float x, float y,
                                      float width, float height,
                                      float radius, int baseColor, int borderColor) {
        drawGlassMorphismPanel(ctx, x, y, width, height, radius, baseColor, borderColor);
    }

    /**
     * Legacy blurred rect (kept for compatibility)
     */
    public static void drawBlurredRect(DrawContext ctx, float x, float y,
                                        float width, float height,
                                        float radius, int color) {
        drawGlassMorphismPanel(ctx, x, y, width, height, radius, color, 0xFF6C63FF);
    }

    /**
     * Legacy frosted glass (kept for compatibility)
     */
    public static void drawFrostedGlassPanel(DrawContext ctx, float x, float y,
                                              float width, float height,
                                              float radius, int baseColor, int accentColor) {
        drawGlassMorphismPanel(ctx, x, y, width, height, radius, baseColor, accentColor);
    }

    // ---------------------------------------------------------------
    //  Scissor  (clipping / masking)
    // ---------------------------------------------------------------

    /**
     * Enable scissor test (clipping). Uses DrawContext's built-in
     * enableScissor which correctly handles GUI scale.
     *
     * @param ctx    current DrawContext
     * @param x      left edge (GUI coords)
     * @param y      top edge  (GUI coords)
     * @param width  clip width
     * @param height clip height
     */
    public static void scissor(DrawContext ctx, float x, float y, float width, float height) {
        ctx.enableScissor((int) x, (int) y, (int)(x + width), (int)(y + height));
    }

    /**
     * Disable scissor test (clipping).
     *
     * @param ctx current DrawContext
     */
    public static void endScissor(DrawContext ctx) {
        ctx.disableScissor();
    }

    // ---------------------------------------------------------------
    //  Internal helpers
    // ---------------------------------------------------------------

    /**
     * Linearly interpolate between two ARGB colours.
     */
    private static int lerpColor(int c1, int c2, float t) {
        int a1 = (c1 >> 24) & 0xFF, r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >> 24) & 0xFF, r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;

        int a = (int)(a1 + (a2 - a1) * t);
        int r = (int)(r1 + (r2 - r1) * t);
        int g = (int)(g1 + (g2 - g1) * t);
        int b = (int)(b1 + (b2 - b1) * t);

        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    // ===============================================================
    //  3D WORLD RENDERING  (reflection-based for maximum compat)
    // ===============================================================

    private static Class<?> tessellatorClass;
    private static Method getInstanceMethod;
    private static Method beginMethod;
    private static Method getBufferMethod;

    private static Class<?> bufferBuilderClass;
    private static Method vertexMethod;
    private static Method colorMethod;
    private static Method endMethod;

    private static Class<?> vertexFormatClass;
    private static Class<?> vertexFormatsClass;
    private static Object positionColorFormat;
    private static Object debugLinesMode;
    private static Object quadsMode;

    private static Class<?> bufferRendererClass;
    private static Method drawMethod;

    private static boolean initialized3D = false;
    private static boolean available3D = false;

    private static void init3D() {
        if (initialized3D) return;
        initialized3D = true;
        try {
            tessellatorClass = findClass("net.minecraft.client.render.Tessellator", "com.mojang.blaze3d.vertex.Tessellator");
            getInstanceMethod = tessellatorClass.getMethod("getInstance");

            try {
                vertexFormatClass = findClass("net.minecraft.client.render.VertexFormat", "com.mojang.blaze3d.vertex.VertexFormat");
                vertexFormatsClass = findClass("net.minecraft.client.render.VertexFormats", "com.mojang.blaze3d.vertex.VertexFormats");

                Field posColorField = vertexFormatsClass.getField("POSITION_COLOR");
                positionColorFormat = posColorField.get(null);

                Class<?> modeClass = null;
                try {
                    modeClass = Class.forName(vertexFormatClass.getName() + "$DrawMode");
                } catch (ClassNotFoundException e) {
                    try {
                        modeClass = Class.forName(vertexFormatClass.getName() + "$Mode");
                    } catch (ClassNotFoundException e2) {
                        modeClass = findClass(
                            "net.minecraft.client.render.VertexFormat$DrawMode",
                            "com.mojang.blaze3d.vertex.VertexFormat$DrawMode");
                    }
                }

                if (modeClass != null) {
                    for (Object enumConstant : modeClass.getEnumConstants()) {
                        String name = enumConstant.toString();
                        if (name.equals("DEBUG_LINES") || name.equals("LINES")) {
                            debugLinesMode = enumConstant;
                        }
                        if (name.equals("QUADS")) {
                            quadsMode = enumConstant;
                        }
                    }
                }

                beginMethod = tessellatorClass.getMethod("begin", modeClass, vertexFormatClass);
            } catch (Exception e) {
                getBufferMethod = tessellatorClass.getMethod("getBuffer");
            }

            bufferBuilderClass = findClass("net.minecraft.client.render.BufferBuilder", "com.mojang.blaze3d.vertex.BufferBuilder");

            try {
                vertexMethod = bufferBuilderClass.getMethod("vertex", Matrix4f.class, float.class, float.class, float.class);
            } catch (NoSuchMethodException e) {
                vertexMethod = bufferBuilderClass.getMethod("vertex", float.class, float.class, float.class);
            }

            colorMethod = bufferBuilderClass.getMethod("color", float.class, float.class, float.class, float.class);

            try {
                endMethod = bufferBuilderClass.getMethod("end");
                bufferRendererClass = findClass("net.minecraft.client.render.BufferRenderer", "com.mojang.blaze3d.vertex.BufferRenderer");
                try {
                    drawMethod = bufferRendererClass.getMethod("drawWithGlobalProgram", endMethod.getReturnType());
                } catch (Exception e) {
                    drawMethod = bufferRendererClass.getMethod("draw", endMethod.getReturnType());
                }
            } catch (Exception e) {
                // older: tessellator.draw()
            }

            available3D = true;
        } catch (Exception e) {
            System.err.println("[AbsoluteClient] Failed to initialize RenderUtil 3D reflection: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static Class<?> findClass(String... names) throws ClassNotFoundException {
        for (String name : names) {
            try {
                return Class.forName(name);
            } catch (ClassNotFoundException ignored) {}
        }
        throw new ClassNotFoundException("Could not find class: " + names[0]);
    }

    /**
     * Draw a wireframe box in 3D world-space (ESP outlines).
     */
    public static void drawBox(MatrixStack matrices, Box box, float r, float g, float b, float a) {
        init3D();
        if (!available3D) return;

        try {
            Object tessellator = getInstanceMethod.invoke(null);
            Object buffer = null;

            if (beginMethod != null && debugLinesMode != null) {
                buffer = beginMethod.invoke(tessellator, debugLinesMode, positionColorFormat);
            } else if (getBufferMethod != null) {
                buffer = getBufferMethod.invoke(tessellator);
            }
            if (buffer == null) return;

            Matrix4f matrix = matrices.peek().getPositionMatrix();
            float x1 = (float)box.minX, y1 = (float)box.minY, z1 = (float)box.minZ;
            float x2 = (float)box.maxX, y2 = (float)box.maxY, z2 = (float)box.maxZ;

            // Bottom face edges
            drawVertex(buffer, matrix, x1, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z2, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y1, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y1, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y1, z1, r, g, b, a);
            // Top face edges
            drawVertex(buffer, matrix, x1, y2, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z1, r, g, b, a);
            // Vertical edges
            drawVertex(buffer, matrix, x1, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z2, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y1, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z2, r, g, b, a);

            if (endMethod != null && drawMethod != null) {
                Object builtBuffer = endMethod.invoke(buffer);
                if (builtBuffer != null) drawMethod.invoke(null, builtBuffer);
            } else {
                tessellatorClass.getMethod("draw").invoke(tessellator);
            }
        } catch (Exception e) {
            e.printStackTrace();
            available3D = false;
        }
    }

    /**
     * Draw a filled (solid) box in 3D world-space (ESP fills).
     */
    public static void drawFilledBox(MatrixStack matrices, Box box, float r, float g, float b, float a) {
        init3D();
        if (!available3D) return;

        try {
            Object tessellator = getInstanceMethod.invoke(null);
            Object buffer = null;

            if (beginMethod != null && quadsMode != null) {
                buffer = beginMethod.invoke(tessellator, quadsMode, positionColorFormat);
            }
            if (buffer == null) return;

            Matrix4f matrix = matrices.peek().getPositionMatrix();
            float x1 = (float)box.minX, y1 = (float)box.minY, z1 = (float)box.minZ;
            float x2 = (float)box.maxX, y2 = (float)box.maxY, z2 = (float)box.maxZ;

            // Bottom
            drawVertex(buffer, matrix, x1, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y1, z2, r, g, b, a);
            // Top
            drawVertex(buffer, matrix, x1, y2, z1, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z1, r, g, b, a);
            // North
            drawVertex(buffer, matrix, x1, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z1, r, g, b, a);
            // South
            drawVertex(buffer, matrix, x1, y1, z2, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z2, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z2, r, g, b, a);
            // West
            drawVertex(buffer, matrix, x1, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x1, y1, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z1, r, g, b, a);
            // East
            drawVertex(buffer, matrix, x2, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z2, r, g, b, a);

            if (endMethod != null && drawMethod != null) {
                Object builtBuffer = endMethod.invoke(buffer);
                if (builtBuffer != null) drawMethod.invoke(null, builtBuffer);
            } else {
                tessellatorClass.getMethod("draw").invoke(tessellator);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void drawVertex(Object buffer, Matrix4f matrix,
                                    float x, float y, float z,
                                    float r, float g, float b, float a) throws Exception {
        if (vertexMethod.getParameterCount() == 4) {
            vertexMethod.invoke(buffer, matrix, x, y, z);
        } else {
            vertexMethod.invoke(buffer, x, y, z);
        }
        colorMethod.invoke(buffer, r, g, b, a);
    }
}

