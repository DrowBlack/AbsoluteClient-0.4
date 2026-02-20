package com.absolute.client.module.impl.combat;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import java.util.Random;

public class TriggerBot extends Module {

    private final NumberSetting attackRange = new NumberSetting("Range", 3.0, 1.0, 7.0, 0.1);
    private final BooleanSetting smartCrit = new BooleanSetting("SmartCrit", false);
    private final BooleanSetting ignoreWalls = new BooleanSetting("IgnoreWalls", false);
    // PauseEating not implemented as requires Mixin to check "isUsingItem" robustly or just mc.player.isUsingItem()
    private final NumberSetting minDelay = new NumberSetting("MinDelay", 2, 0, 20, 1);
    private final NumberSetting maxDelay = new NumberSetting("MaxDelay", 13, 0, 20, 1);

    private int delayTimer;
    private final Random random = new Random();

    public TriggerBot() {
        super("TriggerBot", "Automatically attacks when looking at an entity.", Category.COMBAT, 0);
        addSetting(attackRange);
        addSetting(smartCrit);
        addSetting(ignoreWalls);
        addSetting(minDelay);
        addSetting(maxDelay);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        
        if (mc.player.isUsingItem()) return; // Pause while eating/drinking

        if (delayTimer > 0) {
            delayTimer--;
            return;
        }

        Entity target = getTarget();
        if (target != null) {
            boolean shouldAttack = true;
            
            // SmartCrit logic
            if (smartCrit.getValue()) {
                 if (!canCrit()) {
                     // If we can't crit, maybe we shouldn't attack yet?
                     // Or just attack anyway? ThunderHack logic implies skipping if not crit condition
                     // "if (!autoCrit()) { if (delay > 0) return; }"
                     // But ThunderHack's autoCrit() checks if we SHOULD crit.
                     // Simplified: if we are falling, attack.
                     if (mc.player.fallDistance <= 0.0F && !mc.player.isOnGround() && !mc.player.isClimbing() && !mc.player.isTouchingWater()) {
                          // Waiting for fall
                          shouldAttack = false;
                     }
                 }
            }
            
            if (shouldAttack && mc.player.getAttackCooldownProgress(0.5f) >= 1.0f) {
                mc.interactionManager.attackEntity(mc.player, target);
                mc.player.swingHand(Hand.MAIN_HAND);
                // Random delay
                int min = minDelay.getValue().intValue();
                int max = maxDelay.getValue().intValue();
                delayTimer = min + random.nextInt(Math.max(1, max - min + 1));
            }
        }
    }

    private Entity getTarget() {
        // Use crosshair target or raycast
        if (ignoreWalls.getValue()) {
            // Raycast ignoring blocks? Simple way: look for entities in look vec
            // For now, simpler implementation: use crosshair but check distance
             HitResult res = mc.player.raycast(attackRange.getValue(), 0, false); 
             // Logic for entity raycast through walls requires ProjectileUtil or custom raycast.
             // Sticking to crosshair for safety for now unless user demanded strict port.
             // ThunderHack uses "Managers.PLAYER.getRtxTarget(...)".
             // We'll stick to mc.crosshairTarget for now as it's standard.
        }
        
        HitResult hit = mc.crosshairTarget;
        if (hit instanceof EntityHitResult ehr) {
            Entity e = ehr.getEntity();
            if (mc.player.distanceTo(e) <= attackRange.getValue()) {
                 if (e instanceof LivingEntity || e instanceof EndCrystalEntity) {
                     // Check friends if Manager exists
                     return e;
                 }
            }
        }
        return null;
    }

    private boolean canCrit() {
        return !mc.player.isOnGround() 
            && !mc.player.isClimbing() 
            && !mc.player.isTouchingWater() 
            && !mc.player.hasStatusEffect(StatusEffects.BLINDNESS) 
            && mc.player.fallDistance > 0.0F 
            && !mc.player.isRiding();
    }
}
