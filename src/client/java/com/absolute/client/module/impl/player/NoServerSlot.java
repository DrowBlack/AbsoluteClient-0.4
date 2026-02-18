package com.absolute.client.module.impl.player;

import com.absolute.client.event.PacketEvent;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;
import org.lwjgl.glfw.GLFW;

public class NoServerSlot extends Module {
    public NoServerSlot() {
        super("NoServerSlot", "Prevents server from changing selected slot", Category.PLAYER, GLFW.GLFW_KEY_UNKNOWN);
    }

    @Override
    public void onPacketReceive(PacketEvent event) {
        if (mc.player == null) return;

        if (event.getPacket() instanceof UpdateSelectedSlotS2CPacket) {
            event.cancel();
            if (mc.getNetworkHandler() != null) {
                mc.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(mc.player.getInventory().selectedSlot));
            }
        }
    }
}
