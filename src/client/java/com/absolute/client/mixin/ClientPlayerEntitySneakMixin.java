package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.movement.Scaffold;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntitySneakMixin {
    
    @Inject(method = "isSneaking", at = @At("HEAD"), cancellable = true)
    private void onIsSneaking(CallbackInfoReturnable<Boolean> cir) {
        // Only apply to local player
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        if (player != net.minecraft.client.MinecraftClient.getInstance().player) {
            return;
        }
        
        Scaffold scaffold = ModuleManager.INSTANCE.getModule(Scaffold.class);
        if (scaffold != null && scaffold.isEnabled() && scaffold.isSneakEnabled()) {
            cir.setReturnValue(true);
        }
    }
}
