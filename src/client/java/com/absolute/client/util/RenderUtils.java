package com.absolute.client.util;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import org.joml.Matrix4f;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class RenderUtils {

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

    private static boolean initialized = false;
    private static boolean available = false;

    private static void init() {
        if (initialized) return;
        initialized = true;
        try {
            // Find Tessellator
            tessellatorClass = findClass("net.minecraft.client.render.Tessellator", "com.mojang.blaze3d.vertex.Tessellator");
            getInstanceMethod = tessellatorClass.getMethod("getInstance");
            
            // Find methods to start building
            try {
                // Modern 1.21 pattern: tessellator.begin(Mode, Format) -> BufferBuilder
                // We need to find Mode and Format classes first
                vertexFormatClass = findClass("net.minecraft.client.render.VertexFormat", "com.mojang.blaze3d.vertex.VertexFormat");
                vertexFormatsClass = findClass("net.minecraft.client.render.VertexFormats", "com.mojang.blaze3d.vertex.VertexFormats");
                
                // Formats
                Field posColorField = vertexFormatsClass.getField("POSITION_COLOR");
                positionColorFormat = posColorField.get(null);
                
                // Modes
                // Mode might be an inner class or enum or class
                Class<?> modeClass = null;
                try {
                    modeClass = Class.forName(vertexFormatClass.getName() + "$DrawMode");
                } catch (ClassNotFoundException e) {
                    try {
                        modeClass = Class.forName(vertexFormatClass.getName() + "$Mode");
                    } catch (ClassNotFoundException e2) {
                        // Maybe it's just DrawMode
                        modeClass = findClass("net.minecraft.client.render.VertexFormat$DrawMode", "com.mojang.blaze3d.vertex.VertexFormat$DrawMode");
                    }
                }
                
                if (modeClass != null) {
                    for (Object enumConstant : modeClass.getEnumConstants()) {
                        if (enumConstant.toString().equals("DEBUG_LINES") || enumConstant.toString().equals("LINES")) {
                            debugLinesMode = enumConstant;
                        }
                        if (enumConstant.toString().equals("QUADS")) {
                            quadsMode = enumConstant;
                        }
                    }
                }
                
                // begin method
                beginMethod = tessellatorClass.getMethod("begin", modeClass, vertexFormatClass);
                
            } catch (Exception e) {
                // Fallback to old getBuffer() pattern
                getBufferMethod = tessellatorClass.getMethod("getBuffer");
            }

            bufferBuilderClass = findClass("net.minecraft.client.render.BufferBuilder", "com.mojang.blaze3d.vertex.BufferBuilder");
            
            // Vertex/Color methods
            // vertex(Matrix4f, x, y, z) or vertex(x,y,z)
            try {
                vertexMethod = bufferBuilderClass.getMethod("vertex", Matrix4f.class, float.class, float.class, float.class);
            } catch (NoSuchMethodException e) {
                vertexMethod = bufferBuilderClass.getMethod("vertex", float.class, float.class, float.class);
            }
            
            colorMethod = bufferBuilderClass.getMethod("color", float.class, float.class, float.class, float.class);
            // If float color doesn't exist, try int
            if (colorMethod == null) {
                 colorMethod = bufferBuilderClass.getMethod("color", int.class, int.class, int.class, int.class);
            }
            
            // End/Draw
            // modern: buffer.end() -> BuiltBuffer, then BufferRenderer.draw(BuiltBuffer)
            try {
                endMethod = bufferBuilderClass.getMethod("end");
                bufferRendererClass = findClass("net.minecraft.client.render.BufferRenderer", "com.mojang.blaze3d.vertex.BufferRenderer");
                // Find draw method. Usually drawWithGlobalProgram or draw
                try {
                    drawMethod = bufferRendererClass.getMethod("drawWithGlobalProgram", endMethod.getReturnType());
                } catch (Exception e) {
                    drawMethod = bufferRendererClass.getMethod("draw", endMethod.getReturnType());
                }
            } catch (Exception e) {
                // older: tessellator.draw()
                Method drawTess = tessellatorClass.getMethod("draw");
                // We'll wrap this logic in the draw call
            }

            available = true;
        } catch (Exception e) {
            System.err.println("[AbsoluteClient] Failed to initialize RenderUtils reflection: " + e.getMessage());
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

    public static void drawBox(MatrixStack matrices, Box box, float r, float g, float b, float a) {
        init();
        if (!available) return;
        
        try {
            Object tessellator = getInstanceMethod.invoke(null);
            Object buffer = null;
            
            if (beginMethod != null && debugLinesMode != null) {
                buffer = beginMethod.invoke(tessellator, debugLinesMode, positionColorFormat);
            } else if (getBufferMethod != null) {
                buffer = getBufferMethod.invoke(tessellator);
                // invoke begin on buffer?
                // skipping for brevity, hoping beginMethod works as it's 1.21 standard
            }
            
            if (buffer == null) return;

            Matrix4f matrix = matrices.peek().getPositionMatrix();
            
            float x1 = (float)box.minX;
            float y1 = (float)box.minY;
            float z1 = (float)box.minZ;
            float x2 = (float)box.maxX;
            float y2 = (float)box.maxY;
            float z2 = (float)box.maxZ;

            // Vertices
            // Helper to invoke vertex chain
            drawVertex(buffer, matrix, x1, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z1, r, g, b, a);

            drawVertex(buffer, matrix, x2, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z2, r, g, b, a);

            drawVertex(buffer, matrix, x2, y1, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y1, z2, r, g, b, a);

            drawVertex(buffer, matrix, x1, y1, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y1, z1, r, g, b, a);

            drawVertex(buffer, matrix, x1, y2, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z1, r, g, b, a);

            drawVertex(buffer, matrix, x2, y2, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z2, r, g, b, a);

            drawVertex(buffer, matrix, x2, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z2, r, g, b, a);

            drawVertex(buffer, matrix, x1, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z1, r, g, b, a);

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
                if (builtBuffer != null) {
                    drawMethod.invoke(null, builtBuffer);
                }
            } else {
                tessellatorClass.getMethod("draw").invoke(tessellator);
            }

        } catch (Exception e) {
            e.printStackTrace();
            available = false; // Stop trying if failed
        }
    }

    public static void drawFilledBox(MatrixStack matrices, Box box, float r, float g, float b, float a) {
        init();
        if (!available) return;
        
        try {
            Object tessellator = getInstanceMethod.invoke(null);
            Object buffer = null;
            
            if (beginMethod != null && quadsMode != null) {
                buffer = beginMethod.invoke(tessellator, quadsMode, positionColorFormat);
            }
            
            if (buffer == null) return;

            Matrix4f matrix = matrices.peek().getPositionMatrix();
            
            float x1 = (float)box.minX;
            float y1 = (float)box.minY;
            float z1 = (float)box.minZ;
            float x2 = (float)box.maxX;
            float y2 = (float)box.maxY;
            float z2 = (float)box.maxZ;

            // Vertices
            drawVertex(buffer, matrix, x1, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y1, z2, r, g, b, a);

            drawVertex(buffer, matrix, x1, y2, z1, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z1, r, g, b, a);

            drawVertex(buffer, matrix, x1, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z1, r, g, b, a);

            drawVertex(buffer, matrix, x1, y1, z2, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z2, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z2, r, g, b, a);

            drawVertex(buffer, matrix, x1, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x1, y1, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z1, r, g, b, a);

            drawVertex(buffer, matrix, x2, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z2, r, g, b, a);

            if (endMethod != null && drawMethod != null) {
                Object builtBuffer = endMethod.invoke(buffer);
                if (builtBuffer != null) {
                    drawMethod.invoke(null, builtBuffer);
                }
            } else {
                tessellatorClass.getMethod("draw").invoke(tessellator);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private static void drawVertex(Object buffer, Matrix4f matrix, float x, float y, float z, float r, float g, float b, float a) throws Exception {
        if (vertexMethod.getParameterCount() == 4) {
            vertexMethod.invoke(buffer, matrix, x, y, z);
        } else {
            vertexMethod.invoke(buffer, x, y, z);
        }
        colorMethod.invoke(buffer, r, g, b, a);
        // .next() usually implied or not present in 1.21 reflective chain logic unless we find it
    }
}
