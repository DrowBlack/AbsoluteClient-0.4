package com.absolute.client.util.glass;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import org.lwjgl.opengl.GL11;
import java.util.ArrayList;
import java.util.List;

public class KawaseBlur {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static final int BLUR_PASSES = 4;
    
    private static List<GlassFramebufferUtil.ExposedFramebuffer> framebuffers = new ArrayList<>();
    private static int width = 0;
    private static int height = 0;
    
    private static int downShader;
    private static int upShader;
    private static boolean initialized = false;

    private static void init() {
        if (!initialized) {
            downShader = GlassShaderUtil.getShaderProgram("kawase_down");
            upShader = GlassShaderUtil.getShaderProgram("kawase_up");
            initialized = true;
        }
    }

    private static void setupFramebuffers(int newWidth, int newHeight) {
        if (width == newWidth && height == newHeight && !framebuffers.isEmpty()) {
            return;
        }
        cleanup();
        width = newWidth;
        height = newHeight;
        framebuffers = GlassFramebufferUtil.createFramebuffers(width, height, BLUR_PASSES * 2);
    }

    public static int renderBlur(int sourceTexture, float radius) {
        init();
        if (mc.getWindow() == null) return sourceTexture;

        int screenWidth = mc.getWindow().getFramebufferWidth();
        int screenHeight = mc.getWindow().getFramebufferHeight();
        
        setupFramebuffers(screenWidth, screenHeight);

        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        int currentTexture = sourceTexture;

        // Downsample
        for (int i = 0; i < BLUR_PASSES; i++) {
            var targetFb = framebuffers.get(i * 2);
            GlassFramebufferUtil.clearFramebuffer(targetFb);
            
            // 1.21.4 beginWrite: (setViewport)
            targetFb.beginWrite(true);

            GlassShaderUtil.useProgram(downShader);
            GlassShaderUtil.setUniform1i(downShader, "uTexture", 0);
            GlassShaderUtil.setUniform2f(downShader, "resolution", screenWidth, screenHeight);
            GlassShaderUtil.setUniform1f(downShader, "offset", radius * (i + 1));

            GL11.glBindTexture(GL11.GL_TEXTURE_2D, currentTexture);
            drawFullScreenQuad();

            GlassShaderUtil.stopProgram();
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
            currentTexture = targetFb.getColorAttachmentId();
        }

        // Upsample
        for (int i = BLUR_PASSES - 1; i >= 0; i--) {
            var targetFb = framebuffers.get(i * 2 + 1);
            GlassFramebufferUtil.clearFramebuffer(targetFb);
            targetFb.beginWrite(true);

            GlassShaderUtil.useProgram(upShader);
            GlassShaderUtil.setUniform1i(upShader, "uTexture", 0);
            GlassShaderUtil.setUniform2f(upShader, "resolution", screenWidth, screenHeight);
            GlassShaderUtil.setUniform1f(upShader, "offset", radius * (i + 1));

            GL11.glBindTexture(GL11.GL_TEXTURE_2D, currentTexture);
            drawFullScreenQuad();

            GlassShaderUtil.stopProgram();
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
            currentTexture = targetFb.getColorAttachmentId();
        }

        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        
        // Restore main framebuffer
        mc.getFramebuffer().beginWrite(false);

        return currentTexture;
    }

    private static void drawFullScreenQuad() {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);

        buffer.vertex(-1, -1, 0).texture(0, 0);
        buffer.vertex(1, -1, 0).texture(1, 0);
        buffer.vertex(1, 1, 0).texture(1, 1);
        buffer.vertex(-1, 1, 0).texture(0, 1);

        BufferRenderer.draw(buffer.end());
    }

    public static void cleanup() {
        GlassFramebufferUtil.cleanupFramebuffers(framebuffers);
        width = 0;
        height = 0;
    }
}