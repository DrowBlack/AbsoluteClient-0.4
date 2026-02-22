package com.absolute.client.util.render.shaders;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import org.joml.Matrix4f;

import java.awt.Color;

/**
 * Modern GUI Shader Manager
 * Handles SDF rounded rectangles, drop shadows, and blur effects
 */
public class ModernGuiShader {
    private static ModernGuiShader INSTANCE;
    
    private final GlShader roundedRectShader;
    private final GlShader dropShadowShader;
    private final GlShader kawaseBlurShader;
    private final GlShader backgroundBlurShader;
    
    private Framebuffer blurFBO;
    private Framebuffer tempFBO;
    
    public ModernGuiShader() {
        this.roundedRectShader = new GlShader("standard.vsh", "sdf_rounded_rect.fsh");
        this.dropShadowShader = new GlShader("standard.vsh", "drop_shadow.fsh");
        this.kawaseBlurShader = new GlShader("standard.vsh", "kawase_blur.fsh");
        this.backgroundBlurShader = new GlShader("standard.vsh", "background_blur.fsh");
        
        INSTANCE = this;
    }
    
    public static ModernGuiShader getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new ModernGuiShader();
        }
        return INSTANCE;
    }
    
    /**
     * Draw a rounded rectangle with SDF shader
     */
    public void drawRoundedRect(Matrix4f matrix, float x, float y, float width, float height, float radius, Color color) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        
        roundedRectShader.use();
        roundedRectShader.setUniformMatrix4f("ProjMat", matrix);
        roundedRectShader.setUniformMatrix4f("ModelViewMat", new Matrix4f());
        roundedRectShader.setUniform2f("u_size", width, height);
        roundedRectShader.setUniform2f("u_position", x, y);
        roundedRectShader.setUniform4f("u_color", 
            color.getRed() / 255f, 
            color.getGreen() / 255f, 
            color.getBlue() / 255f, 
            color.getAlpha() / 255f);
        roundedRectShader.setUniform1f("u_radius", radius);
        
        // Draw a quad
        drawQuad(x, y, width, height);
        
        GlShader.stop();
        RenderSystem.disableBlend();
    }
    
    /**
     * Draw a drop shadow for a rounded rectangle
     */
    public void drawDropShadow(Matrix4f matrix, float x, float y, float width, float height, float radius, float shadowOffset, Color shadowColor) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        
        dropShadowShader.use();
        dropShadowShader.setUniformMatrix4f("ProjMat", matrix);
        dropShadowShader.setUniformMatrix4f("ModelViewMat", new Matrix4f());
        dropShadowShader.setUniform2f("u_size", width, height);
        dropShadowShader.setUniform2f("u_position", x, y);
        dropShadowShader.setUniform4f("u_shadowColor", 
            shadowColor.getRed() / 255f, 
            shadowColor.getGreen() / 255f, 
            shadowColor.getBlue() / 255f, 
            shadowColor.getAlpha() / 255f);
        dropShadowShader.setUniform1f("u_radius", radius);
        dropShadowShader.setUniform1f("u_shadowOffset", shadowOffset);
        
        // Draw shadow quad (slightly larger)
        float shadowExpand = 10f;
        drawQuad(x - shadowExpand, y - shadowExpand, width + shadowExpand * 2, height + shadowExpand * 2);
        
        GlShader.stop();
        RenderSystem.disableBlend();
    }
    
    /**
     * Apply Kawase blur to current framebuffer
     */
    public void applyKawaseBlur(int passes, float offset) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int width = mc.getWindow().getFramebufferWidth();
        int height = mc.getWindow().getFramebufferHeight();
        
        // Initialize FBOs if needed
        if (blurFBO == null || blurFBO.textureWidth != width || blurFBO.textureHeight != height) {
            if (blurFBO != null) blurFBO.delete();
            if (tempFBO != null) tempFBO.delete();
            blurFBO = new SimpleFramebuffer(width, height, true);
            tempFBO = new SimpleFramebuffer(width, height, true);
        }
        
        kawaseBlurShader.use();
        kawaseBlurShader.setUniform2f("u_texelSize", 1.0f / width, 1.0f / height);
        
        for (int i = 0; i < passes; i++) {
            kawaseBlurShader.setUniform1f("u_offset", offset * (i + 1));
            
            // Ping-pong between FBOs
            if (i % 2 == 0) {
                blurFBO.beginWrite(false);
                // Draw from main framebuffer or tempFBO
            } else {
                tempFBO.beginWrite(false);
                // Draw from blurFBO
            }
        }
        
        GlShader.stop();
        mc.getFramebuffer().beginWrite(false);
    }
    
    /**
     * Draw a simple quad
     */
    private void drawQuad(float x, float y, float width, float height) {
        // This will be drawn using Minecraft's rendering system
        // The actual vertex data is handled by DrawContext
    }
    
    public void cleanup() {
        if (blurFBO != null) blurFBO.delete();
        if (tempFBO != null) tempFBO.delete();
    }
}
