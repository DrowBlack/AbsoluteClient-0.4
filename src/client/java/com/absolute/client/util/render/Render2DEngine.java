package com.absolute.client.util.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL13; 

public class Render2DEngine {
    private static ShaderUtil roundedShader;
    private static ShaderUtil blurShader;

    public static void init() {
        if (roundedShader == null) roundedShader = new ShaderUtil("rounded_rect.vsh", "rounded_rect.fsh");
        // Blur shader not implemented in new stack, using glow/bloom or skipping
        if (blurShader == null) blurShader = new ShaderUtil("rounded_rect.vsh", "glow.fsh");
    }

    public static void drawRound(MatrixStack matrices, float x, float y, float width, float height, float radius, Color color) {
        init();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc(); 
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.disableDepthTest();

        roundedShader.init(); 
        setupRoundedRectUniforms(width, height, radius, roundedShader);
        
        roundedShader.setUniformf("uColor", color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, color.getAlpha() / 255f);
        
        // Pass matrices
        roundedShader.setUniformMatrix4f("ModelViewMat", matrices.peek().getPositionMatrix());
        roundedShader.setUniformMatrix4f("ProjMat", RenderSystem.getProjectionMatrix());

        drawQuads(x, y, width, height);
        
        roundedShader.detach(); 
        RenderSystem.enableDepthTest();
    }

    public static void drawRoundGradient(MatrixStack matrices, float x, float y, float width, float height, float radius, Color color1, Color color2) {
        // Gradient not supported in new SDF shader yet, falling back to solid color1 to ensure compilation and stability
        drawRound(matrices, x, y, width, height, radius, color1);
    }

    private static void setupRoundedRectUniforms(float width, float height, float radius, ShaderUtil shader) {
        shader.setUniformf("uSize", width, height);
        shader.setUniformf("uRadius", radius);
    }

    public static void drawQuads(float x, float y, float width, float height) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        
        buffer.vertex(x, y + height, 0).texture(0, 1).color(255, 255, 255, 255);
        buffer.vertex(x + width, y + height, 0).texture(1, 1).color(255, 255, 255, 255);
        buffer.vertex(x + width, y, 0).texture(1, 0).color(255, 255, 255, 255);
        buffer.vertex(x, y, 0).texture(0, 0).color(255, 255, 255, 255);
        
        BufferRenderer.draw(buffer.end());
    }
    
    public static void drawBlurredShadow(MatrixStack matrices, float x, float y, float width, float height, int blurRadius, Color color) {
        // Placeholder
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
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        bufferBuilder.vertex(matrix, x + width, y, 0).color(k, l, m, j);
        bufferBuilder.vertex(matrix, x, y, 0).color(g, h, i, f);
        bufferBuilder.vertex(matrix, x, y + height, 0).color(g, h, i, f);
        bufferBuilder.vertex(matrix, x + width, y + height, 0).color(k, l, m, j);

        BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
    }
}