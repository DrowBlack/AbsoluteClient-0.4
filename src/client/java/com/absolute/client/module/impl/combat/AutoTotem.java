package com.absolute.client.module.impl.combat;

import com.absolute.client.event.PacketEvent;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.EnchantmentUtils;
import com.absolute.client.util.InventoryUtils;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;

import java.util.HashMap;
import java.util.Map;

public class AutoTotem extends Module {
    // Settings
    private final NumberSetting health = new NumberSetting("Health", 12.0, 2.0, 36.0, 1.0);
    private final BooleanSetting offhandOverride = new BooleanSetting("Override", false);
    private final ModeSetting overrideItem = new ModeSetting("Item", "Totem", "Totem", "Crystal", "Gapple", "ItemFrame", "Mending");
    private final BooleanSetting swordGap = new BooleanSetting("SwordGap", true);
    private final BooleanSetting fastSwap = new BooleanSetting("FastSwap", true);
    private final BooleanSetting mainhand = new BooleanSetting("Mainhand", false);
    private final BooleanSetting mainhandGapple = new BooleanSetting("MainhandGapple", false);
    private final NumberSetting mainhandSlot = new NumberSetting("Slot", 8.0, 0.0, 8.0, 1.0);
    private final BooleanSetting deathLog = new BooleanSetting("Log", false);

    private int totemCount = 0;
    private final Map<String, String> deathReasons = new HashMap<>();

    public AutoTotem() {
        super("AutoTotem", "Automatically places totem in your hand.", Category.COMBAT, 0);
        addSetting(health);
        addSetting(offhandOverride);
        addSetting(overrideItem);
        addSetting(swordGap);
        addSetting(fastSwap);
        addSetting(mainhand);
        addSetting(mainhandGapple);
        addSetting(mainhandSlot);
        addSetting(deathLog);

        overrideItem.setVisible(offhandOverride::getValue);
        swordGap.setVisible(offhandOverride::getValue);
        mainhandGapple.setVisible(mainhand::getValue);
        mainhandSlot.setVisible(mainhand::getValue);
    }
    
    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        
        // Update totem count for display (optional, can be added to HUD later)
        totemCount = InventoryUtils.countItem(Items.TOTEM_OF_UNDYING);
        
        attemptPlaceOffhand();
    }
    
    @Override
    public void onPacketReceive(PacketEvent event) {
        if (mc.player == null || mc.world == null) return;

        if (event.getPacket() instanceof EntityStatusS2CPacket packet) {
            if (packet.getEntity(mc.world) == mc.player && packet.getStatus() == 3) {
                // Status 3 is death
                if (deathLog.getValue()) {
                     logDeathData();
                }
            }
        }
    }

    private void attemptPlaceOffhand() {
        if (mc.player == null || mc.currentScreen instanceof InventoryScreen) return;

        ItemStack offhandStack = mc.player.getOffHandStack();
        ItemStack targetStack = ItemStack.EMPTY;
        
        // Determine what we want in offhand
        if (offhandOverride.getValue()) {
            float playerHealth = mc.player.getHealth() + mc.player.getAbsorptionAmount();
            if (playerHealth >= health.getValue()) {
                 targetStack = getOverrideStack();
            }
        }
        
        // Fallback to totem if override condition not met or returned empty
        if (targetStack.isEmpty()) {
             if (InventoryUtils.findItem(Items.TOTEM_OF_UNDYING) != -1) {
                 targetStack = new ItemStack(Items.TOTEM_OF_UNDYING);
             }
        }
        
        // Sword Gap logic
        if (swordGap.getValue() && offhandOverride.getValue()) {
             if (mc.player.getMainHandStack().getItem() == Items.DIAMOND_SWORD || mc.player.getMainHandStack().getItem() == Items.NETHERITE_SWORD) {
                 if (mc.options.useKey.isPressed()) {
                      targetStack = new ItemStack(Items.ENCHANTED_GOLDEN_APPLE);
                 }
             }
        }

        // If we found nothing to put, or we already have it, return
        if (targetStack.isEmpty()) return;
        if (offhandStack.getItem() == targetStack.getItem()) return;
        
        // Find the item in inventory
        int slot = InventoryUtils.findItem(targetStack.getItem());
        if (slot != -1) {
             // Move to offhand
             InventoryUtils.swapToOffhand(slot);
        }
    }
    
    private ItemStack getOverrideStack() {
         String type = overrideItem.getValue();
         switch (type) {
             case "Totem": return new ItemStack(Items.TOTEM_OF_UNDYING);
             case "Crystal": return new ItemStack(Items.END_CRYSTAL);
             case "Gapple": return new ItemStack(Items.ENCHANTED_GOLDEN_APPLE);
         }
         return ItemStack.EMPTY;
    }

    private void logDeathData() {
        // Simplified logging
        int ping = 0;
        if (mc.getNetworkHandler() != null && mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()) != null) {
            ping = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()).getLatency();
        }
        
        mc.inGameHud.getChatHud().addMessage(Text.of("§7[§6AutoTotem§7] §cYou died! §7Ping: §f" + ping + "ms §7Totems: §f" + totemCount));
    }
}
