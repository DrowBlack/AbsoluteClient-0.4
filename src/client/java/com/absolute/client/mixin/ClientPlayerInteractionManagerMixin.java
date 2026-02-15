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
            
            // Update Target HUD
            if (target instanceof net.minecraft.entity.LivingEntity livingEntity) {
                com.absolute.client.module.impl.hud.TargetHudModule targetHud = 
                    (com.absolute.client.module.impl.hud.TargetHudModule) ModuleManager.INSTANCE.getModule(
                        com.absolute.client.module.impl.hud.TargetHudModule.class);
                if (targetHud != null && targetHud.isEnabled()) {
                    targetHud.setTarget(livingEntity);
                }
                
                // Update Combo Counter
                com.absolute.client.module.impl.hud.ComboCounterHudModule comboCounter = 
                    (com.absolute.client.module.impl.hud.ComboCounterHudModule) ModuleManager.INSTANCE.getModule(
                        com.absolute.client.module.impl.hud.ComboCounterHudModule.class);
                if (comboCounter != null && comboCounter.isEnabled()) {
                    comboCounter.onHit(livingEntity);
                }
                
                // Update Reach Display
                com.absolute.client.module.impl.hud.ReachDisplayHudModule reachDisplay = 
                    (com.absolute.client.module.impl.hud.ReachDisplayHudModule) ModuleManager.INSTANCE.getModule(
                        com.absolute.client.module.impl.hud.ReachDisplayHudModule.class);
                if (reachDisplay != null && reachDisplay.isEnabled()) {
                    reachDisplay.onHit(target);
                }
            }
        }
    }
}
