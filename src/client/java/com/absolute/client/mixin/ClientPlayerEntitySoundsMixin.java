package com.absolute.client.mixin;

import com.absolute.client.module.impl.client.SoundsModule;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntitySoundsMixin {
    
    @Unique
    private float lastHealth = 20.0f;
    
    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        
        // Check if player died (death sound)
        if (player.getHealth() <= 0 && lastHealth > 0) {
            SoundsModule sounds = SoundsModule.getInstance();
            if (sounds != null) {
                sounds.playDeathSound();
            }
        }
        
        lastHealth = player.getHealth();
    }
}
