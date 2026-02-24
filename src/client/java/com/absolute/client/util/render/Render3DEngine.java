package com.absolute.client.util.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Box;
import net.minecraft.client.gl.ShaderProgramKeys;
import org.joml.Matrix4f;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class Render3DEngine {
    // Queues for batch rendering
    public static List<BoxAction> FILLED_QUEUE = new ArrayList<>();
    public static List<BoxAction> OUTLINE_QUEUE = new ArrayList<>();
    
    public static void onRender3D(MatrixStack stack) {
        if (!FILLED_QUEUE.isEmpty()) {
            // Setup for filled boxes
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();
            RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
            
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
            
            // Note: In 1.21.5, we might need to handle matrix differently if we are in world space
            Matrix4f matrix = stack.peek().getPositionMatrix();

            for (BoxAction action : FILLED_QUEUE) {
                drawFilledBox(buffer, matrix, action.box, action.color);
            }
            
            BufferRenderer.drawWithGlobalProgram(buffer.end());
            
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
            FILLED_QUEUE.clear();
        }

        if (!OUTLINE_QUEUE.isEmpty()) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();
            RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
            RenderSystem.lineWidth(2.0f);
            
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.LINES, VertexFormats.POSITION_COLOR);
            Matrix4f matrix = stack.peek().getPositionMatrix();

            for (BoxAction action : OUTLINE_QUEUE) {
                drawOutlineBox(buffer, matrix, action.box, action.color);
            }

            BufferRenderer.drawWithGlobalProgram(buffer.end());
            
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
            OUTLINE_QUEUE.clear();
        }
    }

    public static void drawBox(Box box, Color color) {
        OUTLINE_QUEUE.add(new BoxAction(box, color));
    }

    public static void drawFilledBox(Box box, Color color) {
        FILLED_QUEUE.add(new BoxAction(box, color));
    }

    private static void drawFilledBox(BufferBuilder buffer, Matrix4f matrix, Box box, Color c) {
        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;
        
        int r = c.getRed();
        int g = c.getGreen();
        int b = c.getBlue();
        int a = c.getAlpha();

        // Bottom
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);

        // Top
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
    }

    private static void drawOutlineBox(BufferBuilder buffer, Matrix4f matrix, Box box, Color c) {
        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;
        
        int r = c.getRed();
        int g = c.getGreen();
        int b = c.getBlue();
        int a = c.getAlpha();
        
        // Bottom lines
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
        
        // Top lines
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);

        // Vertical lines
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);

        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);

        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);

        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
    }

    private static class BoxAction {
        final Box box;
        final Color color;

        public BoxAction(Box box, Color color) {
            this.box = box;
            this.color = color;
        }
    }

    public static float getTickDelta() {
        return MinecraftClient.getInstance().getRenderTickCounter().getTickDelta(true);
    }
}
