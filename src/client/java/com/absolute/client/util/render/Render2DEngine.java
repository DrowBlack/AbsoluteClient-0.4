package com.absolute.client.util.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.Color;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
// KRİTİK IMPORT: GL_TEXTURE0 burada yaşar
import org.lwjgl.opengl.GL13; 

public class Render2DEngine {
    private static ShaderUtil roundedShader;
    private static ShaderUtil blurShader;

    public static void init() {
        if (roundedShader == null) roundedShader = new ShaderUtil("rounded_rect");
        if (blurShader == null) blurShader = new ShaderUtil("blur");
    }

    public static void drawRound(MatrixStack matrices, float x, float y, float width, float height, float radius, Color color) {
        init();
        // 1. Render Ayarlarını Başlat
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc(); 
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

        roundedShader.init(); 
        setupRoundedRectUniforms(x, y, width, height, radius, roundedShader);
        
        roundedShader.setUniformf("u_color", color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, color.getAlpha() / 255f);
        roundedShader.setUniformi("u_gradient", 0); 

        roundedShader.setUniformMatrix4f("ModelViewMat", RenderSystem.getModelViewMatrix());
        roundedShader.setUniformMatrix4f("ProjMat", RenderSystem.getProjectionMatrix());

        drawQuads(x - 1, y - 1, width + 2, height + 2);
        
        roundedShader.unload(); 
        
        // SİYAH EKRAN ÇÖZÜMÜ
        resetRenderState();
    }

    public static void drawRoundGradient(MatrixStack matrices, float x, float y, float width, float height, float radius, Color color1, Color color2) {
        init();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

        roundedShader.init();
        setupRoundedRectUniforms(x, y, width, height, radius, roundedShader);
        
        roundedShader.setUniformf("u_color", color1.getRed() / 255f, color1.getGreen() / 255f, color1.getBlue() / 255f, color1.getAlpha() / 255f);
        roundedShader.setUniformf("u_color2", color2.getRed() / 255f, color2.getGreen() / 255f, color2.getBlue() / 255f, color2.getAlpha() / 255f);
        roundedShader.setUniformi("u_gradient", 1); 

        roundedShader.setUniformMatrix4f("ModelViewMat", RenderSystem.getModelViewMatrix());
        roundedShader.setUniformMatrix4f("ProjMat", RenderSystem.getProjectionMatrix());

        drawQuads(x - 1, y - 1, width + 2, height + 2);
        
        roundedShader.unload();
        
        // SİYAH EKRAN ÇÖZÜMÜ
        resetRenderState();
    }

    // --- AGRESİF SIFIRLAMA METODU (DÜZELTİLDİ) ---
    private static void resetRenderState() {
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest(); // 2D Rendering için derinlik testini kapat
        
        // HATA DÜZELTİLDİ: GL11.GL_TEXTURE0 yerine GL13.GL_TEXTURE0
        RenderSystem.activeTexture(GL13.GL_TEXTURE0);
        
        // Texture'ı boşalt
        RenderSystem.bindTexture(0);
        
        // Standart Shader'a Zorla (1.21.4)
        // TEXTURE kullanan GUI elemanları için POSITION_TEX en güvenlisidir.
        // Eğer renkli bir şey çizilecekse POSITION_COLOR gerekebilir ama genelde GUI bitince texture moduna dönmek iyidir.
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX);
        
        // Standart Texture'ı Geri Yükle (Widgets.png)
        RenderSystem.setShaderTexture(0, Identifier.of("minecraft", "textures/gui/widgets.png"));
    }

    private static void setupRoundedRectUniforms(float x, float y, float width, float height, float radius, ShaderUtil shader) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getWindow() == null) return;
        
        float scale = (float) mc.getWindow().getScaleFactor();
        
        shader.setUniformf("u_size", width * scale, height * scale);
        shader.setUniformf("u_radius", radius * scale);
        shader.setUniformf("u_location", x * scale, (mc.getWindow().getFramebufferHeight() - (y + height) * scale));
        shader.setUniformf("u_resolution", mc.getWindow().getFramebufferWidth(), mc.getWindow().getFramebufferHeight());
    }

    public static void drawQuads(float x, float y, float width, float height) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
        
        buffer.vertex(x, y + height, 0).texture(0, 1);
        buffer.vertex(x + width, y + height, 0).texture(1, 1);
        buffer.vertex(x + width, y, 0).texture(1, 0);
        buffer.vertex(x, y, 0).texture(0, 0);
        
        BufferRenderer.draw(buffer.end());
    }
    
    public static void drawBlurredShadow(MatrixStack matrices, float x, float y, float width, float height, int blurRadius, Color color) {}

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
        
        resetRenderState();
    }
}