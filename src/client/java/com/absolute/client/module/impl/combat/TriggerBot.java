package com.absolute.client.module.impl.combat;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

public class TriggerBot extends Module {

    private final BooleanSetting targetPlayers = new BooleanSetting("Target Players", true);
    private final BooleanSetting targetCrystals = new BooleanSetting("Target Crystals", true);
    
    // Fast Crystal geri geldi!
    private final BooleanSetting fastCrystal = new BooleanSetting("Fast Crystal", true);
    
    private final NumberSetting cooldown = new NumberSetting("Cooldown Progress", 100.0, 0.0, 100.0, 1.0);
    private final NumberSetting crystalTPS = new NumberSetting("Crystal TPS", 15.0, 1.0, 20.0, 1.0); 

    private long lastAttackTime = 0;

    public TriggerBot() {
        super("TriggerBot", "100% Vanilla AC Bypass TriggerBot with FastCrystal.", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(targetPlayers);
        addSetting(targetCrystals);
        addSetting(fastCrystal);
        addSetting(cooldown);
        addSetting(crystalTPS);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;
        if (!mc.isWindowFocused()) return;

        HitResult hitResult = mc.crosshairTarget;
        if (hitResult == null || hitResult.getType() != HitResult.Type.ENTITY) return;

        Entity target = ((EntityHitResult) hitResult).getEntity();
        if (!isValidTarget(target)) return;

        boolean isCrystal = target instanceof EndCrystalEntity;
        
        if (isCrystal) {
            // FAST CRYSTAL: Eğer açıksa, bekleme süresini (Delay) tamamen görmezden gelir ve anında patlatır.
            if (!fastCrystal.getValue()) {
                long crystalDelay = (long) (1000 / crystalTPS.getValue());
                if (System.currentTimeMillis() - lastAttackTime < crystalDelay) return;
            }
        } else {
            // Oyuncu vuruşları için orijinal silah bekleme süresi kontrolü
            float requiredCooldown = cooldown.getValue().floatValue() / 100f;
            if (mc.player.getAttackCooldownProgress(0.0f) < requiredCooldown) return;
        }

        performAttack(target);
    }

    private void performAttack(Entity target) {
        if (mc.interactionManager != null && mc.getNetworkHandler() != null) {

            // VULCAN TYPE A (SPRINT) BYPASS
            boolean wasSprinting = mc.player.isSprinting();
            if (wasSprinting) {
                mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
                mc.player.setSprinting(false);
            }

            mc.interactionManager.attackEntity(mc.player, target);
            mc.player.swingHand(Hand.MAIN_HAND);

            mc.player.resetLastAttackedTicks();
            lastAttackTime = System.currentTimeMillis();
        }
    }

    private boolean isValidTarget(Entity entity) {
        if (entity == null || entity == mc.player || entity.isRemoved()) return false;
        
        if (entity instanceof PlayerEntity player) {
            return targetPlayers.getValue() && player.isAlive();
        }
        
        if (entity instanceof EndCrystalEntity) {
            return targetCrystals.getValue();
        }

        return false;
    }
}