package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.movement.Scaffold;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class ClientPlayerEntitySafeWalkMixin {
    
    @Inject(method = "isInSneakingPose", at = @At("HEAD"), cancellable = true)
    private void onIsInSneakingPose(CallbackInfoReturnable<Boolean> cir) {
        Scaffold scaffold = ModuleManager.INSTANCE.getModule(Scaffold.class);
        if (scaffold != null && scaffold.isEnabled() && scaffold.isSafeWalkEnabled()) {
            cir.setReturnValue(true);
        }
    }
}
