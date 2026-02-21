package com.absolute.client.mixin;

import com.absolute.client.module.impl.misc.Reach;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {

    @Inject(method = "getEntityInteractionRange", at = @At("RETURN"), cancellable = true)
    public void onGetEntityInteractionRange(CallbackInfoReturnable<Double> cir) {
        Reach reach = Reach.getInstance();
        if (reach != null && reach.isEnabled()) {
            cir.setReturnValue(cir.getReturnValue() + reach.getExtraReach());
        }
    }
}