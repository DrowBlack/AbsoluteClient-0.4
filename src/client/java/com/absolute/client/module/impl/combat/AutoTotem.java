package com.absolute.client.module.impl.combat;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;

import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;

public class AutoTotem extends Module {

    private final NumberSetting delay = new NumberSetting("Delay (Ticks)", 0.0, 0.0, 20.0, 1.0);
    private final NumberSetting preferredSlot = new NumberSetting("Hotbar Slot", 1.0, 1.0, 9.0, 1.0);
    private final BooleanSetting strict = new BooleanSetting("Strict (AC Bypass)", true);
    private final BooleanSetting fillHotbar = new BooleanSetting("Fill Hotbar", true);

    private int delayTimer = 0;

    public AutoTotem() {
        super("AutoTotem", "Physically opens inventory to equip totems.", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN);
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

        // 1. Öncelik: Sol el (Offhand) boşsa veya totem değilse
        if (!mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            int totemSlot = findTotemSlot();
            if (totemSlot != -1) {
                swapTotem(totemSlot, 45); // 45 = Offhand slot
                return;
            }
        }

        // 2. Öncelik: Hotbar'ı doldurma
        if (fillHotbar.getValue()) {
            int targetHotbarIdx = preferredSlot.getValue().intValue() - 1; 
            int targetSlotId = targetHotbarIdx + 36; 

            if (!mc.player.getInventory().getStack(targetHotbarIdx).isOf(Items.TOTEM_OF_UNDYING)) {
                int totemInInv = findTotemInInventoryOnly();
                if (totemInInv != -1) {
                    swapTotem(totemInInv, targetSlotId);
                }
            }
        }
    }

    private void swapTotem(int fromSlot, int toSlot) {
        boolean wasSprinting = mc.player.isSprinting();
        boolean screenWasNull = mc.currentScreen == null;

        // GRIM BYPASS: Envanterde islem yaparken kosmayi (sprint) birak
        if (strict.getValue() && wasSprinting) {
            mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.STOP_SPRINTING));
        }

        // 1. FİZİKSEL EKRAN AÇILIŞI: Sunucuya ve Client'a envanterin açıldığını kanıtla
        if (screenWasNull) {
            mc.setScreen(new InventoryScreen(mc.player));
        }

        // Güncel ekranın (Envanterin) Sync ID'sini alıyoruz (0 yerine bunu kullanmak zorunlu)
        int syncId = mc.player.playerScreenHandler.syncId;

        // Tıklama işlemleri
        mc.interactionManager.clickSlot(syncId, fromSlot, 0, SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(syncId, toSlot, 0, SlotActionType.PICKUP, mc.player);
        
        if (!mc.player.playerScreenHandler.getCursorStack().isEmpty()) {
            mc.interactionManager.clickSlot(syncId, fromSlot, 0, SlotActionType.PICKUP, mc.player);
        }

        // 2. FİZİKSEL EKRAN KAPANIŞI
        if (screenWasNull) {
            // closeHandledScreen metodu, sunucuya otomatik olarak CloseHandledScreenC2SPacket yollar
            mc.player.closeHandledScreen();
            mc.setScreen(null);
        }

        // Sprint'e geri dön
        if (strict.getValue() && wasSprinting) {
            mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.START_SPRINTING));
        }

        delayTimer = delay.getValue().intValue();
    }

    private int findTotemSlot() {
        for (int i = 9; i <= 44; i++) {
            if (mc.player.playerScreenHandler.getSlot(i).getStack().isOf(Items.TOTEM_OF_UNDYING)) return i;
        }
        return -1;
    }

    private int findTotemInInventoryOnly() {
        for (int i = 9; i <= 35; i++) {
            if (mc.player.playerScreenHandler.getSlot(i).getStack().isOf(Items.TOTEM_OF_UNDYING)) return i;
        }
        return -1;
    }
}