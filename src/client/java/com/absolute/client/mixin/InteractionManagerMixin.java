package com.absolute.client.mixin;

import com.absolute.client.module.impl.movement.WTap;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public class InteractionManagerMixin {

    @Inject(method = "attackEntity", at = @At("HEAD"))
    public void onAttackEntity(PlayerEntity player, Entity target, CallbackInfo ci) {
        WTap wTap = WTap.getInstance();
        if (wTap != null && wTap.isEnabled()) {
            wTap.onAttack();
        }
    }
}