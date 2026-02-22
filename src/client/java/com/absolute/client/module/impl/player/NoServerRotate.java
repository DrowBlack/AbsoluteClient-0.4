package com.absolute.client.module.impl.player;

import com.absolute.client.event.PacketEvent;
// import com.absolute.client.mixin.PlayerPositionLookS2CPacketAccessor;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import org.lwjgl.glfw.GLFW;

public class NoServerRotate extends Module {
    public NoServerRotate() {
        super("NoServerRotate", "Prevents server from forcing rotation", Category.PLAYER, GLFW.GLFW_KEY_UNKNOWN);
    }

    @Override
    public void onPacketReceive(PacketEvent event) {
        if (mc.player == null) return;
        /*
        if (event.getPacket() instanceof PlayerPositionLookS2CPacket) {
            // Logic commented out for debugging
        }
        */
    }
}
