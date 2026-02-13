package com.absolute.client.module.combat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.lang.reflect.Method;

/**
 * Handles visual rendering for the Combat Aimbot module.
 * Renders FOV detection cone and target indicators.
 * 
 * Requirements: 8.1, 8.2, 8.3, 8.4
 */
public class VisualRenderer {
    private final MinecraftClient mc;
    
    // Reflection fields for rendering
    private static Class<?> tessellatorClass;
    private static Method getInstanceMethod;
    private static Method beginMethod;
    
    private static Class<?> bufferBuilderClass;
    private static Method vertexMethod;
    private static Method colorMethod;
    private static Method endMethod;
    
    private static Object positionColorFormat;
    private static Object debugLinesMode;
    
    private static Class<?> bufferRendererClass;
    private static Method drawMethod;
    
    private static boolean initialized = false;
    private static boolean available = false;
    
    public VisualRenderer(MinecraftClient mc) {
        this.mc = mc;
        init();
    }
    
    /**
     * Initialize reflection for rendering APIs.
     */
    private static void init() {
        if (initialized) return;
        initialized = true;
        
        try {
            // Find Tessellator
            tessellatorClass = findClass("net.minecraft.client.render.Tessellator");
            getInstanceMethod = tessellatorClass.getMethod("getInstance");
            
            // Find VertexFormat and VertexFormats
            Class<?> vertexFormatClass = findClass("net.minecraft.client.render.VertexFormat");
            Class<?> vertexFormatsClass = findClass("net.minecraft.client.render.VertexFormats");
            
            // Get POSITION_COLOR format
            positionColorFormat = vertexFormatsClass.getField("POSITION_COLOR").get(null);
            
            // Find DrawMode
            Class<?> modeClass = null;
            try {
                modeClass = Class.forName(vertexFormatClass.getName() + "$DrawMode");
            } catch (ClassNotFoundException e) {
                modeClass = findClass("net.minecraft.client.render.VertexFormat$DrawMode");
            }
            
            // Get DEBUG_LINES mode
            if (modeClass != null) {
                for (Object enumConstant : modeClass.getEnumConstants()) {
                    String name = enumConstant.toString();
                    if (name.equals("DEBUG_LINES") || name.equals("LINES")) {
                        debugLinesMode = enumConstant;
                        break;
                    }
                }
            }
            
            // Get begin method
            beginMethod = tessellatorClass.getMethod("begin", modeClass, vertexFormatClass);
            
            // Find BufferBuilder
            bufferBuilderClass = findClass("net.minecraft.client.render.BufferBuilder");
            
            // Find vertex method (with Matrix4f)
            try {
                vertexMethod = bufferBuilderClass.getMethod("vertex", Matrix4f.class, float.class, float.class, float.class);
            } catch (NoSuchMethodException e) {
                vertexMethod = bufferBuilderClass.getMethod("vertex", float.class, float.class, float.class);
            }
            
            // Find color method
            colorMethod = bufferBuilderClass.getMethod("color", float.class, float.class, float.class, float.class);
            
            // Find end and draw methods
            endMethod = bufferBuilderClass.getMethod("end");
            bufferRendererClass = findClass("net.minecraft.client.render.BufferRenderer");
            
            try {
                drawMethod = bufferRendererClass.getMethod("drawWithGlobalProgram", endMethod.getReturnType());
            } catch (Exception e) {
                drawMethod = bufferRendererClass.getMethod("draw", endMethod.getReturnType());
            }
            
            available = true;
        } catch (Exception e) {
            System.err.println("[CombatAimbot] Failed to initialize VisualRenderer: " + e.getMessage());
            available = false;
        }
    }
    
    private static Class<?> findClass(String name) throws ClassNotFoundException {
        return Class.forName(name);
    }
    
