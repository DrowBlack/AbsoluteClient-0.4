package com.absolute.client.mixin;

import com.absolute.client.module.impl.render.Skybox;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin for ClientWorld to override sky color
 * Updated to use Skybox module with shader effects
 */
@Mixin(ClientWorld.class)
public class ClientWorldMixin {
    
    /**
     * Inject into getSkyColor method to override sky color
     * This method returns an int color code (ARGB format)
     */
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void onGetSkyColor(Vec3d cameraPos, float tickDelta, CallbackInfoReturnable<Integer> cir) {
        Skybox skybox = Skybox.getInstance();
        
        if (skybox != null && skybox.isCustomSkyEnabled()) {
            // Get animated color with shader effects
            cir.setReturnValue(skybox.getSkyColorInt());
        }
    }
}
