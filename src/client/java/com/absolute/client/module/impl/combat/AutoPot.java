package com.absolute.client.module.impl.combat;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.client.network.PendingUpdateManager;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SplashPotionItem;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

public class AutoPot extends Module {
    private final BooleanSetting strength = new BooleanSetting("Strength", true);
    private final BooleanSetting speed = new BooleanSetting("Speed", true);
    private final BooleanSetting fireRes = new BooleanSetting("Fire Resistance", true);
    private final BooleanSetting heal = new BooleanSetting("Instant Healing", true);
    private final NumberSetting health = new NumberSetting("Health", 14.0, 1.0, 20.0, 0.5);
    private final BooleanSetting onlyGround = new BooleanSetting("Only On Ground", true);
    private final BooleanSetting useInventory = new BooleanSetting("Use Inventory", true);
    private final NumberSetting invDelay = new NumberSetting("Inv Delay", 5, 1, 20, 1);
    
    private boolean spoofed = false;
    private float prevPitch = 0;
    private long lastThrow = 0;
    private long lastInvMove = 0;

    public AutoPot() {
        super("AutoPot", "Automatically throws potions", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(strength);
        addSetting(speed);
        addSetting(fireRes);
        addSetting(heal);
        addSetting(health);
        addSetting(onlyGround);
        addSetting(useInventory);
        addSetting(invDelay);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null)
            return;

        // Check ground
        if (onlyGround.getValue() && !mc.player.isOnGround())
            return;

        // Check age (wait for player to spawn)
        if (mc.player.age < 80)
            return;

        // Check delay
        if (System.currentTimeMillis() - lastThrow < 1000)
            return;

        // Set pitch if should throw
        if (shouldThrow() && !spoofed) {
            prevPitch = mc.player.getPitch();
            mc.player.setPitch(90.0f);
            spoofed = true;
        }

        // Throw potions
        if (spoofed && shouldThrow()) {
            throwPotions();
            
            // Reset pitch
            mc.player.setPitch(prevPitch);
            spoofed = false;
            lastThrow = System.currentTimeMillis();
        }
    }

    private boolean shouldThrow() {
        if (mc.player == null)
            return false;

        // Check strength
        if (strength.getValue() && !mc.player.hasStatusEffect(StatusEffects.STRENGTH)) {
            if (isPotionOnHotBar(Potions.STRENGTH))
                return true;
        }

        // Check speed
        if (speed.getValue() && !mc.player.hasStatusEffect(StatusEffects.SPEED)) {
            if (isPotionOnHotBar(Potions.SPEED))
                return true;
        }

        // Check fire resistance
        if (fireRes.getValue() && !mc.player.hasStatusEffect(StatusEffects.FIRE_RESISTANCE)) {
            if (isPotionOnHotBar(Potions.FIRE_RES))
                return true;
        }

        // Check health
        if (heal.getValue()) {
            float currentHealth = mc.player.getHealth() + mc.player.getAbsorptionAmount();
            if (currentHealth < health.getValue() && isPotionOnHotBar(Potions.HEAL))
                return true;
        }

        return false;
    }

