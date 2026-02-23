package com.absolute.client.util.render.shaders;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.SimpleFramebuffer;

public class FBOManager {
    public static SimpleFramebuffer glowFBO;
    public static SimpleFramebuffer blurFBO;

    public static void checkSetup() {
        MinecraftClient mc = MinecraftClient.getInstance();
        int width = mc.getWindow().getFramebufferWidth();
        int height = mc.getWindow().getFramebufferHeight();

        if (glowFBO == null || glowFBO.textureWidth != width || glowFBO.textureHeight != height) {
            if (glowFBO != null) glowFBO.delete();
            if (blurFBO != null) blurFBO.delete();

            glowFBO = new SimpleFramebuffer(width, height, true);
            blurFBO = new SimpleFramebuffer(width, height, true);
            
            glowFBO.setClearColor(0f, 0f, 0f, 0f);
            blurFBO.setClearColor(0f, 0f, 0f, 0f);
        }
    }
}