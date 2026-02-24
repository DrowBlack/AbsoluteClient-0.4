package com.absolute.client.module.impl.combat;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;

public class AutoTotem extends Module {

    private final NumberSetting delay = new NumberSetting("Delay (Ticks)", 0.0, 0.0, 20.0, 1.0);
    private final NumberSetting preferredSlot = new NumberSetting("Hotbar Slot", 1.0, 1.0, 9.0, 1.0); // Totemlerin duracağı ana slot
    private final BooleanSetting strict = new BooleanSetting("Strict (Open Inv)", true);
    private final BooleanSetting fillHotbar = new BooleanSetting("Fill Hotbar", true);

    private int delayTimer = 0;

    public AutoTotem() {
        super("AutoTotem", "Envanteri saliselik açıp totem kuşanır.", Category.COMBAT, 0);
        addSetting(delay);
        addSetting(preferredSlot);
        addSetting(strict);
        addSetting(fillHotbar);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;

        if (delayTimer > 0) {
            delayTimer--;
            return;
        }

        // 1. Öncelik: Sol el boşsa veya totem değilse doldur
        if (!mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            int totemSlot = findTotemSlot();
            if (totemSlot != -1) {
                swapTotem(totemSlot, 45); // 45 = Offhand slot
                return;
            }
        }

        // 2. Öncelik: Belirlenen hotbar slotu boşsa orayı doldur (Anarşide hızlı erişim için)
        if (fillHotbar.getValue()) {
            int targetHotbarIdx = preferredSlot.getValue().intValue() - 1; // 0-8 arası
            int targetSlotId = targetHotbarIdx + 36; // Hotbar slot ID'leri 36'dan başlar

            if (!mc.player.getInventory().getStack(targetHotbarIdx).isOf(Items.TOTEM_OF_UNDYING)) {
                int totemInInv = findTotemInInventoryOnly();
                if (totemInInv != -1) {
                    swapTotem(totemInInv, targetSlotId);
                }
            }
        }
    }

    private void swapTotem(int fromSlot, int toSlot) {
        boolean wasScreenNull = mc.currentScreen == null;

        // Strict Mod: Envanter paketini gönder ve ekranı yerel olarak aç
        if (strict.getValue() && wasScreenNull) {
            // Sunucuya envanterin açıldığı bilgisini gönder (Sync)
            mc.player.networkHandler.sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.OPEN_INVENTORY));
            mc.setScreen(new InventoryScreen(mc.player));
        }

        // Click işlemleri
        // Önce totemi al
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, fromSlot, 0, SlotActionType.PICKUP, mc.player);
        // Hedef slota (Offhand veya Hotbar) bırak
        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, toSlot, 0, SlotActionType.PICKUP, mc.player);
        
        // Eğer hedef slotta başka bir eşya varsa onu eski yere geri bırak (Cursor boş kalmalı)
        if (!mc.player.playerScreenHandler.getCursorStack().isEmpty()) {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, fromSlot, 0, SlotActionType.PICKUP, mc.player);
        }

        // Ekranı anında kapat
        if (strict.getValue() && wasScreenNull) {
            mc.player.closeHandledScreen();
            mc.setScreen(null);
        }

        delayTimer = delay.getValue().intValue();
    }

    private int findTotemSlot() {
        // Envanterin tamamında (9-44) totem ara
        for (int i = 9; i <= 44; i++) {
            if (mc.player.playerScreenHandler.getSlot(i).getStack().isOf(Items.TOTEM_OF_UNDYING)) return i;
        }
        return -1;
    }

    private int findTotemInInventoryOnly() {
        // Sadece ana envanterde (hotbar hariç) totem ara (Hotbar'ı düzenli tutmak için)
        for (int i = 9; i <= 35; i++) {
            if (mc.player.playerScreenHandler.getSlot(i).getStack().isOf(Items.TOTEM_OF_UNDYING)) return i;
        }
        return -1;
    }
}