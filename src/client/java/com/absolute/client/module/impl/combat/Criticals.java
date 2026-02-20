package com.absolute.client.module.impl.combat;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ModeSetting;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.lwjgl.glfw.GLFW;

public class Criticals extends Module {
    private final ModeSetting mode = new ModeSetting("Mode", "Packet", "Packet", "MiniJump");

    public Criticals() {
        super("Criticals", "Always land critical hits", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(mode);
    }

    public void onAttack() {
        if (!isEnabled())
            return;
        if (mc.player == null || mc.world == null)
            return;
        if (!mc.player.isOnGround() || mc.player.isTouchingWater() || mc.player.isInLava() || mc.player.isClimbing())
            return;

        if (mode.getValue().equals("Packet")) {
            double x = mc.player.getX();
            double y = mc.player.getY();
            double z = mc.player.getZ();

            sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y + 0.0625, z, false, false));
            sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, false, false));
        } else if (mode.getValue().equals("MiniJump")) {
            mc.player.jump();
        }
    }

    private void sendPacket(net.minecraft.network.packet.Packet<?> packet) {
        if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendPacket(packet);
        }
    }
}
