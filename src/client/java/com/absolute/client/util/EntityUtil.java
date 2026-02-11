package com.absolute.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.util.Hand;

public class EntityUtil {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static float getHealth(LivingEntity entity) {
        return entity.getHealth() + entity.getAbsorptionAmount();
    }

    public static int getDamagePercent(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        return (int) ((stack.getMaxDamage() - stack.getDamage()) / (float) stack.getMaxDamage() * 100);
    }

    public static void syncInventory() {
       // mc.player.getInventory().updateItems(); // Not directly available, maybe send packet?
       // Keeping empty for now as strictly syncing via packets might be complex without mixins
    }

    public static void swingHand(Hand hand, String side) {
         if (side.equals("All") || side.equals("Client")) {
             mc.player.swingHand(hand);
        } else if (side.equals("Server")) {
             mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(hand));
        }
    }
}
