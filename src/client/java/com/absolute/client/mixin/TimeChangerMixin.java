package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.render.TimeChanger;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Intercepts World.getTimeOfDay() to override the client-side time for visual effects
 * (sun angle, sky color, etc.) when the TimeChanger module is active.
 */
@Mixin(World.class)
public class TimeChangerMixin {

    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void onGetTimeOfDay(CallbackInfoReturnable<Long> cir) {
        // Only apply on the client (logical side check)
        World self = (World)(Object)this;
        if (!self.isClient()) return;

        TimeChanger timeChanger = ModuleManager.INSTANCE.getModule(TimeChanger.class);
        if (timeChanger != null && timeChanger.isEnabled()) {
            cir.setReturnValue(timeChanger.getOverrideTime());
        }
    }
}
