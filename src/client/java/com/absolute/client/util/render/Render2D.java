package com.absolute.client.util.render;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL20;
import java.awt.Color;

public class Render2D {

    private static ShaderUtil roundedShader;
    private static ShaderUtil bloomShader;
    
    public static void init() {
        if (roundedShader == null) {
            roundedShader = new ShaderUtil("rounded_rect.vsh", "rounded_rect.fsh");
        }
        if (bloomShader == null) {
            bloomShader = new ShaderUtil("rounded_rect.vsh", "glow.fsh"); // Reusing vsh as it is generic
        }
    }

    public static void drawRoundedRect(MatrixStack matrices, float x, float y, float w, float h, float radius, int color) {
        init();
        
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        roundedShader.init();
        setupUniforms(roundedShader, matrices, w, h);
        roundedShader.setUniformf("uRadius", radius);
        
        // uColor set to WHITE effectively, so fragment color is pure vertex color
        roundedShader.setUniformf("uColor", 1f, 1f, 1f, 1f);
        
        // Pass the actual color via vertex attributes
        drawQuad(x, y, w, h, color);
        
        roundedShader.detach();
        RenderSystem.enableDepthTest();
    }
    
    public static void drawGradientRoundedRect(MatrixStack matrices, float x, float y, float w, float h, float radius, int c1, int c2, int c3, int c4) {
        init();
        
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        roundedShader.init();
        setupUniforms(roundedShader, matrices, w, h);
        roundedShader.setUniformf("uRadius", radius);
        roundedShader.setUniformf("uColor", 1f, 1f, 1f, 1f);
        
        drawGradientQuad(x, y, w, h, c1, c2, c3, c4);
        
        roundedShader.detach();
        RenderSystem.enableDepthTest();
    }

    // ... (keep drawBloom unchanged or update similarly if needed)

    public static void drawQuad(float x, float y, float w, float h, int color) {
        drawGradientQuad(x, y, w, h, color, color, color, color);
    }

    public static void drawGradientQuad(float x, float y, float w, float h, int c1, int c2, int c3, int c4) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        
        buffer.vertex(x, y + h, 0).texture(0f, 1f).color((c4 >> 16) & 255, (c4 >> 8) & 255, c4 & 255, (c4 >> 24) & 255);
        buffer.vertex(x + w, y + h, 0).texture(1f, 1f).color((c3 >> 16) & 255, (c3 >> 8) & 255, c3 & 255, (c3 >> 24) & 255);
        buffer.vertex(x + w, y, 0).texture(1f, 0f).color((c2 >> 16) & 255, (c2 >> 8) & 255, c2 & 255, (c2 >> 24) & 255);
        buffer.vertex(x, y, 0).texture(0f, 0f).color((c1 >> 16) & 255, (c1 >> 8) & 255, c1 & 255, (c1 >> 24) & 255);
        
        BufferRenderer.draw(buffer.end());
    }
    
    public static void drawBloom(MatrixStack matrices, float x, float y, float w, float h, float radius, int color1, int color2) {
        init();
        
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(770, 1); // Additive blending (GL_SRC_ALPHA, GL_ONE)
        RenderSystem.disableDepthTest();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        bloomShader.init();
        setupUniforms(bloomShader, matrices, w, h); // Size is implied by quad
        bloomShader.setUniformf("uRadius", radius);
        bloomShader.setUniformf("uSoftness", 2.0f);
        
        Color c1 = new Color(color1, true);
        Color c2 = new Color(color2, true);
        bloomShader.setUniformf("uColor1", c1.getRed()/255f, c1.getGreen()/255f, c1.getBlue()/255f, c1.getAlpha()/255f);
        bloomShader.setUniformf("uColor2", c2.getRed()/255f, c2.getGreen()/255f, c2.getBlue()/255f, c2.getAlpha()/255f);
        
        drawQuad(x, y, w, h);
        
        bloomShader.detach();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
    }

    private static void setupUniforms(ShaderUtil shader, MatrixStack matrices, float w, float h) {
        int programId = shader.getProgramId();
        
        int modelViewLoc = GL20.glGetUniformLocation(programId, "ModelViewMat");
        int projLoc = GL20.glGetUniformLocation(programId, "ProjMat");
        
        Matrix4f modelView = matrices.peek().getPositionMatrix();
        Matrix4f proj = RenderSystem.getProjectionMatrix();
        
        uploadMatrix4f(modelViewLoc, modelView);
        uploadMatrix4f(projLoc, proj);
        
        shader.setUniformf("uSize", w, h);
    }
    
    private static void uploadMatrix4f(int loc, Matrix4f mat) {
        float[] buffer = new float[16];
        mat.get(buffer);
        GL20.glUniformMatrix4fv(loc, false, buffer);
    }
    
    public static void drawQuad(float x, float y, float w, float h) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        
        // Z=0 for 2D
        buffer.vertex(x, y, 0).texture(0f, 0f).color(255, 255, 255, 255);
        buffer.vertex(x, y + h, 0).texture(0f, 1f).color(255, 255, 255, 255);
        buffer.vertex(x + w, y + h, 0).texture(1f, 1f).color(255, 255, 255, 255);
        buffer.vertex(x + w, y, 0).texture(1f, 0f).color(255, 255, 255, 255);
        
        BufferRenderer.draw(buffer.end());
    }
}
