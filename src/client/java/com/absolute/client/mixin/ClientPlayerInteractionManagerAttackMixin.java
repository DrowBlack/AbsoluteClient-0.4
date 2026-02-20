package com.absolute.client.mixin;

import com.absolute.client.module.impl.client.SoundsModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public class ClientPlayerInteractionManagerAttackMixin {
    
    @Inject(method = "attackEntity", at = @At("HEAD"))
    private void onAttackEntity(PlayerEntity player, Entity target, CallbackInfo ci) {
        SoundsModule sounds = SoundsModule.getInstance();
        if (sounds != null) {
            sounds.playHitSound();
        }
        
        // Handle FakePlayer damage - ONLY for our specific FakePlayer
        if (target instanceof OtherClientPlayerEntity fakePlayer) {
            // Check if this is OUR FakePlayer by UUID
            if (!fakePlayer.getUuid().toString().equals("66123666-6666-6666-6666-666666666600")) {
                return; // Not our FakePlayer, ignore
            }
            
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player != null && mc.world != null && fakePlayer.hurtTime == 0) {
                // Play hurt sound
                mc.world.playSound(mc.player, fakePlayer.getX(), fakePlayer.getY(), fakePlayer.getZ(), 
                    SoundEvents.ENTITY_PLAYER_HURT, SoundCategory.PLAYERS, 1f, 1f);
                
                // Play crit sound if applicable
                if (mc.player.fallDistance > 0 || !mc.player.isOnGround()) {
                    mc.world.playSound(mc.player, fakePlayer.getX(), fakePlayer.getY(), fakePlayer.getZ(), 
                        SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 1f, 1f);
                }
                
                // Apply damage
                fakePlayer.hurtTime = 10;
                
                // Calculate damage (simplified - fixed damage for testing)
                float damage = 5.0f; // Fixed damage amount
                
                // Apply damage to health
                float currentHealth = fakePlayer.getHealth();
                float absorption = fakePlayer.getAbsorptionAmount();
                
                if (absorption > 0) {
                    float absorbDamage = Math.min(absorption, damage);
                    fakePlayer.setAbsorptionAmount(absorption - absorbDamage);
                    damage -= absorbDamage;
                }
                
                if (damage > 0) {
                    // NEVER let health go below 1.0
                    fakePlayer.setHealth(Math.max(1.0f, currentHealth - damage));
                }
                
                // Trigger damage animation
                try {
                    fakePlayer.onDamaged(mc.world.getDamageSources().playerAttack(mc.player));
                } catch (Exception e) {
                    // Ignore
                }
            }
        }
    }
}
