package com.absolute.client.util.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

public class Render2D {

    public static void init() { }

    public static void drawRoundedRect(MatrixStack matrices, float x, float y, float w, float h, float radius, int color) {
        if (radius <= 0) {
            drawQuad(matrices, x, y, w, h, color);
            return;
        }

        radius = Math.min(radius, Math.min(w / 2f, h / 2f));
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(net.minecraft.client.gl.ShaderProgramKeys.POSITION_COLOR);
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();

        int a = (color >> 24) & 0xFF, r = (color >> 16) & 0xFF, g = (color >> 8) & 0xFF, b = color & 0xFF;

        buffer.vertex(matrix, x + w / 2f, y + h / 2f, 0).color(r, g, b, a);
        for (int i = 0; i <= 90; i += 3) buffer.vertex(matrix, x + w - radius + (float)Math.cos(Math.toRadians(i)) * radius, y + h - radius + (float)Math.sin(Math.toRadians(i)) * radius, 0).color(r, g, b, a);
        for (int i = 90; i <= 180; i += 3) buffer.vertex(matrix, x + radius + (float)Math.cos(Math.toRadians(i)) * radius, y + h - radius + (float)Math.sin(Math.toRadians(i)) * radius, 0).color(r, g, b, a);
        for (int i = 180; i <= 270; i += 3) buffer.vertex(matrix, x + radius + (float)Math.cos(Math.toRadians(i)) * radius, y + radius + (float)Math.sin(Math.toRadians(i)) * radius, 0).color(r, g, b, a);
        for (int i = 270; i <= 360; i += 3) buffer.vertex(matrix, x + w - radius + (float)Math.cos(Math.toRadians(i)) * radius, y + radius + (float)Math.sin(Math.toRadians(i)) * radius, 0).color(r, g, b, a);
        buffer.vertex(matrix, x + w - radius + radius, y + h - radius, 0).color(r, g, b, a);

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    public static void drawGradientRoundedRect(MatrixStack matrices, float x, float y, float w, float h, float radius, int c1, int c2, int c3, int c4) {
        drawRoundedRect(matrices, x, y, w, h, radius, c1);
    }

    public static void drawBloom(MatrixStack matrices, float x, float y, float w, float h, float radius, int color1, int color2) {
        int a = (color1 >> 24) & 0xFF, r = (color1 >> 16) & 0xFF, g = (color1 >> 8) & 0xFF, b = color1 & 0xFF;
        int layers = 4;
        for (int i = 1; i <= layers; i++) {
            int currentAlpha = (a / layers) / i;
            if (currentAlpha <= 0) continue;
            int glowColor = (currentAlpha << 24) | (r << 16) | (g << 8) | b;
            float offset = (radius / layers) * i;
            drawRoundedRect(matrices, x - offset, y - offset, w + offset * 2, h + offset * 2, radius + offset, glowColor);
        }
    }

    public static void drawQuad(MatrixStack matrices, float x, float y, float w, float h, int color) {
        drawGradientQuad(matrices, x, y, w, h, color, color, color, color);
    }

    public static void drawQuad(float x, float y, float w, float h, int color) {
        drawQuad(new MatrixStack(), x, y, w, h, color);
    }

    public static void drawQuad(float x, float y, float w, float h) {
        drawQuad(x, y, w, h, 0xFFFFFFFF);
    }

    public static void drawGradientQuad(MatrixStack matrices, float x, float y, float w, float h, int c1, int c2, int c3, int c4) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(net.minecraft.client.gl.ShaderProgramKeys.POSITION_COLOR);
        RenderSystem.disableDepthTest();

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        buffer.vertex(matrix, x, y + h, 0).color((c4 >> 16) & 255, (c4 >> 8) & 255, c4 & 255, (c4 >> 24) & 255);
        buffer.vertex(matrix, x + w, y + h, 0).color((c3 >> 16) & 255, (c3 >> 8) & 255, c3 & 255, (c3 >> 24) & 255);
        buffer.vertex(matrix, x + w, y, 0).color((c2 >> 16) & 255, (c2 >> 8) & 255, c2 & 255, (c2 >> 24) & 255);
        buffer.vertex(matrix, x, y, 0).color((c1 >> 16) & 255, (c1 >> 8) & 255, c1 & 255, (c1 >> 24) & 255);

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    public static void drawGradientQuad(float x, float y, float w, float h, int c1, int c2, int c3, int c4) {
        drawGradientQuad(new MatrixStack(), x, y, w, h, c1, c2, c3, c4);
    }
}