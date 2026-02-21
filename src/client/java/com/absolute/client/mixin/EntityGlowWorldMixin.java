package com.absolute.client.mixin;

import com.absolute.client.module.impl.render.ShaderESP;
import com.absolute.client.util.render.EntityGlowManager;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * EntityGlowWorldMixin — FBO lifecycle + Post-processing pass.
 *
 * <p>Two injections into {@link WorldRenderer#render}:
 * <ol>
 *   <li><b>HEAD</b> — Clear the silhouette FBO so the new frame starts fresh.</li>
 *   <li><b>RETURN</b> — Apply the glow shader and blit onto the main framebuffer.</li>
 * </ol>
 */
@Mixin(WorldRenderer.class)
public abstract class EntityGlowWorldMixin {

    /**
     * HEAD — Clear the silhouette FBO at the very start of world rendering,
     * before any entities are dispatched.
     */
    @Inject(method = "render", at = @At("HEAD"))
    private void absolute$prepareGlowFBO(CallbackInfo ci) {
        ShaderESP esp = ShaderESP.INSTANCE;
        if (esp == null || !esp.isEnabled()) return;

        esp.prepareFrame();
    }

    /**
     * RETURN — After all entities have been rendered (and silhouettes captured),
     * apply the glow shader and composite onto the screen.
     */
    @Inject(method = "render", at = @At("RETURN"))
    private void absolute$applyEntityGlow(CallbackInfo ci) {
        ShaderESP esp = ShaderESP.INSTANCE;
        if (esp == null || !esp.isEnabled()) return;

        if (!EntityGlowManager.isDirty()) return;

        // Delegate to the ShaderESP module which owns the shader + uniforms
        esp.applyGlowPostProcess();

        // Reset for next frame
        EntityGlowManager.resetDirty();
    }
}
