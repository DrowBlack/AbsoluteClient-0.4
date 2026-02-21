package com.absolute.client.module.impl.misc;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.StringSetting;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

import java.util.UUID;

public class FakePlayer extends Module {
    private final StringSetting name = new StringSetting("Name", "absoluteplayer");
    private final BooleanSetting copyInventory = new BooleanSetting("CopyInventory", false);
    private final BooleanSetting autoTotem = new BooleanSetting("AutoTotem", true);
    private final BooleanSetting totemSound = new BooleanSetting("Totem Sound", false);
    
    private OtherClientPlayerEntity fakePlayer;

    public FakePlayer() {
        super("FakePlayer", "Spawns a fake player for testing", Category.MISC, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(name);
        addSetting(copyInventory);
        addSetting(autoTotem);
        addSetting(totemSound);
    }

    @Override
    public void onEnable() {
        if (mc.world == null || mc.player == null) {
            disable();
            return;
        }

        fakePlayer = new OtherClientPlayerEntity(mc.world, new GameProfile(UUID.fromString("66123666-6666-6666-6666-666666666600"), name.getValue()));
        fakePlayer.copyPositionAndRotation(mc.player);
        fakePlayer.setHeadYaw(mc.player.getHeadYaw());
        fakePlayer.setBodyYaw(mc.player.getBodyYaw());

        if (copyInventory.getValue()) {
            fakePlayer.setStackInHand(Hand.MAIN_HAND, mc.player.getMainHandStack().copy());
            fakePlayer.setStackInHand(Hand.OFF_HAND, mc.player.getOffHandStack().copy());
            
            // Copy armor
            try {
                fakePlayer.getInventory().setStack(36, mc.player.getInventory().getStack(36).copy());
                fakePlayer.getInventory().setStack(37, mc.player.getInventory().getStack(37).copy());
                fakePlayer.getInventory().setStack(38, mc.player.getInventory().getStack(38).copy());
                fakePlayer.getInventory().setStack(39, mc.player.getInventory().getStack(39).copy());
            } catch (Exception e) {
                // Ignore inventory errors
            }
        }

        // Add status effects
        fakePlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 9999, 2));
        fakePlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 9999, 4));
        fakePlayer.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 9999, 1));
        
        // Set health to make it hittable
        fakePlayer.setHealth(20.0f);
        fakePlayer.setAbsorptionAmount(16.0f);
        
        // Reset hurt time to allow hits
        fakePlayer.hurtTime = 0;
        fakePlayer.maxHurtTime = 10;
        
        mc.world.addEntity(fakePlayer);
    }

    @Override
    public void onTick() {
        if (fakePlayer == null || mc.world == null)
            return;

        // Auto totem
        if (autoTotem.getValue() && fakePlayer.getOffHandStack().getItem() != Items.TOTEM_OF_UNDYING) {
            fakePlayer.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
        }

        // NEVER let FakePlayer die - always keep minimum 1 HP
        if (fakePlayer.getHealth() <= 1.0f) {
            // Reset to full health
            fakePlayer.setHealth(20.0f);
            fakePlayer.setAbsorptionAmount(16.0f);
            
            // Play totem sound if enabled
            if (autoTotem.getValue() && totemSound.getValue() && mc.world != null) {
                mc.world.playSound(mc.player, fakePlayer.getX(), fakePlayer.getY(), fakePlayer.getZ(), 
                    net.minecraft.sound.SoundEvents.ITEM_TOTEM_USE, net.minecraft.sound.SoundCategory.PLAYERS, 1f, 1f);
            }
        }
    }

    @Override
    public void onDisable() {
        if (mc.world != null && fakePlayer != null) {
            try {
                fakePlayer.setRemoved(Entity.RemovalReason.KILLED);
                mc.world.removeEntity(fakePlayer.getId(), Entity.RemovalReason.DISCARDED);
            } catch (Exception e) {
                // Ignore removal errors
            }
            fakePlayer = null;
        }
    }
}
