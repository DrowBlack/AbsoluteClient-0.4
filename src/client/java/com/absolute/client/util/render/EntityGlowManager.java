package com.absolute.client.util.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.SimpleFramebuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

/**
 * EntityGlowManager — Owns the off-screen FBO that entity silhouettes are
 * rendered into, and provides the post-processing blit that applies the glow
 * shader to the main framebuffer.
 *
 * <p>Lifecycle:
 * <ol>
 *   <li>During entity rendering (mixin): {@link #beginWrite()} → render silhouette → {@link #endWrite()}</li>
 *   <li>After all entities: {@link #blitGlow(ShaderUtil, float, float, float)} composites the glow onto the screen.</li>
 * </ol>
 */
public final class EntityGlowManager {

    private static final MinecraftClient mc = MinecraftClient.getInstance();

    // ── FBO ──────────────────────────────────────────────────────────
    private static SimpleFramebuffer silhouetteFBO;

    // ── Fullscreen quad VAO/VBO (allocated once, reused every frame) ─
    private static int quadVAO = -1;
    private static int quadVBO = -1;

    // ── Dirty flag — set true when at least one silhouette was written ─
    private static boolean dirty = false;

    // ─────────────────────────────────────────────────────────────────
    //  FBO management
    // ─────────────────────────────────────────────────────────────────

    /**
     * Ensures the FBO exists and matches the current window size.
     * Safe to call every frame.
     */
    public static void ensureFBO() {
        int w = mc.getWindow().getFramebufferWidth();
        int h = mc.getWindow().getFramebufferHeight();

        if (silhouetteFBO == null
                || silhouetteFBO.textureWidth != w
                || silhouetteFBO.textureHeight != h) {
            if (silhouetteFBO != null) silhouetteFBO.delete();
            silhouetteFBO = new SimpleFramebuffer(w, h, true);
            silhouetteFBO.setClearColor(0f, 0f, 0f, 0f);
        }
    }

    /**
     * Bind the silhouette FBO for writing. Clears it to transparent black.
     * <p>Call this <b>before</b> rendering an entity silhouette into the FBO.
     * The caller is responsible for setting up the desired GL state
     * (disable depth, set shader color, etc.).
     */
    public static void beginWrite() {
        ensureFBO();
        silhouetteFBO.beginWrite(false);
    }

    /**
     * First-of-frame clear. Call <em>once</em> before the first entity in a
     * frame writes into the FBO.
     */
    public static void clearFBO() {
        ensureFBO();
        silhouetteFBO.clear();
        dirty = false;
    }

    /**
     * Unbind the silhouette FBO and re-bind the main Minecraft framebuffer.
     */
    public static void endWrite() {
        dirty = true;
        mc.getFramebuffer().beginWrite(false);
    }

    /**
     * @return The GL texture handle of the silhouette FBO's color attachment.
     */
    public static int getColorAttachment() {
        return silhouetteFBO != null ? silhouetteFBO.getColorAttachment() : 0;
    }

    /** @return true if at least one silhouette was rendered this frame. */
    public static boolean isDirty() {
        return dirty;
    }

    /** Reset the dirty flag at the end of a frame. */
    public static void resetDirty() {
        dirty = false;
    }

    /** Full cleanup — call when the module is disabled. */
    public static void destroy() {
        if (silhouetteFBO != null) {
            silhouetteFBO.delete();
            silhouetteFBO = null;
        }
        dirty = false;
    }

    /** @return The raw FBO object (for advanced usage). */
    public static SimpleFramebuffer getFBO() {
        return silhouetteFBO;
    }

    // ─────────────────────────────────────────────────────────────────
    //  Post-process blit (glow shader)
    // ─────────────────────────────────────────────────────────────────

