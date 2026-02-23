package com.absolute.client.util.glass;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL30;
import java.awt.Color;

public class GlassRenderUtil {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static GlassFramebufferUtil.ExposedFramebuffer captureFramebuffer;
    private static int roundedRectShader;
    private static boolean initialized = false;

    private static void init() {
        if (!initialized) {
            roundedRectShader = GlassShaderUtil.getShaderProgram("glass");
            initialized = true;
        }
    }

    public static void drawGlassRect(DrawContext context, float x, float y, float width, float height, 
                                     float radius, Color color, float blurStrength, float brightness) {
        init();
        if (roundedRectShader == 0 || mc.getWindow() == null) return;

        // CRITICAL SAFETY: Backup entire GL state
        com.absolute.client.util.render.RenderStateDriver.backup();

        int screenWidth = mc.getWindow().getFramebufferWidth();
        int screenHeight = mc.getWindow().getFramebufferHeight();
        float scale = (float) mc.getWindow().getScaleFactor();

        // Framebuffer hazırla
        if (captureFramebuffer == null) {
            captureFramebuffer = GlassFramebufferUtil.createFramebuffer(screenWidth, screenHeight);
        } else {
            GlassFramebufferUtil.resizeIfNeeded(captureFramebuffer, screenWidth, screenHeight);
        }

        // 1. Ekranı kopyala (ThunderHack Blit)
        var mainFb = mc.getFramebuffer();
        GlassFramebufferUtil.clearFramebuffer(captureFramebuffer);
        
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, mainFb.fbo);
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, captureFramebuffer.getFboId());
        GL30.glBlitFramebuffer(0, 0, mainFb.textureWidth, mainFb.textureHeight,
                               0, 0, captureFramebuffer.textureWidth, captureFramebuffer.textureHeight,
                               GL11.GL_COLOR_BUFFER_BIT, GL11.GL_LINEAR);

        // 2. Bulanıklaştırma (Kawase Blur)
        int blurredTexture = KawaseBlur.renderBlur(captureFramebuffer.getColorAttachmentId(), blurStrength);

        // FIX: Switch back to Main Framebuffer and restore Viewport to screen size
        mc.getFramebuffer().beginWrite(true);

        // 3. Shader ile Çizim
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        
        GlassShaderUtil.useProgram(roundedRectShader);
        
        GlassShaderUtil.setUniform1i(roundedRectShader, "uTexture", 0);
        GlassShaderUtil.setUniform2f(roundedRectShader, "resolution", screenWidth, screenHeight);
        GlassShaderUtil.setUniform2f(roundedRectShader, "size", width * scale, height * scale);
        GlassShaderUtil.setUniform2f(roundedRectShader, "location", x * scale, screenHeight - (y + height) * scale);
        GlassShaderUtil.setUniform1f(roundedRectShader, "radius", radius * scale);
        GlassShaderUtil.setUniform1f(roundedRectShader, "brightness", brightness);
        GlassShaderUtil.setUniform4f(roundedRectShader, "color", 
            color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, color.getAlpha() / 255f);

        GL13.glActiveTexture(GL13.GL_TEXTURE0); // Ensure unit 0
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, blurredTexture);
        
        // Quad çizimi
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
        buffer.vertex(-1, -1, 0).texture(0, 0);
        buffer.vertex(1, -1, 0).texture(1, 0);
        buffer.vertex(1, 1, 0).texture(1, 1);
        buffer.vertex(-1, 1, 0).texture(0, 1);
        BufferRenderer.draw(buffer.end());

        // CRITICAL SAFETY: Restore entire GL state
        // This handles disabling shaders, resetting textures, blend, depth, etc.
        com.absolute.client.util.render.RenderStateDriver.restore();
        
        // Restore main framebuffer writing (RenderStateDriver doesn't track FBO binding effectively usually, so we ensure MC's FBO is back)
        mc.getFramebuffer().beginWrite(true);
    }
}