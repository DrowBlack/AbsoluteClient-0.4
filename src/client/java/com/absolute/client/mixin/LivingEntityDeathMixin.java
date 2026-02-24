package com.absolute.client.mixin;

import com.absolute.client.module.impl.client.SoundsModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityDeathMixin {
    
    @Inject(method = "onDeath", at = @At("HEAD"))
    private void onDeath(DamageSource damageSource, CallbackInfo ci) {
        // Only run on client side
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!entity.getWorld().isClient) return;
        
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        
        // Check if player killed this entity
        if (damageSource.getAttacker() != null && damageSource.getAttacker().equals(mc.player)) {
            SoundsModule sounds = SoundsModule.getInstance();
            if (sounds != null) {
                sounds.playKillSound();
            }
        }
    }
}
