package com.absolute.client.util.glass;

import net.minecraft.client.gl.SimpleFramebuffer;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.ArrayList;
import java.util.List;

public class GlassFramebufferUtil {
    public static class ExposedFramebuffer extends SimpleFramebuffer {
        public ExposedFramebuffer(int width, int height) {
            super(width, height, true); // 1.21.4: (width, height, useDepth)
        }
        public int getColorAttachmentId() { return this.getColorAttachment(); } // 1.21.4 uses accessor or field check
        public int getFboId() { return this.fbo; }
    }
    
    public static ExposedFramebuffer createFramebuffer(int width, int height) {
        return new ExposedFramebuffer(width, height);
    }

    public static List<ExposedFramebuffer> createFramebuffers(int width, int height, int count) {
        List<ExposedFramebuffer> fbs = new ArrayList<>();
        for (int i = 0; i < count; i++) fbs.add(new ExposedFramebuffer(width, height));
        return fbs;
    }

    public static void resizeIfNeeded(ExposedFramebuffer fb, int w, int h) {
        if (fb.textureWidth != w || fb.textureHeight != h) {
            fb.resize(w, h); // 1.21.4: resize(width, height) - no boolean
        }
    }

    public static void cleanupFramebuffers(List<ExposedFramebuffer> fbs) {
        for (ExposedFramebuffer fb : fbs) fb.delete();
        fbs.clear();
    }

    public static void clearFramebuffer(ExposedFramebuffer fb) {
        GlStateManager._clearColor(0, 0, 0, 0);
        fb.clear(); // 1.21.4: clear() - no arguments
    }
}