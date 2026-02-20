package com.absolute.client.util.render.shaders;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.SimpleFramebuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;

public class OutlineShaderManager {

    private static SimpleFramebuffer silhouetteFBO;
    private static GlShader outlineShader;

    public static void checkSetup() {
        MinecraftClient mc = MinecraftClient.getInstance();
        int w = mc.getWindow().getFramebufferWidth();
        int h = mc.getWindow().getFramebufferHeight();

        if (silhouetteFBO == null || silhouetteFBO.textureWidth != w || silhouetteFBO.textureHeight != h) {
            if (silhouetteFBO != null) silhouetteFBO.delete();
            silhouetteFBO = new SimpleFramebuffer(w, h, true);
            silhouetteFBO.setClearColor(0f, 0f, 0f, 0f);
        }

        if (outlineShader == null) {
            outlineShader = new GlShader("outline.vsh", "outline.fsh");
        }
    }

    public static void beginCapture() {
        checkSetup();
        silhouetteFBO.clear();
        silhouetteFBO.beginWrite(false);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
    }

    public static void endCapture() {
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        MinecraftClient.getInstance().getFramebuffer().beginWrite(false);
    }

    public static void renderOutlines(float outlineWidth) {
        if (silhouetteFBO == null || outlineShader == null) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        int fbW = mc.getWindow().getFramebufferWidth();
        int fbH = mc.getWindow().getFramebufferHeight();

        mc.getFramebuffer().beginWrite(false);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        GL11.glDisable(GL11.GL_DEPTH_TEST);

        outlineShader.use();

        outlineShader.setUniform1i("Sampler0", 0);
        RenderSystem.activeTexture(GL13.GL_TEXTURE0);
        RenderSystem.bindTexture(silhouetteFBO.getColorAttachment());

        outlineShader.setUniform2f("texelSize", 1.0f / fbW, 1.0f / fbH);
        outlineShader.setUniform1f("outlineWidth", outlineWidth);

        ShaderBridge.drawRawQuad(-1, -1, 2, 2);

        GL20.glUseProgram(0);
        RenderSystem.activeTexture(GL13.GL_TEXTURE0);
        RenderSystem.bindTexture(0);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        RenderSystem.disableBlend();
    }

    public static void clearCapture() {
        if (silhouetteFBO != null) {
            silhouetteFBO.clear();
        }
    }

    public static SimpleFramebuffer getSilhouetteFBO() {
        return silhouetteFBO;
    }
}
