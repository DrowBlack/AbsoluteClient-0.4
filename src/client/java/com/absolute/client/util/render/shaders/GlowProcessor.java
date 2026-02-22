package com.absolute.client.util.render.shaders;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import java.awt.Color;

public class GlowProcessor {
    private static GlShader glowShader;

    public static void renderGlow(int radius, float exposure, Color color) {
        if (glowShader == null) glowShader = new GlShader("post.vsh", "glow.fsh");
        
        MinecraftClient mc = MinecraftClient.getInstance();
        FBOManager.checkSetup();

        float[] weights = calculateGaussianWeights(radius);

        // 1. PASS: YATAY YAYILIM
        FBOManager.blurFBO.beginWrite(true);
        FBOManager.blurFBO.setClearColor(0f, 0f, 0f, 0f);
        FBOManager.blurFBO.clear();

        glowShader.use();
        
        glowShader.setUniform1i("textureIn", 0);
        RenderSystem.activeTexture(GL13.GL_TEXTURE0);
        RenderSystem.bindTexture(FBOManager.glowFBO.getColorAttachment());

        glowShader.setUniform2f("texelSize", 1.0f / mc.getWindow().getFramebufferWidth(), 1.0f / mc.getWindow().getFramebufferHeight());
        glowShader.setUniform1f("radius", radius);
        glowShader.setUniform1f("exposure", exposure);
        glowShader.setUniform3f("color", color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f);
        
        // İlk pass'te normal çalıştır
        glowShader.setUniform1i("avoidTexture", 0);

        int weightLoc = glowShader.getUniform("weights");
        GL20.glUniform1fv(weightLoc, weights);

        glowShader.setUniform2f("direction", 1.0f, 0.0f);
        ShaderBridge.drawRawQuad(-1, -1, 2, 2); // Tam ekran çizim

        // 2. PASS: DIKEY YAYILIM VE ANA EKRANA BASMA
        mc.getFramebuffer().beginWrite(false); 
        
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        RenderSystem.activeTexture(GL13.GL_TEXTURE0);
        RenderSystem.bindTexture(FBOManager.blurFBO.getColorAttachment());
        
        // Içe kanamayi (yesil kutuyu) onlemek icin orijinal UI maskesini veriyoruz
        glowShader.setUniform1i("avoidTexture", 1);
        glowShader.setUniform1i("textureToCheck", 1);
        
        RenderSystem.activeTexture(GL13.GL_TEXTURE1);
        RenderSystem.bindTexture(FBOManager.glowFBO.getColorAttachment()); 
        
        RenderSystem.activeTexture(GL13.GL_TEXTURE0); 
        
        glowShader.setUniform2f("direction", 0.0f, 1.0f);
        ShaderBridge.drawRawQuad(-1, -1, 2, 2);

        // Temizlik
        RenderSystem.activeTexture(GL13.GL_TEXTURE1);
        RenderSystem.bindTexture(0);
        RenderSystem.activeTexture(GL13.GL_TEXTURE0);
        
        GL20.glUseProgram(0);
        RenderSystem.disableBlend();
    }

    private static float[] calculateGaussianWeights(int radius) {
        float[] weights = new float[radius + 1];
        float sum = 0;
        float sigma = radius / 2.0f;
        
        for (int i = 0; i <= radius; i++) {
            weights[i] = (float) Math.exp(-(i * i) / (2 * sigma * sigma));
            sum += weights[i] * (i == 0 ? 1 : 2);
        }
        for (int i = 0; i <= radius; i++) {
            weights[i] /= sum;
        }
        return weights;
    }
}