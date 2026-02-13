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
    private static final int CORNER_SEGMENTS = 20;

    private RenderUtil() {}

    // ---------------------------------------------------------------
    //  drawRoundedRect  (filled, single colour)
    // ---------------------------------------------------------------

    /**
     * Draw a filled rounded rectangle with smooth corners.
     * Built from horizontal scanlines to work with DrawContext.fill().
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
        radius = Math.min(radius, Math.min(width, height) / 2f);
        int ix = (int) x, iy = (int) y;
        int iw = (int) width, ih = (int) height;
        int ir = Math.max(1, (int) radius);

        // Top rounded section (scanlines from top to end of radius)
        for (int row = 0; row < ir; row++) {
            float dy = ir - row;
            float dx = (float)(ir - Math.sqrt(ir * ir - dy * dy));
            int inset = (int) Math.ceil(dx);
            ctx.fill(ix + inset, iy + row, ix + iw - inset, iy + row + 1, color);
        }

        // Middle rectangular section (no rounding needed)
        ctx.fill(ix, iy + ir, ix + iw, iy + ih - ir, color);

        // Bottom rounded section (scanlines from start of bottom radius to bottom)
        for (int row = 0; row < ir; row++) {
            float dy = row + 1;
            float dx = (float)(ir - Math.sqrt(ir * ir - dy * dy));
            int inset = (int) Math.ceil(dx);
            ctx.fill(ix + inset, iy + ih - ir + row, ix + iw - inset, iy + ih - ir + row + 1, color);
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
    //  drawRoundedRectOutline
    // ---------------------------------------------------------------

    /**
     * Draw the outline of a rounded rectangle.
     */
    public static void drawRoundedRectOutline(DrawContext ctx, float x, float y,
                                               float width, float height,
                                               float radius, int thickness,
                                               int color) {
        radius = Math.min(radius, Math.min(width, height) / 2f);
        int ix = (int) x, iy = (int) y;
        int iw = (int) width, ih = (int) height;
        int ir = Math.max(1, (int) radius);

        // Top edge (between corner arcs)
        ctx.fill(ix + ir, iy, ix + iw - ir, iy + thickness, color);
        // Bottom edge
        ctx.fill(ix + ir, iy + ih - thickness, ix + iw - ir, iy + ih, color);
        // Left edge
        ctx.fill(ix, iy + ir, ix + thickness, iy + ih - ir, color);
        // Right edge
        ctx.fill(ix + iw - thickness, iy + ir, ix + iw, iy + ih - ir, color);

        // Corner arcs (drawn as scanline outlines)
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

    // ---------------------------------------------------------------
    //  drawGradientRoundedRect  (vertical gradient)
    // ---------------------------------------------------------------

    /**
     * Draw a filled rounded rectangle with a vertical gradient (top to bottom).
     * Each scanline is coloured by interpolating between colorTop and colorBottom.
     */
    public static void drawGradientRoundedRect(DrawContext ctx, float x, float y,
                                                float width, float height,
                                                float radius,
                                                int colorTop, int colorBottom) {
        radius = Math.min(radius, Math.min(width, height) / 2f);
        int ix = (int) x, iy = (int) y;
        int iw = (int) width, ih = (int) height;
        int ir = Math.max(1, (int) radius);

        for (int row = 0; row < ih; row++) {
            float t = (ih > 1) ? (float) row / (ih - 1) : 0f;
            int lineColor = lerpColor(colorTop, colorBottom, t);

            int inset = 0;
            if (row < ir) {
                // Top corner
                float dy = ir - row;
                inset = (int) Math.ceil(ir - Math.sqrt(ir * ir - dy * dy));
            } else if (row >= ih - ir) {
                // Bottom corner
                float dy = row - (ih - ir) + 1;
                inset = (int) Math.ceil(ir - Math.sqrt(ir * ir - dy * dy));
            }

            ctx.fill(ix + inset, iy + row, ix + iw - inset, iy + row + 1, lineColor);
        }
    }

    // ---------------------------------------------------------------
    //  drawHorizontalGradientRoundedRect
    // ---------------------------------------------------------------

    /**
     * Draw a filled rounded rectangle with a horizontal gradient (left to right).
     * Each vertical scanline (column) is coloured by interpolating between colorLeft and colorRight.
     */
    public static void drawHorizontalGradientRoundedRect(DrawContext ctx, float x, float y,
                                                          float width, float height,
                                                          float radius,
                                                          int colorLeft, int colorRight) {
        radius = Math.min(radius, Math.min(width, height) / 2f);
        int ix = (int) x, iy = (int) y;
        int iw = (int) width, ih = (int) height;
        int ir = Math.max(1, (int) radius);

        for (int col = 0; col < iw; col++) {
            float t = (iw > 1) ? (float) col / (iw - 1) : 0f;
            int lineColor = lerpColor(colorLeft, colorRight, t);

            int topInset = 0, bottomInset = 0;

            // Check if this column falls within a corner region
            if (col < ir) {
                float dx = ir - col;
                float cornerDy = (float)(ir - Math.sqrt(ir * ir - dx * dx));
                topInset = (int) Math.ceil(cornerDy);
                bottomInset = topInset;
            } else if (col >= iw - ir) {
                float dx = col - (iw - ir) + 1;
                float cornerDy = (float)(ir - Math.sqrt(ir * ir - dx * dx));
                topInset = (int) Math.ceil(cornerDy);
                bottomInset = topInset;
            }

            ctx.fill(ix + col, iy + topInset, ix + col + 1, iy + ih - bottomInset, lineColor);
        }
    }

    // ---------------------------------------------------------------
    //  drawCircle  (filled)
    // ---------------------------------------------------------------

    /**
     * Draw a filled circle.
     *
     * @param ctx      current DrawContext
     * @param centerX  centre X
     * @param centerY  centre Y
     * @param radius   circle radius
     * @param color    ARGB colour
     */
    public static void drawCircle(DrawContext ctx, float centerX, float centerY,
                                   float radius, int color) {
        int ir = Math.max(1, (int) radius);
        int icx = (int) centerX, icy = (int) centerY;

        for (int row = -ir; row <= ir; row++) {
            float halfWidth = (float) Math.sqrt(ir * ir - row * row);
            int hw = (int) halfWidth;
            ctx.fill(icx - hw, icy + row, icx + hw, icy + row + 1, color);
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
    //  drawGlassMorphismPanel
    // ---------------------------------------------------------------

    /**
     * Draw a premium glass-morphism panel with background blur effect simulation,
     * subtle borders, and a clean modern aesthetic.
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