    /**
     * Applies the glow fragment shader over the silhouette FBO and composites
     * the result onto the main framebuffer using <b>additive blending</b>
     * so the glow looks like neon light.
     *
     * @param glowShader Your loaded {@link ShaderUtil} (core.vert + entity_glow.frag).
     * @param radius     Glow radius (shader uniform).
     * @param divider    Glow falloff divider (shader uniform).
     * @param maxSample  Max sample distance (shader uniform).
     */
    public static void blitGlow(ShaderUtil glowShader, float radius, float divider, float maxSample) {
        if (silhouetteFBO == null || glowShader == null) return;

        int w = mc.getWindow().getFramebufferWidth();
        int h = mc.getWindow().getFramebufferHeight();

        // ── Save GL state (Core Profile — no glPushAttrib) ──────────
        boolean wasBlend = GL11.glGetBoolean(GL11.GL_BLEND);
        boolean wasDepth = GL11.glGetBoolean(GL11.GL_DEPTH_TEST);
        int[] prevBlendSrc = new int[1];
        int[] prevBlendDst = new int[1];
        GL11.glGetIntegerv(GL11.GL_BLEND_SRC, prevBlendSrc);
        GL11.glGetIntegerv(GL11.GL_BLEND_DST, prevBlendDst);

        // ── Set up additive blending for neon glow ──────────────────
        RenderSystem.enableBlend();
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE); // additive
        GL11.glDisable(GL11.GL_DEPTH_TEST);

        // ── Activate glow shader ────────────────────────────────────
        glowShader.init();

        // Bind silhouette FBO color attachment → texture unit 0
        GL13.glActiveTexture(GL13.GL_TEXTURE0);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, silhouetteFBO.getColorAttachment());
        glowShader.setUniformi("u_texture", 0);

        // Set uniforms
        glowShader.setUniformf("texelSize", 1.0f / w, 1.0f / h);
        glowShader.setUniformf("radius", radius);
        glowShader.setUniformf("divider", divider);
        glowShader.setUniformf("maxSample", maxSample);
        // Color white — actual colors come from the FBO texture per-entity
        glowShader.setUniformf("color", 1.0f, 1.0f, 1.0f);

        // ── Draw fullscreen quad ────────────────────────────────────
        drawFullscreenQuad();

        // ── Deactivate shader ───────────────────────────────────────
        glowShader.detach();

        // ── Unbind texture ──────────────────────────────────────────
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);

        // ── Restore GL state ────────────────────────────────────────
        if (!wasBlend) RenderSystem.disableBlend();
        else RenderSystem.enableBlend();

        if (wasDepth) GL11.glEnable(GL11.GL_DEPTH_TEST);
        else GL11.glDisable(GL11.GL_DEPTH_TEST);

        GL11.glBlendFunc(prevBlendSrc[0], prevBlendDst[0]);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }

    // ─────────────────────────────────────────────────────────────────
    //  Raw GL fullscreen quad (-1..1 clip space, UV 0..1)
    //  Uses a persistent VAO/VBO — no Tessellator, no Minecraft shaders.
    // ─────────────────────────────────────────────────────────────────

    private static void drawFullscreenQuad() {
        if (quadVAO == -1) {
            quadVAO = GL30.glGenVertexArrays();
            quadVBO = GL15.glGenBuffers();

            // Two triangles covering the full clip-space quad
            // Layout: vec3 Position, vec2 UV
            float[] verts = {
                // Triangle 1
                -1f, -1f, 0f,   0f, 0f,
                 1f, -1f, 0f,   1f, 0f,
                 1f,  1f, 0f,   1f, 1f,
                // Triangle 2
                -1f, -1f, 0f,   0f, 0f,
                 1f,  1f, 0f,   1f, 1f,
                -1f,  1f, 0f,   0f, 1f
            };

            GL30.glBindVertexArray(quadVAO);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, quadVBO);
            GL15.glBufferData(GL15.GL_ARRAY_BUFFER, verts, GL15.GL_STATIC_DRAW);

            // attrib 0 — Position (vec3)
            GL20.glEnableVertexAttribArray(0);
            GL20.glVertexAttribPointer(0, 3, GL11.GL_FLOAT, false, 20, 0);

            // attrib 1 — UV0 (vec2)
            GL20.glEnableVertexAttribArray(1);
            GL20.glVertexAttribPointer(1, 2, GL11.GL_FLOAT, false, 20, 12);

            GL30.glBindVertexArray(0);
        }

        GL30.glBindVertexArray(quadVAO);
        GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, 6);
        GL30.glBindVertexArray(0);
    }
}
