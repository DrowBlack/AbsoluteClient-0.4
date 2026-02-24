package com.absolute.client.mixin;

import com.absolute.client.module.impl.render.ShaderESP;
import com.absolute.client.util.render.EntityGlowManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * ShaderESPMixin — hooks EntityRenderDispatcher.render().
 *
 * <p>Two-pass approach:
 * <ol>
 *   <li>The entity renders normally (HEAD does nothing to the render).</li>
 *   <li>At RETURN, if the entity is a valid ESP target, we re-render the entire
 *       entity through the dispatcher into our off-screen silhouette FBO.
 *       A recursion guard prevents infinite loops.</li>
 * </ol>
 *
 * <p>The silhouette is drawn with depth testing disabled (through-walls),
 * a flat shader color, and immediately flushed through our own VCP
 * so vertices go to the FBO, not the main framebuffer.
 */
@Mixin(EntityRenderDispatcher.class)
public abstract class ShaderESPMixin {

    /** Recursion guard — prevents infinite re-render loops. */
    @Unique
    private static boolean absolute$renderingSilhouette = false;

    /**
     * RETURN — After the entity finishes its normal render, draw a coloured
     * silhouette of it into the glow FBO.
     */
    @Inject(method = "render", at = @At("RETURN"))
    private void absolute$renderSilhouetteIntoFBO(
            Entity entity, double x, double y, double z,
            float yaw,
            MatrixStack matrices, VertexConsumerProvider vertexConsumers,
            int light, CallbackInfo ci) {

        // ── Guard: skip if we're already doing the silhouette pass ───
        if (absolute$renderingSilhouette) return;

        ShaderESP esp = ShaderESP.INSTANCE;
        if (esp == null || !esp.isEnabled()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        if (entity == mc.player) return;

        int color = esp.getEntityColor(entity);
        if (color == 0) return;

        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8)  & 0xFF) / 255f;
        float b = ( color        & 0xFF) / 255f;

        absolute$renderingSilhouette = true;
        try {
            // ── Save GL state ───────────────────────────────────────
            boolean wasDepth = GL11.glGetBoolean(GL11.GL_DEPTH_TEST);
            boolean wasBlend = GL11.glGetBoolean(GL11.GL_BLEND);

            // ── Bind our silhouette FBO ──────────────────────────────
            EntityGlowManager.beginWrite();

            // ── Flat silhouette state ────────────────────────────────
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(r, g, b, 1.0f);

            // ── Get our OWN Immediate VCP and flush it ourselves ────
            // We use a separate Immediate so vertices go directly into
            // our FBO on flush, not into MC's batch.
            VertexConsumerProvider.Immediate immediate =
                    mc.getBufferBuilders().getEntityVertexConsumers();

            // Re-render the entity through the full dispatcher pipeline.
            // The recursion guard prevents this from looping.
            EntityRenderDispatcher self = (EntityRenderDispatcher) (Object) this;
            self.render(entity, x, y, z, yaw, matrices, immediate, light);

            // Flush ALL pending vertices NOW, while our FBO is bound.
            immediate.draw();

            // ── Restore GL state ────────────────────────────────────
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            GL11.glDepthMask(true);

            if (wasDepth) GL11.glEnable(GL11.GL_DEPTH_TEST);
            else          GL11.glDisable(GL11.GL_DEPTH_TEST);

            if (wasBlend) RenderSystem.enableBlend();
            else          RenderSystem.disableBlend();

            // ── Return to main framebuffer ───────────────────────────
            EntityGlowManager.endWrite();

        } catch (Exception e) {
            // Safety net — ALWAYS restore main FB and state on error
            try {
                RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
                GL11.glDepthMask(true);
                GL11.glEnable(GL11.GL_DEPTH_TEST);
                EntityGlowManager.endWrite();
            } catch (Exception ignored) {}
        } finally {
            absolute$renderingSilhouette = false;
        }
    }
}
