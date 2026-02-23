package com.absolute.client.module.impl.movement;

import com.absolute.client.event.EventTarget;
import com.absolute.client.event.Player.EventMoveInput;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ModeSetting;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import org.lwjgl.glfw.GLFW;

public class NoSlowDown extends Module {

    private final ModeSetting mode = new ModeSetting("Mode", "Vanilla", "Grim");

    public NoSlowDown() {
        super("NoSlowDown", "Prevents item use slowdown.", Category.MOVEMENT, GLFW.GLFW_KEY_N);
        addSetting(mode);
    }

    @EventTarget
    public void onMoveInput(EventMoveInput event) {
        if (mc.player == null) return;

        // Karakter eşya kullanıyorsa (yemek yiyor, yay çekiyor, kalkan açıyorsa)
        if (mc.player.isUsingItem() && !mc.player.hasVehicle()) {
            
            // Minecraft'ın 0.2'lik yavaşlatmasını 5 ile çarparak orijinal hıza (1.0) geri getiriyoruz.
            event.setForward(event.getForward() * 5.0f);
            event.setStrafe(event.getStrafe() * 5.0f);

            // GrimAC Bypass: Sunucuya eşya kullanmıyormuşuz gibi sahte paket yolla
            if (mode.getValue().equals("Grim")) {
                int currentSlot = mc.player.getInventory().selectedSlot;
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket((currentSlot + 1) % 9));
                mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(currentSlot));
            }
        }
    }
}