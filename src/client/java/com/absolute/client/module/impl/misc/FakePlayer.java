package com.absolute.client.module.impl.misc;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import net.minecraft.client.network.OtherClientPlayerEntity;
import java.util.UUID;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

public class FakePlayer extends Module {

    private final BooleanSetting freeze = new BooleanSetting("Freeze", true);
    private final BooleanSetting infiniteTotem = new BooleanSetting("Infinite Totem", true);
    private final com.absolute.client.settings.NumberSetting health = new com.absolute.client.settings.NumberSetting("Health", 20, 1, 36, 1);

    private OtherClientPlayerEntity fakePlayer;

    public FakePlayer() {
        super("FakePlayer", "Spawns a fake player entity", Category.MISC, 0);
        addSetting(freeze);
        addSetting(infiniteTotem);
        addSetting(health);
    }

    @Override
    public void onEnable() {
        if (mc.world == null || mc.player == null) {
            this.toggle();
            return;
        }

        fakePlayer = new OtherClientPlayerEntity(mc.world, mc.player.getGameProfile());
        fakePlayer.copyPositionAndRotation(mc.player);
        fakePlayer.setHeadYaw(mc.player.getHeadYaw());
        fakePlayer.getInventory().clone(mc.player.getInventory());
        fakePlayer.setId(-100);
        fakePlayer.setUuid(UUID.randomUUID()); // Ensure unique ID for interaction
        fakePlayer.noClip = false; // Enable collision/hitbox
        fakePlayer.setHealth(health.getValue().floatValue());
        
        mc.world.addEntity(fakePlayer);
        if (mc.player != null) {
            mc.player.sendMessage(net.minecraft.text.Text.of("§aFakePlayer spawned!"), false);
        }
        
        if (infiniteTotem.getValue()) {
            fakePlayer.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
        }
    }

    @Override
    public void onTick() {
        if (fakePlayer != null && freeze.getValue()) {
            // Freeze logic: reset position/rotation if it drifts? 
            // OtherClientPlayerEntity doesn't move on its own usually, 
            // but we can force it to stay put just in case physics applies.
            // Actually, best to just cancel velocity.
            fakePlayer.setVelocity(0, 0, 0);
        }
        
        if (fakePlayer != null && infiniteTotem.getValue() && fakePlayer.getOffHandStack().isEmpty()) {
             fakePlayer.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
        }
    }

    @Override
    public void onDisable() {
        if (fakePlayer != null) {
            fakePlayer.discard();
            fakePlayer = null;
        }
    }
}