    private void throwPotions() {
        if (mc.player == null || mc.player.networkHandler == null)
            return;

        try {
            // Throw strength
            if (strength.getValue() && !mc.player.hasStatusEffect(StatusEffects.STRENGTH)) {
                if (isPotionOnHotBar(Potions.STRENGTH))
                    throwPotion(Potions.STRENGTH);
            }

            // Throw speed
            if (speed.getValue() && !mc.player.hasStatusEffect(StatusEffects.SPEED)) {
                if (isPotionOnHotBar(Potions.SPEED))
                    throwPotion(Potions.SPEED);
            }

            // Throw fire resistance
            if (fireRes.getValue() && !mc.player.hasStatusEffect(StatusEffects.FIRE_RESISTANCE)) {
                if (isPotionOnHotBar(Potions.FIRE_RES))
                    throwPotion(Potions.FIRE_RES);
            }

            // Throw health
            if (heal.getValue()) {
                float currentHealth = mc.player.getHealth() + mc.player.getAbsorptionAmount();
                if (currentHealth < health.getValue() && isPotionOnHotBar(Potions.HEAL))
                    throwPotion(Potions.HEAL);
            }

            // Switch back to original slot
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().selectedSlot));
        } catch (Exception e) {
            // Ignore errors
        }
    }

    private void throwPotion(Potions potion) {
        if (mc.player == null || mc.player.networkHandler == null)
            return;

        try {
            int slot = getPotionSlot(potion);
            if (slot == -1)
                return;

            // Switch to potion slot
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(slot));

            // Throw potion using sequenced packet
            sendSequencedPacket(id -> new PlayerInteractItemC2SPacket(
                Hand.MAIN_HAND, 
                id, 
                mc.player.getYaw(), 
                mc.player.getPitch()
            ));
        } catch (Exception e) {
            // Ignore errors
        }
    }

    private void sendSequencedPacket(SequencedPacketCreator packetCreator) {
        if (mc.player == null || mc.player.networkHandler == null || mc.world == null)
            return;

        try {
            // Use reflection to access PendingUpdateManager
            try {
                var method = mc.world.getClass().getMethod("getPendingUpdateManager");
                method.setAccessible(true);
                PendingUpdateManager manager = (PendingUpdateManager) method.invoke(mc.world);
                PendingUpdateManager pendingUpdateManager = manager.incrementSequence();
                try {
                    int sequence = pendingUpdateManager.getSequence();
                    mc.player.networkHandler.sendPacket(packetCreator.predict(sequence));
                } finally {
                    if (pendingUpdateManager != null) {
                        pendingUpdateManager.close();
                    }
                }
            } catch (Exception e) {
                // Fallback: send with sequence 0
                mc.player.networkHandler.sendPacket(packetCreator.predict(0));
            }
        } catch (Exception e) {
            // Ignore errors
        }
    }

    private boolean isPotionOnHotBar(Potions potion) {
        if (mc.player == null)
            return false;
            
        // Hotbar'da kontrol et (PlayerScreenHandler: 36-44)
        for (int i = 36; i <= 44; i++) {
            if (isStackPotion(mc.player.playerScreenHandler.getSlot(i).getStack(), potion))
                return true;
        }
        
        // useInventory açıksa envanteri de kontrol et
        if (useInventory.getValue()) {
            for (int i = 9; i <= 35; i++) {
                if (isStackPotion(mc.player.playerScreenHandler.getSlot(i).getStack(), potion))
                    return true;
            }
        }
        
        return false;
    }

    private int getPotionSlot(Potions potion) {
        if (mc.player == null)
            return -1;

        // Önce hotbar'da ara (PlayerScreenHandler: 36-44)
        for (int i = 36; i <= 44; i++) {
            if (isStackPotion(mc.player.playerScreenHandler.getSlot(i).getStack(), potion)) {
                return i - 36; // Hotbar inventory index'e çevir (0-8)
            }
        }
        
        // Hotbar'da yoksa ve useInventory açıksa envanteri tara
        if (useInventory.getValue()) {
            // Cooldown kontrolü - çok sık taşıma yapma
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastInvMove < invDelay.getValue().longValue() * 50) {
                return -1; // Henüz cooldown bitmedi
            }
            
            // Envanterden tüm potları hotbar'a taşı
            int targetSlot = refillHotbarFromInventory(potion);
            if (targetSlot != -1) {
                lastInvMove = currentTime;
                return targetSlot;
            }
        }
        
        return -1;
    }
    
    private int refillHotbarFromInventory(Potions potion) {
        if (mc.player == null || mc.interactionManager == null)
            return -1;
        
        try {
            // İlk boş hotbar slotunu bul (PlayerScreenHandler: 36-44)
            int targetHotbarSlot = -1;
            for (int i = 36; i <= 44; i++) {
                if (mc.player.playerScreenHandler.getSlot(i).getStack().isEmpty()) {
                    targetHotbarSlot = i;
                    break;
                }
            }
            
            // Boş slot yoksa son slotu kullan (üzerine yaz)
            if (targetHotbarSlot == -1) {
                targetHotbarSlot = 44; // Son hotbar slotu
            }
            
            // Envanterden TÜM aynı tip potları bu slota taşı
            for (int invSlot = 9; invSlot <= 35; invSlot++) {
                ItemStack stack = mc.player.playerScreenHandler.getSlot(invSlot).getStack();
                if (isStackPotion(stack, potion)) {
                    // Shift+Click ile hotbar'a taşı - otomatik stack yapar
                    mc.interactionManager.clickSlot(
                        mc.player.playerScreenHandler.syncId,
                        invSlot,
                        0,
                        net.minecraft.screen.slot.SlotActionType.QUICK_MOVE,
                        mc.player
                    );
                    
                    // Kısa bekleme - sunucu senkronizasyonu için
                    try {
                        Thread.sleep(10);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
            
            // Taşınan potların olduğu hotbar slotunu bul ve döndür
            for (int i = 36; i <= 44; i++) {
                if (isStackPotion(mc.player.playerScreenHandler.getSlot(i).getStack(), potion)) {
                    return i - 36; // Hotbar inventory index (0-8)
                }
            }
            
            return -1;
        } catch (Exception e) {
            return -1;
        }
    }

    private boolean isStackPotion(ItemStack stack, Potions potion) {
        if (stack == null || stack.isEmpty())
            return false;

        if (!(stack.getItem() instanceof SplashPotionItem))
            return false;

        PotionContentsComponent contents = stack.getOrDefault(
            DataComponentTypes.POTION_CONTENTS, 
            PotionContentsComponent.DEFAULT
        );

        RegistryEntry<StatusEffect> targetEffect = switch (potion) {
            case STRENGTH -> StatusEffects.STRENGTH;
            case SPEED -> StatusEffects.SPEED;
            case FIRE_RES -> StatusEffects.FIRE_RESISTANCE;
            case HEAL -> StatusEffects.INSTANT_HEALTH;
        };

        for (var effect : contents.getEffects()) {
            if (effect.getEffectType() == targetEffect)
                return true;
        }

        return false;
    }

    @Override
    public void onDisable() {
        spoofed = false;
    }

    private enum Potions {
        STRENGTH, SPEED, FIRE_RES, HEAL
    }
}
