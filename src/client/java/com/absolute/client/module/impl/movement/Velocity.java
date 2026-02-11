package com.absolute.client.module.impl.movement;

import com.absolute.client.event.PacketEvent;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import org.lwjgl.glfw.GLFW;

public class Velocity extends Module {
    private final ModeSetting mode = new ModeSetting("Mode", "Cancel", "Cancel", "Custom");
    private final NumberSetting horizontal = new NumberSetting("Horizontal", 0, 0, 100, 1).setVisible(() -> mode.is("Custom"));
    private final NumberSetting vertical = new NumberSetting("Vertical", 0, 0, 100, 1).setVisible(() -> mode.is("Custom"));
    private final BooleanSetting explosions = new BooleanSetting("Explosions", true);

    public Velocity() {
        super("Velocity", "Modifies knockback", Category.MOVEMENT, GLFW.GLFW_KEY_Z);
        addSetting(mode);
        addSetting(horizontal);
        addSetting(vertical);
        addSetting(explosions);
    }

    @Override
    public void onPacketReceive(PacketEvent event) {
        if (mc.player == null) return;

        if (event.getPacket() instanceof EntityVelocityUpdateS2CPacket) {
            EntityVelocityUpdateS2CPacket packet = (EntityVelocityUpdateS2CPacket) event.getPacket();
            if (packet.getEntityId() == mc.player.getId()) {
                if (mode.is("Cancel")) {
                    event.cancel();
                } else {
                    event.cancel(); // Cancel original to apply custom
                    if (horizontal.getValue() == 0 && vertical.getValue() == 0) return;

                    double velX = (double) packet.getVelocityX() / 8000.0D;
                    double velY = (double) packet.getVelocityY() / 8000.0D;
                    double velZ = (double) packet.getVelocityZ() / 8000.0D;

                    velX *= (horizontal.getValue() / 100.0);
                    velY *= (vertical.getValue() / 100.0);
                    velZ *= (horizontal.getValue() / 100.0);

                    mc.player.setVelocity(mc.player.getVelocity().add(velX, velY, velZ));
                }
            }
        } 
        
        if (event.getPacket() instanceof ExplosionS2CPacket && explosions.getValue()) {
            if (mode.is("Cancel") || (horizontal.getValue() == 0 && vertical.getValue() == 0)) {
                event.cancel();
            }
        }
    }
}
