package com.absolute.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;
import java.lang.reflect.Field;

public class InventoryUtils {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static int findItem(Item item) {
        if (mc.player == null)
            return -1;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == item) {
                return i;
            }
        }
        return -1;
    }

    public static int countItem(Item item) {
        if (mc.player == null)
            return 0;
        int count = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() == item) {
                count += stack.getCount();
            }
        }
        ItemStack offhand = mc.player.getOffHandStack();
        if (offhand.getItem() == item) {
            count += offhand.getCount();
        }
        return count;
    }

    public static void moveItem(int slot, int button) {
        if (mc.player == null || mc.interactionManager == null)
            return;
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot < 9 ? slot + 36 : slot, button,
                SlotActionType.PICKUP, mc.player);
    }

    // For swapping to offhand (slot 45)
    public static void swapToOffhand(int slot) {
        if (mc.player == null || mc.interactionManager == null)
            return;
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot < 9 ? slot + 36 : slot, 0,
                SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, 45, 0, SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot < 9 ? slot + 36 : slot, 0,
                SlotActionType.PICKUP, mc.player);
    }

    public static void switchToSlot(int slot) {
        if (mc.player == null) return;
        if (slot >= 0 && slot < 9) {
            setSelectedSlot(slot);
        }
    }

    public static void inventorySwap(int slot, int selectedSlot) {
        if (mc.player == null || mc.interactionManager == null) return;
        if (slot == selectedSlot) return;
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot < 9 ? slot + 36 : slot, selectedSlot, SlotActionType.SWAP, mc.player);
    }

    public static int findItemInventorySlot(Item item) {
        if (mc.player == null) return -1;
        for (int i = 0; i < 36; i++) {
             ItemStack stack = mc.player.getInventory().getStack(i);
             if (stack.getItem() == item) {
                 return i;
             }
        }
        return -1;
    }

    // Reflection helpers for selectedSlot
    private static Field selectedSlotField;

    static {
        try {
            // Mapping for 'selectedSlot' in PlayerInventory. 
            // In Yarn 1.21 it is 'selectedSlot' but mapped fields might differ. 
            // Obfuscated name or Intermediary 'field_7545'
            // We try 'selectedSlot' first.
            for (Field f : net.minecraft.entity.player.PlayerInventory.class.getDeclaredFields()) {
                 if (f.getType() == int.class && f.getName().equals("selectedSlot")) {
                     selectedSlotField = f;
                     break;
                 }
            }
            if (selectedSlotField == null) {
                 // Try intermediary name if known, otherwise we might be in trouble
                 // For now, assuming dev env has 'selectedSlot' but might be private
                 selectedSlotField = net.minecraft.entity.player.PlayerInventory.class.getDeclaredField("selectedSlot");
            }
            if (selectedSlotField != null) {
                selectedSlotField.setAccessible(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void setSelectedSlot(int slot) {
        if (mc.player == null || selectedSlotField == null) return;
        try {
            selectedSlotField.setInt(mc.player.getInventory(), slot);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static int getSelectedSlot() {
        if (mc.player == null || selectedSlotField == null) return 0;
        try {
            return selectedSlotField.getInt(mc.player.getInventory());
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }
}
