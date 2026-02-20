package com.absolute.client.mixin;

import com.absolute.client.module.impl.render.Skybox;
import net.minecraft.client.render.DimensionEffects;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mixin for DimensionEffects to override sky color
 * Updated to use Skybox module with shader effects
 */
@Mixin(DimensionEffects.class)
public class DimensionEffectsMixin {
    
    /**
     * Inject into getSkyColor method to override sky color
     * 
     * @param skyAngle The angle of the sky (time of day)
     * @param cir Callback info returnable containing the original Vec3d color
     */
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void onGetSkyColor(float skyAngle, CallbackInfoReturnable<Vec3d> cir) {
        Skybox skybox = Skybox.getInstance();
        
        // Check if module is enabled and custom sky color is active
        if (skybox != null && skybox.isCustomSkyEnabled()) {
            // Override the sky color with animated shader effects
            cir.setReturnValue(skybox.getSkyColor());
        }
    }
}
