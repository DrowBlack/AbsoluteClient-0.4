package com.absolute.client.mixin;

import com.absolute.client.module.impl.movement.Timer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderTickCounter.Dynamic.class)
public class TimerMixin {

    @Shadow
    private float lastFrameDuration;

    @Inject(method = "beginRenderTick(JZ)I", at = @At("RETURN"))
    private void onBeginRenderTick(long timeMillis, boolean tick, CallbackInfoReturnable<Integer> cir) {
        Timer timer = Timer.getInstance();
        if (timer != null && timer.isEnabled()) {
            float timerSpeed = timer.speed.getValue().floatValue();
            if (timerSpeed > 0 && timerSpeed != 1.0f) {
                this.lastFrameDuration *= timerSpeed;
            }
        }
    }
}