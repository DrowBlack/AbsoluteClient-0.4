package com.absolute.client.util;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import org.joml.Matrix4f;

import java.lang.reflect.Method;

/**
 * A reflection-based rendering utility to access standard Minecraft rendering methods
 * (Tessellator, BufferBuilder, QUADS) that are otherwise inaccessible due to
 * mapping obfuscation or strict visibility in the current environment.
 */
public class ReflectionRenderUtil {
    
    // Reflection fields
    private static Class<?> tessellatorClass;
    private static Method getInstanceMethod;
    private static Method beginMethod;
    
    private static Class<?> bufferBuilderClass;
    private static Method vertexMethod;
    private static Method colorMethod;
    private static Method endMethod;
    
    private static Object positionColorFormat;
    private static Object quadsMode;
    
    private static Class<?> bufferRendererClass;
    private static Method drawMethod;
    
    private static boolean initialized = false;
    private static boolean available = false;
    
    public static void init() {
        if (initialized) return;
        initialized = true;
        
        try {
            // 1. Find Tessellator & getInstance
            tessellatorClass = Class.forName("net.minecraft.client.render.Tessellator");
            getInstanceMethod = tessellatorClass.getMethod("getInstance");
            
            // 2. Find VertexFormat & VertexFormats
            Class<?> vertexFormatClass = Class.forName("net.minecraft.client.render.VertexFormat");
            Class<?> vertexFormatsClass = Class.forName("net.minecraft.client.render.VertexFormats");
            
            // 3. Get POSITION_COLOR format
            positionColorFormat = vertexFormatsClass.getField("POSITION_COLOR").get(null);
            
            // 4. Find DrawMode (QUADS)
            Class<?> modeClass;
            try {
                modeClass = Class.forName(vertexFormatClass.getName() + "$DrawMode");
            } catch (ClassNotFoundException e) {
                modeClass = Class.forName("net.minecraft.client.render.VertexFormat$DrawMode");
            }
            
            for (Object enumConstant : modeClass.getEnumConstants()) {
                if (enumConstant.toString().equals("QUADS")) {
                    quadsMode = enumConstant;
                    break;
                }
            }
            
            if (quadsMode == null) throw new RuntimeException("QUADS mode not found");
            
            // 5. Get begin method
            beginMethod = tessellatorClass.getMethod("begin", modeClass, vertexFormatClass);
            
            // 6. Find BufferBuilder
            bufferBuilderClass = Class.forName("net.minecraft.client.render.BufferBuilder");
            
            // 7. Find vertex method (Checking signatures)
            try {
                // Try 1.21.x signature with Matrix4f
                vertexMethod = bufferBuilderClass.getMethod("vertex", Matrix4f.class, float.class, float.class, float.class);
            } catch (NoSuchMethodException e) {
                // Fallback to older/simpler signature
                vertexMethod = bufferBuilderClass.getMethod("vertex", float.class, float.class, float.class);
            }
            
            // 8. Find color method
            colorMethod = bufferBuilderClass.getMethod("color", float.class, float.class, float.class, float.class);
            
            // 9. Find end and draw methods
            endMethod = bufferBuilderClass.getMethod("end");
            bufferRendererClass = Class.forName("net.minecraft.client.render.BufferRenderer");
            
            try {
                // 1.21+ typically uses drawWithGlobalProgram or similar
                drawMethod = bufferRendererClass.getMethod("drawWithGlobalProgram", endMethod.getReturnType());
            } catch (NoSuchMethodException e) {
                drawMethod = bufferRendererClass.getMethod("draw", endMethod.getReturnType());
            }
            
            available = true;
            // System.out.println("ReflectionRenderUtil initialized successfully.");
            
        } catch (Exception e) {
            System.err.println("ReflectionRenderUtil failed to initialize: " + e.getMessage());
            e.printStackTrace();
            available = false;
        }
    }
    
    public static boolean isAvailable() {
        if (!initialized) init();
        return available;
    }
    
    /**
     * Draws a filled box using QUADS via reflection.
     */
    public static void drawFilledBox(MatrixStack matrices, Box box, float r, float g, float b, float a) {
        if (!isAvailable()) return;
        
        try {
            Object tessellator = getInstanceMethod.invoke(null);
            Object buffer = beginMethod.invoke(tessellator, quadsMode, positionColorFormat);
            
            Matrix4f matrix = matrices.peek().getPositionMatrix();
            
            float x1 = (float) box.minX;
            float y1 = (float) box.minY;
            float z1 = (float) box.minZ;
            float x2 = (float) box.maxX;
            float y2 = (float) box.maxY;
            float z2 = (float) box.maxZ;
            
            // Bottom face
            drawVertex(buffer, matrix, x1, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y1, z2, r, g, b, a);
            
            // Top face
            drawVertex(buffer, matrix, x1, y2, z1, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z1, r, g, b, a);
            
            // Front face
            drawVertex(buffer, matrix, x1, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z1, r, g, b, a);
            
            // Back face
            drawVertex(buffer, matrix, x1, y1, z2, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z2, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z2, r, g, b, a);
            
            // Left face
            drawVertex(buffer, matrix, x1, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x1, y1, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x1, y2, z1, r, g, b, a);
            
            // Right face
            drawVertex(buffer, matrix, x2, y1, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z1, r, g, b, a);
            drawVertex(buffer, matrix, x2, y2, z2, r, g, b, a);
            drawVertex(buffer, matrix, x2, y1, z2, r, g, b, a);
            
            Object builtBuffer = endMethod.invoke(buffer);
            if (builtBuffer != null) {
                drawMethod.invoke(null, builtBuffer);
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
    }
}
