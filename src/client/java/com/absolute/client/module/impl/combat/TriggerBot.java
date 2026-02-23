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
import net.minecraft.util.hit.HitResult;

public class TriggerBot extends Module {

    private final BooleanSetting targetPlayers = new BooleanSetting("Target Players", true);
    private final BooleanSetting targetCrystals = new BooleanSetting("Target Crystals", true);
    private final BooleanSetting fastCrystal = new BooleanSetting("Fast Crystal", true); // Kristal için cooldownu yok sayar
    private final NumberSetting cooldown = new NumberSetting("Cooldown Progress", 90.0, 0.0, 100.0, 1.0);
    private final NumberSetting chance = new NumberSetting("Chance", 100.0, 0.0, 100.0, 1.0);
    private final NumberSetting reactionDelay = new NumberSetting("Reaction Delay", 0.0, 0.0, 500.0, 1.0); // Ayarlanabilir gecikme
    private final BooleanSetting requireWeapon = new BooleanSetting("Require Weapon", true);

    private long lastAttackTime = 0;

    public TriggerBot() {
        super("TriggerBot", "Otomatik vuruş yapar.", Category.COMBAT, 0);
        addSetting(targetPlayers);
        addSetting(targetCrystals);
        addSetting(fastCrystal);
        addSetting(cooldown);
        addSetting(chance);
        addSetting(reactionDelay);
        addSetting(requireWeapon);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;
        if (!mc.isWindowFocused()) return;

        // Crosshair kontrolü
        HitResult hitResult = mc.crosshairTarget;
        if (!(hitResult instanceof EntityHitResult entityHitResult)) return;

        Entity target = entityHitResult.getEntity();
        if (!isValidTarget(target)) return;

        // Silah kontrolü (Sadece oyunculara vururken veya ayar açıksa geçerli)
        if (requireWeapon.getValue() && target instanceof PlayerEntity) {
            if (!(mc.player.getMainHandStack().getItem() instanceof SwordItem || 
                  mc.player.getMainHandStack().getItem() instanceof AxeItem)) {
                return;
            }
        }

        // Kristal ise ve Fast Crystal açıksa bekleme süresini atla
        boolean isCrystal = target instanceof EndCrystalEntity;
        if (!(isCrystal && fastCrystal.getValue())) {
            if (mc.player.getAttackCooldownProgress(0.5f) < (cooldown.getValue().floatValue() / 100f)) {
                return;
            }
        }

        // Gecikme ve Şans kontrolü
        if (System.currentTimeMillis() - lastAttackTime >= reactionDelay.getValue().longValue()) {
            if (Math.random() * 100 <= chance.getValue().doubleValue()) {
                
                // 1.21.4 Attack logic
                mc.interactionManager.attackEntity(mc.player, target);
                mc.player.swingHand(Hand.MAIN_HAND);
                
                lastAttackTime = System.currentTimeMillis();
            }
        }
    }

    private boolean isValidTarget(Entity entity) {
        if (entity == null || !entity.isAlive()) return false;
        if (entity == mc.player) return false;

        if (entity instanceof PlayerEntity) return targetPlayers.getValue();
        if (entity instanceof EndCrystalEntity) return targetCrystals.getValue();

        return false;
    }
}