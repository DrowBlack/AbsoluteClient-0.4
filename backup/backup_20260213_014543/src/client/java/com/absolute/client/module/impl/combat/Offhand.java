package com.absolute.client.module.impl.combat;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;

public class Offhand extends Module {
    private final ModeSetting mode = new ModeSetting("Mode", "Crystal", "Crystal", "Totem", "Gapple");
    private final NumberSetting health = new NumberSetting("Health", 16.0, 1.0, 20.0, 0.5);
    private final BooleanSetting fallback = new BooleanSetting("Fallback", true);
    
    private int timer = 0;

    public Offhand() {
        super("Offhand", "Automatically manages offhand items", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(mode);
        addSetting(health);
        addSetting(fallback);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null)
            return;

        timer++;
        if (timer < 2) // Delay to prevent spam
            return;
        timer = 0;

        Item currentOffhand = mc.player.getOffHandStack().getItem();
        Item targetItem = getTargetItem();

        if (targetItem == null || currentOffhand == targetItem)
            return;

        // Find item in inventory
        int slot = findItem(targetItem);
        if (slot == -1)
            return;

        // Swap to offhand
        mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, 
            slot < 9 ? slot + 36 : slot, 
            0, 
            SlotActionType.PICKUP, 
            mc.player);
        mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, 
            45, 
            0, 
            SlotActionType.PICKUP, 
            mc.player);
        mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, 
            slot < 9 ? slot + 36 : slot, 
            0, 
            SlotActionType.PICKUP, 
            mc.player);
    }

    private Item getTargetItem() {
        // Check health for totem
        if (mc.player.getHealth() + mc.player.getAbsorptionAmount() <= health.getValue()) {
            return Items.TOTEM_OF_UNDYING;
        }

        // Use selected mode
        return switch (mode.getValue()) {
            case "Crystal" -> Items.END_CRYSTAL;
            case "Totem" -> Items.TOTEM_OF_UNDYING;
            case "Gapple" -> Items.GOLDEN_APPLE;
            default -> null;
        };
    }

    private int findItem(Item item) {
        // Check hotbar first
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == item) {
                return i;
            }
        }

        // Check rest of inventory
        if (fallback.getValue()) {
            for (int i = 9; i < 36; i++) {
                if (mc.player.getInventory().getStack(i).getItem() == item) {
                    return i;
                }
            }
        }

        return -1;
    }
}
