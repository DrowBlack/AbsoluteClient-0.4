package com.absolute.client.mixin;

/**
 * EntityGlowRendererMixin — RETIRED.
 *
 * <p>Silhouette rendering is now handled entirely in {@link ShaderESPMixin}
 * at the dispatcher level, which solves the VCP batching problem that
 * caused silhouettes to leak to the main framebuffer.
 */
public abstract class EntityGlowRendererMixin {
}
