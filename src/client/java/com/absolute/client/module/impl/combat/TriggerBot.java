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
import org.lwjgl.glfw.GLFW;

public class TriggerBot extends Module {

    private final BooleanSetting targetPlayers = new BooleanSetting("Target Players", true);
    private final BooleanSetting targetCrystals = new BooleanSetting("Target Crystals", true);
    private final BooleanSetting fastCrystal = new BooleanSetting("Fast Crystal", true);
    private final NumberSetting cooldown = new NumberSetting("Cooldown Progress", 95.0, 0.0, 100.0, 1.0);
    private final NumberSetting reactionDelay = new NumberSetting("Reaction Delay", 60.0, 0.0, 500.0, 1.0);
    private final NumberSetting crystalTPS = new NumberSetting("Crystal TPS", 15.0, 1.0, 20.0, 1.0); // Kristal vuruş hızı limitlenmeli
    private final BooleanSetting smartAura = new BooleanSetting("Smart Attack", true); // Engel arkası kontrolü

    private long lastAttackTime = 0;

    public TriggerBot() {
        super("TriggerBot", "Crosshair üzerindeki hedefe vurur.", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(targetPlayers);
        addSetting(targetCrystals);
        addSetting(fastCrystal);
        addSetting(cooldown);
        addSetting(reactionDelay);
        addSetting(crystalTPS);
        addSetting(smartAura);
    }

    @Override
    public void onTick() {
        // 1. Temel kontroller
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;
        if (!mc.isWindowFocused()) return;

        // 2. Crosshair hedefi kontrolü
        HitResult hitResult = mc.crosshairTarget;
        if (!(hitResult instanceof EntityHitResult entityHitResult)) return;

        Entity target = entityHitResult.getEntity();
        if (!isValidTarget(target)) return;

        // 3. Smart Aura: Engel/Görüş kontrolü (1.21.4 canSee metodu)
        if (smartAura.getValue() && !mc.player.canSee(target)) return;

        // 4. Kristal vs Oyuncu ayrımı ve Hız kontrolü
        boolean isCrystal = target instanceof EndCrystalEntity;
        
        if (isCrystal) {
            // Kristal için TPS (Ticks Per Second) bazlı vuruş - Paket spamını önler
            long crystalDelay = (long) (1000 / crystalTPS.getValue());
            if (System.currentTimeMillis() - lastAttackTime < crystalDelay) return;
        } else {
            // Oyuncu için Cooldown kontrolü
            if (mc.player.getAttackCooldownProgress(0.5f) < (cooldown.getValue().floatValue() / 100f)) return;
            
            // Reaksiyon gecikmesi
            if (System.currentTimeMillis() - lastAttackTime < reactionDelay.getValue().longValue()) return;
        }

        // 5. Saldırı ve Paket yönetimi
        performAttack(target);
    }

    private void performAttack(Entity target) {
        // 1.21.4'te paketleri düzgün göndermek için interactionManager kullanıyoruz
        if (mc.interactionManager != null) {
            // Attack Entity (Saldırı paketi)
            mc.interactionManager.attackEntity(mc.player, target);
            
            // Swing (El sallama paketi) - Önce vurup sonra sallamak bazı AC'leri bypass eder
            mc.player.swingHand(Hand.MAIN_HAND);
            
            lastAttackTime = System.currentTimeMillis();
        }
    }

    private boolean isValidTarget(Entity entity) {
        if (entity == null || !entity.isAlive() || entity == mc.player) return false;
        
        // Arkadaş listesi kontrolü buraya eklenebilir (AbsoluteClient FriendSystem)
        
        if (entity instanceof PlayerEntity) return targetPlayers.getValue();
        if (entity instanceof EndCrystalEntity) return targetCrystals.getValue();

        return false;
    }
}