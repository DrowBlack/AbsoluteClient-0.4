package com.absolute.client.util.render;

import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import org.joml.Matrix4f;

public class Render2DEngine {
    
    public static void init() { }

    public static void drawRound(MatrixStack matrices, float x, float y, float width, float height, float radius, Color color) {
        Render2D.drawRoundedRect(matrices, x, y, width, height, radius, color.getRGB());
    }

    public static void drawRoundGradient(MatrixStack matrices, float x, float y, float width, float height, float radius, Color color1, Color color2) {
        Render2D.drawRoundedRect(matrices, x, y, width, height, radius, color1.getRGB());
    }

    public static void drawQuads(float x, float y, float width, float height) {
        Render2D.drawQuad(x, y, width, height, 0xFFFFFFFF);
    }
    
    public static void drawBlurredShadow(MatrixStack matrices, float x, float y, float width, float height, int blurRadius, Color color) {
        Render2D.drawBloom(matrices, x, y, width, height, blurRadius, color.getRGB(), color.getRGB());
    }

    public static void drawHorizontalGradientRect(MatrixStack matrices, float x, float y, float width, float height, int startColor, int endColor) {
        float f = (float)(startColor >> 24 & 255) / 255.0F;
        float g = (float)(startColor >> 16 & 255) / 255.0F;
        float h = (float)(startColor >> 8 & 255) / 255.0F;
        float i = (float)(startColor & 255) / 255.0F;
        float j = (float)(endColor >> 24 & 255) / 255.0F;
        float k = (float)(endColor >> 16 & 255) / 255.0F;
        float l = (float)(endColor >> 8 & 255) / 255.0F;
        float m = (float)(endColor & 255) / 255.0F;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(net.minecraft.client.gl.ShaderProgramKeys.POSITION_COLOR);
        RenderSystem.disableDepthTest();
        
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        bufferBuilder.vertex(matrix, x + width, y, 0).color(k, l, m, j);
        bufferBuilder.vertex(matrix, x, y, 0).color(g, h, i, f);
        bufferBuilder.vertex(matrix, x, y + height, 0).color(g, h, i, f);
        bufferBuilder.vertex(matrix, x + width, y + height, 0).color(k, l, m, j);

        BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
        
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }
}