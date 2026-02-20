package com.absolute.client.module.impl.combat;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.SwordItem;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;

public class TriggerBot extends Module {

    private final BooleanSetting targetPlayers = new BooleanSetting("Target Players", true);
    private final BooleanSetting targetCrystals = new BooleanSetting("Target Crystals", true);
    private final NumberSetting cooldown = new NumberSetting("Cooldown Progress", 90.0, 0.0, 100.0, 1.0);
    private final NumberSetting chance = new NumberSetting("Chance", 100.0, 0.0, 100.0, 1.0);
    private final BooleanSetting requireWeapon = new BooleanSetting("Require Weapon", true);
    private final BooleanSetting inAir = new BooleanSetting("In Air", false);

    private long lastAttackTime = 0;
    private final long reactionDelay = 50; 

    public TriggerBot() {
        super("TriggerBot", "Attacks entities when looking at them", Category.COMBAT, 0);
        addSetting(targetPlayers);
        addSetting(targetCrystals);
        addSetting(cooldown);
        addSetting(chance);
        addSetting(requireWeapon);
        addSetting(inAir);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;
        if (!mc.isWindowFocused()) return;

        if (!inAir.getValue() && !mc.player.isOnGround()) return;

        if (requireWeapon.getValue()) {
            if (!(mc.player.getMainHandStack().getItem() instanceof SwordItem) && 
                !(mc.player.getMainHandStack().getItem() instanceof AxeItem)) {
                return;
            }
        }

        if (mc.player.getAttackCooldownProgress(0.5f) < (cooldown.getValue().floatValue() / 100f)) {
            return;
        }

        if (mc.crosshairTarget instanceof EntityHitResult hitResult) {
            Entity target = hitResult.getEntity();

            if (!isValidTarget(target)) return;

            if (System.currentTimeMillis() - lastAttackTime >= reactionDelay) {
                if (Math.random() * 100 <= chance.getValue().doubleValue()) {
                    
                    mc.interactionManager.attackEntity(mc.player, target);
                    mc.player.swingHand(Hand.MAIN_HAND);
                    lastAttackTime = System.currentTimeMillis();
                }
            }
        }
    }

    private boolean isValidTarget(Entity entity) {
        if (entity == mc.player || !entity.isAlive()) return false;

        if (entity instanceof PlayerEntity) {
            return targetPlayers.getValue();
        }

        if (entity instanceof EndCrystalEntity) {
            return targetCrystals.getValue();
        }

        return false;
    }
}