package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.combat.Criticals;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public class ClientPlayerInteractionManagerMixin {

    @Inject(method = "attackEntity", at = @At("HEAD"))
    private void onAttackEntity(PlayerEntity player, Entity target, CallbackInfo ci) {
        if (MinecraftClient.getInstance().player == player) {
            Criticals criticals = (Criticals) ModuleManager.INSTANCE.getModule(Criticals.class);
            if (criticals != null && criticals.isEnabled()) {
                criticals.onAttack();
            }
        }
    }
}

