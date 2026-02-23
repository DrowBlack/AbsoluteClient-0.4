package com.absolute.client.mixin;

import com.absolute.client.module.impl.render.Atmosphere;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.Properties.class)
public class ClientWorldPropertiesMixin {

    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void onGetTimeOfDay(CallbackInfoReturnable<Long> cir) {
        Atmosphere atmosphere = Atmosphere.getInstance();
        if (atmosphere != null && atmosphere.isEnabled() && atmosphere.customTime.getValue()) {
            // Oyunun zamanını client ayarlarındaki değerle eziyoruz
            cir.setReturnValue(atmosphere.timeOfDay.getValue().longValue());
        }
    }
}