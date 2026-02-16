package com.absolute.client.mixin;

import com.absolute.client.module.impl.client.SoundsModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class ClientPlayerEntitySoundsMixin {
    
    @Unique
    private static Entity lastAttackedEntity = null;
    
    @Inject(method = "damage", at = @At("HEAD"))
    private void onDamage(ServerWorld world, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        
        LivingEntity entity = (LivingEntity) (Object) this;
        
        // Check if player attacked this entity
        if (source.getAttacker() != null && source.getAttacker().equals(mc.player)) {
            // Play hit sound
            SoundsModule sounds = SoundsModule.getInstance();
            if (sounds != null) {
                sounds.playHitSound();
            }
            
            // Track for kill sound
            if (entity.getHealth() - amount <= 0) {
                sounds.playKillSound();
            }
        }
        
        // Check if player was damaged (death sound)
        if (entity.equals(mc.player) && entity.getHealth() - amount <= 0) {
            SoundsModule sounds = SoundsModule.getInstance();
            if (sounds != null) {
                sounds.playDeathSound();
            }
        }
    }
}