    /**
     * Render FOV detection cone as a circle around the player.
     * 
     * @param matrices The matrix stack for rendering
     * @param fovAngle The FOV angle in degrees
     * @param maxRange The maximum detection range
     * 
     * Requirements: 8.1
     */
    public void renderFOVCircle(MatrixStack matrices, double fovAngle, double maxRange) {
        if (!available || mc.player == null) return;
        
        try {
            Vec3d playerPos = mc.player.getPos();
            Vec3d cameraPos = mc.getEntityRenderDispatcher().camera.getPos();
            
            // Offset to camera-relative coordinates
            double offsetX = playerPos.x - cameraPos.x;
            double offsetY = playerPos.y - cameraPos.y;
            double offsetZ = playerPos.z - cameraPos.z;
            
            Object tessellator = getInstanceMethod.invoke(null);
            Object buffer = beginMethod.invoke(tessellator, debugLinesMode, positionColorFormat);
            
            Matrix4f matrix = matrices.peek().getPositionMatrix();
            
            // Draw circle at player's feet
            int segments = 64;
            float radius = (float) maxRange;
            float y = (float) offsetY;
            
            // Circle color: semi-transparent white
            float r = 1.0f, g = 1.0f, b = 1.0f, a = 0.5f;
            
            for (int i = 0; i <= segments; i++) {
                double angle1 = 2 * Math.PI * i / segments;
                double angle2 = 2 * Math.PI * (i + 1) / segments;
                
                float x1 = (float) (offsetX + radius * Math.cos(angle1));
                float z1 = (float) (offsetZ + radius * Math.sin(angle1));
                float x2 = (float) (offsetX + radius * Math.cos(angle2));
                float z2 = (float) (offsetZ + radius * Math.sin(angle2));
                
                drawVertex(buffer, matrix, x1, y, z1, r, g, b, a);
                drawVertex(buffer, matrix, x2, y, z2, r, g, b, a);
            }
            
            // Draw FOV cone lines if FOV is less than 360
            if (fovAngle < 180.0) {
                float yaw = mc.player.getYaw();
                double yawRad = Math.toRadians(yaw);
                double halfFov = Math.toRadians(fovAngle / 2.0);
                
                // Left edge of FOV
                float leftX = (float) (offsetX + radius * Math.cos(yawRad - Math.PI / 2 - halfFov));
                float leftZ = (float) (offsetZ + radius * Math.sin(yawRad - Math.PI / 2 - halfFov));
                
                // Right edge of FOV
                float rightX = (float) (offsetX + radius * Math.cos(yawRad - Math.PI / 2 + halfFov));
                float rightZ = (float) (offsetZ + radius * Math.sin(yawRad - Math.PI / 2 + halfFov));
                
                // Draw lines from player to FOV edges (yellow color)
                float fovR = 1.0f, fovG = 1.0f, fovB = 0.0f, fovA = 0.7f;
                
                drawVertex(buffer, matrix, (float) offsetX, y, (float) offsetZ, fovR, fovG, fovB, fovA);
                drawVertex(buffer, matrix, leftX, y, leftZ, fovR, fovG, fovB, fovA);
                
                drawVertex(buffer, matrix, (float) offsetX, y, (float) offsetZ, fovR, fovG, fovB, fovA);
                drawVertex(buffer, matrix, rightX, y, rightZ, fovR, fovG, fovB, fovA);
            }
            
            Object builtBuffer = endMethod.invoke(buffer);
            if (builtBuffer != null) {
                drawMethod.invoke(null, builtBuffer);
            }
            
        } catch (Exception e) {
            System.err.println("[CombatAimbot] Error rendering FOV circle: " + e.getMessage());
        }
    }
    
    /**
     * Render a highlight/marker on the current target entity.
     * 
     * @param matrices The matrix stack for rendering
     * @param target The target entity to highlight
     * 
     * Requirements: 8.2
     */
    public void renderTargetIndicator(MatrixStack matrices, Entity target) {
        if (!available || target == null || mc.player == null) return;
        
        try {
            Vec3d cameraPos = mc.getEntityRenderDispatcher().camera.getPos();
            Box box = target.getBoundingBox().offset(
                -cameraPos.x,
                -cameraPos.y,
                -cameraPos.z
            );
            
            // Draw box outline around target (red color)
            drawBox(matrices, box, 1.0f, 0.0f, 0.0f, 1.0f);
            
            // Draw filled box with transparency
            drawFilledBox(matrices, box, 1.0f, 0.0f, 0.0f, 0.3f);
            
        } catch (Exception e) {
            System.err.println("[CombatAimbot] Error rendering target indicator: " + e.getMessage());
        }
    }
    
    /**
     * Draw a box outline.
     */
    private void drawBox(MatrixStack matrices, Box box, float r, float g, float b, float a) throws Exception {
        if (!available) return;
        
        Object tessellator = getInstanceMethod.invoke(null);
        Object buffer = beginMethod.invoke(tessellator, debugLinesMode, positionColorFormat);
        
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
        
        drawVertex(buffer, matrix, x2, y1, z1, r, g, b, a);
        drawVertex(buffer, matrix, x2, y1, z2, r, g, b, a);
        
        drawVertex(buffer, matrix, x2, y1, z2, r, g, b, a);
        drawVertex(buffer, matrix, x1, y1, z2, r, g, b, a);
        
        drawVertex(buffer, matrix, x1, y1, z2, r, g, b, a);
        drawVertex(buffer, matrix, x1, y1, z1, r, g, b, a);
        
        // Top face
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
        
        Object builtBuffer = endMethod.invoke(buffer);
        if (builtBuffer != null) {
            drawMethod.invoke(null, builtBuffer);
        }
    }
    
    /**
     * Draw a filled box.
     */
    private void drawFilledBox(MatrixStack matrices, Box box, float r, float g, float b, float a) throws Exception {
        if (!available) return;
        
        // Find QUADS mode
        Class<?> vertexFormatClass = findClass("net.minecraft.client.render.VertexFormat");
        Class<?> modeClass = Class.forName(vertexFormatClass.getName() + "$DrawMode");
        
        Object quadsMode = null;
        for (Object enumConstant : modeClass.getEnumConstants()) {
            if (enumConstant.toString().equals("QUADS")) {
                quadsMode = enumConstant;
                break;
            }
        }
        
        if (quadsMode == null) return;
        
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
    }
    
    /**
     * Helper method to draw a vertex with color.
     */
    private static void drawVertex(Object buffer, Matrix4f matrix, float x, float y, float z, float r, float g, float b, float a) throws Exception {
        if (vertexMethod.getParameterCount() == 4) {
            vertexMethod.invoke(buffer, matrix, x, y, z);
        } else {
            vertexMethod.invoke(buffer, x, y, z);
        }
        colorMethod.invoke(buffer, r, g, b, a);
    }
}
