package com.absolute.client.module.impl.combat;

import com.absolute.client.mixin.PlayerInventoryAccessor;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

import java.util.stream.StreamSupport;

public class AutoPot extends Module {
    // Health Settings
    private final NumberSetting health = new NumberSetting("Health", 14.0, 1.0, 20.0, 0.5);
    private final BooleanSetting absorption = new BooleanSetting("Count Absorption", true);
    
    // Potion Settings
    private final ModeSetting potionType = new ModeSetting("Potion Type", "Health", "Health", "Health II", "Regen", "Speed", "Strength");
    private final BooleanSetting onlyInCombat = new BooleanSetting("Only In Combat", false);
    private final NumberSetting combatRange = new NumberSetting("Combat Range", 10.0, 5.0, 20.0, 1.0);
    
    // Throw Settings
    private final ModeSetting throwMode = new ModeSetting("Throw Mode", "Normal", "Normal", "Silent", "Legit");
    private final NumberSetting throwDelay = new NumberSetting("Throw Delay", 0, 0, 20, 1);
    private final BooleanSetting lookDown = new BooleanSetting("Look Down", true);
    private final NumberSetting pitch = new NumberSetting("Pitch", 90.0, 45.0, 90.0, 1.0);
    
    // Switch Settings
    private final BooleanSetting autoSwitch = new BooleanSetting("Auto Switch", true);
    private final BooleanSetting switchBack = new BooleanSetting("Switch Back", true);
    private final NumberSetting switchDelay = new NumberSetting("Switch Delay", 0, 0, 10, 1);
    
    // Safety Settings
    private final BooleanSetting groundCheck = new BooleanSetting("Ground Check", false);
    private final BooleanSetting pauseInInventory = new BooleanSetting("Pause In Inventory", false);
    private final BooleanSetting pauseEating = new BooleanSetting("Pause Eating", true);
    
    // Bypass Settings
    private final BooleanSetting bypassMode = new BooleanSetting("Bypass Mode", false);
    private final BooleanSetting rotateBack = new BooleanSetting("Rotate Back", true);
    private final BooleanSetting checkEffects = new BooleanSetting("Check Effects", true);
    
    private int throwTimer = 0;
    private int switchTimer = 0;
    private int previousSlot = -1;
    private float prevYaw = 0;
    private float prevPitch = 0;
    private boolean shouldRotateBack = false;

    public AutoPot() {
        super("AutoPot", "Automatically throws healing potions", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN);
        
        // Health
        addSetting(health);
        addSetting(absorption);
        
        // Potion
        addSetting(potionType);
        addSetting(onlyInCombat);
        addSetting(combatRange);
        
        // Throw
        addSetting(throwMode);
        addSetting(throwDelay);
        addSetting(lookDown);
        addSetting(pitch);
        
        // Switch
        addSetting(autoSwitch);
        addSetting(switchBack);
        addSetting(switchDelay);
        
        // Safety
        addSetting(groundCheck);
        addSetting(pauseInInventory);
        addSetting(pauseEating);
        
        // Bypass
        addSetting(bypassMode);
        addSetting(rotateBack);
        addSetting(checkEffects);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null)
            return;

        // Rotate back if needed
        if (shouldRotateBack && rotateBack.getValue()) {
            mc.player.setYaw(prevYaw);
            mc.player.setPitch(prevPitch);
            shouldRotateBack = false;
        }

        // Switch back if needed
        if (switchTimer > 0) {
            switchTimer--;
            if (switchTimer == 0 && previousSlot != -1 && switchBack.getValue()) {
                PlayerInventoryAccessor accessor = (PlayerInventoryAccessor) mc.player.getInventory();
                accessor.setSelectedSlot(previousSlot);
                previousSlot = -1;
            }
            return;
        }

        // Pause checks
        if (pauseInInventory.getValue() && mc.currentScreen != null)
            return;
        
        if (pauseEating.getValue() && mc.player.isUsingItem())
            return;

        if (groundCheck.getValue() && !mc.player.isOnGround())
            return;

        // Combat check
        if (onlyInCombat.getValue() && !isInCombat())
            return;

        // Health check
        float currentHealth = mc.player.getHealth();
        if (absorption.getValue()) {
            currentHealth += mc.player.getAbsorptionAmount();
        }

        if (currentHealth > health.getValue())
            return;

        // Effect check
        if (checkEffects.getValue() && hasEffect())
            return;

        // Throw delay
        if (throwTimer > 0) {
            throwTimer--;
            return;
        }

        // Find potion
        int potionSlot = findPotion();
        if (potionSlot == -1)
            return;

