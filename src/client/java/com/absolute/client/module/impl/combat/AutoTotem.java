package com.absolute.client.module.impl.combat;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

public class AutoTotem extends Module {

    public final NumberSetting delay = new NumberSetting("Delay (Ticks)", 0.0, 0.0, 20.0, 1.0);
    public final BooleanSetting strict = new BooleanSetting("Strict (Open Inv)", false);

    private int delayTimer = 0;

    public AutoTotem() {
        super("AutoTotem", "Automatically equips a totem to your offhand.", Category.COMBAT, 0);
        addSetting(delay);
        addSetting(strict);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.interactionManager == null) return;

        // Gecikme (Delay) kontrolü
        if (delayTimer > 0) {
            delayTimer--;
            return;
        }

        // Eğer sol elimizde zaten Totem varsa hiçbir şey yapma
        if (mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
            return;
        }

        int totemSlot = -1;
        
        // Fabric 1.21 PlayerScreenHandler Slot Yapısı:
        // 9 - 35  -> Ana Envanter
        // 36 - 44 -> Hotbar (Eşya Çubuğu)
        for (int i = 9; i <= 44; i++) {
            if (mc.player.playerScreenHandler.getSlot(i).getStack().isOf(Items.TOTEM_OF_UNDYING)) {
                totemSlot = i;
                break;
            }
        }

        // Eğer envanterde Totem bulduysak
        if (totemSlot != -1) {
            boolean wasScreenNull = mc.currentScreen == null;

            // Strict modu açıksa ve herhangi bir menüde değilsek, envanteri saliselik olarak aç
            if (strict.getValue() && wasScreenNull) {
                mc.setScreen(new InventoryScreen(mc.player));
            }

            // 1. Totemi bulunduğu slottan eline al (Mouse ile tut)
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, totemSlot, 0, SlotActionType.PICKUP, mc.player);
            
            // 2. Tuttuğun totemi Sol El (Offhand - Slot 45) yuvasına koy
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, 45, 0, SlotActionType.PICKUP, mc.player);
            
            // 3. Eğer sol elinde eskiden kalkan, blok vs. varsa, onu da totemi aldığın o eski boş yuvaya geri bırak
            if (!mc.player.playerScreenHandler.getCursorStack().isEmpty()) {
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, totemSlot, 0, SlotActionType.PICKUP, mc.player);
            }

            // Strict modu ile açtığımız envanteri geri kapat
            if (strict.getValue() && wasScreenNull) {
                mc.player.closeHandledScreen();
            }

            // İşlemi yaptıktan sonra delay süresini sıfırla
            delayTimer = delay.getValue().intValue();
        }
    }
}