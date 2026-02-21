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
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;

public class AutoPot extends Module {
    private final BooleanSetting strength = new BooleanSetting("Strength", true);
    private final BooleanSetting speed = new BooleanSetting("Speed", true);
    private final BooleanSetting fireRes = new BooleanSetting("Fire Resistance", true);
    private final BooleanSetting heal = new BooleanSetting("Instant Healing", true);
    private final NumberSetting health = new NumberSetting("Health", 14.0, 1.0, 20.0, 0.5);
    private final BooleanSetting onlyGround = new BooleanSetting("Only On Ground", true);
    
    private boolean spoofed = false;
    private float prevPitch = 0;
    private long lastThrow = 0;
    private long lastRefillCheck = 0;

    public AutoPot() {
        super("AutoPot", "Automatically throws potions", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(strength);
        addSetting(speed);
        addSetting(fireRes);
        addSetting(heal);
        addSetting(health);
        addSetting(onlyGround);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null)
            return;

        // Check for refill every 500ms
        if (System.currentTimeMillis() - lastRefillCheck > 500) {
            refillHotbarPotions();
            lastRefillCheck = System.currentTimeMillis();
        }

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

    private void refillHotbarPotions() {
        if (mc.player == null || mc.player.networkHandler == null)
            return;

        // Check each potion type
        if (heal.getValue()) {
            refillPotionType(Potions.HEAL);
        }
        if (strength.getValue()) {
            refillPotionType(Potions.STRENGTH);
        }
        if (speed.getValue()) {
            refillPotionType(Potions.SPEED);
        }
        if (fireRes.getValue()) {
            refillPotionType(Potions.FIRE_RES);
        }
    }

    private void refillPotionType(Potions potion) {
        if (mc.player == null || mc.player.networkHandler == null)
            return;

        // Check if hotbar has this potion
        boolean hasInHotbar = false;
        for (int i = 0; i < 9; i++) {
            if (isStackPotion(mc.player.getInventory().getStack(i), potion)) {
                hasInHotbar = true;
                break;
            }
        }

        // If no potion in hotbar, move all from inventory
        if (!hasInHotbar) {
            moveAllPotionsToHotbar(potion);
        }
    }

    private void moveAllPotionsToHotbar(Potions potion) {
        if (mc.player == null || mc.player.networkHandler == null)
            return;

        try {
            int syncId = mc.player.currentScreenHandler.syncId;
            
            // Find all potions in inventory (slots 9-35)
            for (int i = 9; i < 36; i++) {
                if (isStackPotion(mc.player.getInventory().getStack(i), potion)) {
                    // Find empty hotbar slot
                    int targetSlot = findEmptyHotbarSlot();
                    if (targetSlot == -1)
                        break; // No more space in hotbar
                    
                    // Quick swap using QUICK_MOVE
                    mc.player.networkHandler.sendPacket(new ClickSlotC2SPacket(
                        syncId, 0, i, 0,
                        SlotActionType.QUICK_MOVE,
                        mc.player.getInventory().getStack(i).copy(),
                        new Int2ObjectArrayMap<>()
                    ));
                }
            }
        } catch (Exception e) {
            // Ignore errors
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
                if (currentHealth < health.getValue() && isPotionOnHotBar(Potions.HEAL)) {
                    throwPotion(Potions.HEAL);
                    // Only refill instant health
                    refillPotionType(Potions.HEAL);
                }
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
        return getPotionSlot(potion) != -1;
    }

    private int getPotionSlot(Potions potion) {
        if (mc.player == null)
            return -1;

        // Only check hotbar (0-8)
        for (int i = 0; i < 9; i++) {
            if (isStackPotion(mc.player.getInventory().getStack(i), potion))
                return i;
        }
        
        return -1;
    }

    private int findEmptyHotbarSlot() {
        if (mc.player == null)
            return -1;
        
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack == null || stack.isEmpty())
                return i;
        }
        return -1;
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