        // Throw potion
        throwPotion(potionSlot);
        throwTimer = throwDelay.getValue().intValue();
    }

    private void throwPotion(int slot) {
        if (mc.player == null || mc.interactionManager == null)
            return;

        // Save current state
        prevYaw = mc.player.getYaw();
        prevPitch = mc.player.getPitch();
        
        PlayerInventoryAccessor accessor = (PlayerInventoryAccessor) mc.player.getInventory();

        if (throwMode.getValue().equals("Silent")) {
            // Silent mode - minimal visual changes
            if (lookDown.getValue()) {
                mc.player.setPitch(pitch.getValue().floatValue());
            }

            // Switch to potion
            if (autoSwitch.getValue() && accessor.getSelectedSlot() != slot) {
                previousSlot = accessor.getSelectedSlot();
                accessor.setSelectedSlot(slot);
            }

            // Use item
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);

            // Rotate back
            if (lookDown.getValue() && rotateBack.getValue()) {
                mc.player.setPitch(prevPitch);
            }

            if (switchBack.getValue() && previousSlot != -1) {
                switchTimer = switchDelay.getValue().intValue();
            }

        } else if (throwMode.getValue().equals("Legit")) {
            // Legit mode - smooth rotation
            if (lookDown.getValue()) {
                mc.player.setPitch(pitch.getValue().floatValue());
                shouldRotateBack = true;
            }

            if (autoSwitch.getValue() && accessor.getSelectedSlot() != slot) {
                previousSlot = accessor.getSelectedSlot();
                accessor.setSelectedSlot(slot);
            }

            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);

            if (switchBack.getValue() && previousSlot != -1) {
                switchTimer = switchDelay.getValue().intValue();
            }

        } else {
            // Normal mode
            if (lookDown.getValue()) {
                mc.player.setPitch(pitch.getValue().floatValue());
            }

            if (autoSwitch.getValue() && accessor.getSelectedSlot() != slot) {
                previousSlot = accessor.getSelectedSlot();
                accessor.setSelectedSlot(slot);
            }

            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);

            if (switchBack.getValue() && previousSlot != -1) {
                switchTimer = switchDelay.getValue().intValue();
            }
        }
    }

    private int findPotion() {
        if (mc.player == null)
            return -1;

        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() != Items.SPLASH_POTION)
                continue;

            if (isCorrectPotion(stack)) {
                return i;
            }
        }
        return -1;
    }

    private boolean isCorrectPotion(ItemStack stack) {
        String type = potionType.getValue();
        
        PotionContentsComponent potionContents = stack.get(DataComponentTypes.POTION_CONTENTS);
        if (potionContents == null)
            return false;
        
        return switch (type) {
            case "Health" -> StreamSupport.stream(potionContents.getEffects().spliterator(), false)
                    .anyMatch(effect -> effect.getEffectType() == StatusEffects.INSTANT_HEALTH);
            case "Health II" -> StreamSupport.stream(potionContents.getEffects().spliterator(), false)
                    .anyMatch(effect -> effect.getEffectType() == StatusEffects.INSTANT_HEALTH && effect.getAmplifier() >= 1);
            case "Regen" -> StreamSupport.stream(potionContents.getEffects().spliterator(), false)
                    .anyMatch(effect -> effect.getEffectType() == StatusEffects.REGENERATION);
            case "Speed" -> StreamSupport.stream(potionContents.getEffects().spliterator(), false)
                    .anyMatch(effect -> effect.getEffectType() == StatusEffects.SPEED);
            case "Strength" -> StreamSupport.stream(potionContents.getEffects().spliterator(), false)
                    .anyMatch(effect -> effect.getEffectType() == StatusEffects.STRENGTH);
            default -> false;
        };
    }

    private boolean hasEffect() {
        if (mc.player == null)
            return false;

        String type = potionType.getValue();
        
        return switch (type) {
            case "Health", "Health II" -> false; // Instant health doesn't give effects
            case "Regen" -> mc.player.hasStatusEffect(StatusEffects.REGENERATION);
            case "Speed" -> mc.player.hasStatusEffect(StatusEffects.SPEED);
            case "Strength" -> mc.player.hasStatusEffect(StatusEffects.STRENGTH);
            default -> false;
        };
    }

    private boolean isInCombat() {
        if (mc.player == null || mc.world == null)
            return false;

        return mc.world.getPlayers().stream()
                .filter(player -> player != mc.player)
                .anyMatch(player -> mc.player.distanceTo(player) <= combatRange.getValue());
    }
}
