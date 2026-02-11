package com.absolute.client.module.impl.movement;

import com.absolute.client.event.PacketEvent;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import org.lwjgl.glfw.GLFW;

public class Velocity extends Module {
    private final ModeSetting mode = new ModeSetting("Mode", "Regular", "Regular", "Walls", "Grim");
    private final NumberSetting horizontal = new NumberSetting("Horizontal", 0, 0, 100, 1);
    private final NumberSetting vertical = new NumberSetting("Vertical", 0, 0, 100, 1);

    public Velocity() {
        super("Velocity", "Modifies knockback", Category.COMBAT, GLFW.GLFW_KEY_Z);
        addSetting(mode);
        addSetting(horizontal);
        addSetting(vertical);
    }

    @Override
    public void onPacketReceive(PacketEvent event) {
        if (mc.player == null)
            return;

        switch (mode.getValue()) {
            case "Regular":
                handleRegular(event);
                break;
            case "Walls":
                // If touching wall, cancel kB? Or if backed against wall?
                // User said: "walls da duvar içindeyken velocity" (velocity while inside wall?
                // or ONLY when in wall?)
                // Usually "Walls" mode means REDUCED KB when near a wall to prevent suffocation
                // or glitching,
                // OR standard anti-kb but optimized for wall logic.
                // Given "duvar içindeyken velocity", maybe they mean take KB if inside wall (to
                // get out)?
                // Let's assume standard Anti-KB but conditional checks.
                // Re-reading: "walls da duvar içindeyken velocity" -> "in walls, (take)
                // velocity"?
                // No, "velocity" usually means the module name "NoVelocity".
                // Interpreting simply: Cancel KB if colliding with wall, otherwise take it?
                // Or maybe "Don't take KB if inside a wall".
                if (!mc.player.horizontalCollision) {
                    handleRegular(event);
                }
                break;
            case "Grim":
                // Grim Anti-Cheat specific bypass (usually small packet modification or
                // transaction cancellation)
                // For now, simple packet cancellation often works on basic Grim config, or we
                // just cancel Velocity but allow Explosion?
                // Minimal bypass: cancel velocity packet fully.
                if (event.getPacket() instanceof EntityVelocityUpdateS2CPacket) {
                    EntityVelocityUpdateS2CPacket packet = (EntityVelocityUpdateS2CPacket) event.getPacket();
                    if (packet.getEntityId() == mc.player.getId()) {
                        event.cancel();
                    }
                }
                break;
        }
    }

    private void handleRegular(PacketEvent event) {
        if (event.getPacket() instanceof EntityVelocityUpdateS2CPacket) {
            EntityVelocityUpdateS2CPacket packet = (EntityVelocityUpdateS2CPacket) event.getPacket();
            if (packet.getEntityId() == mc.player.getId()) {
                if (horizontal.getValue() == 0 && vertical.getValue() == 0) {
                    event.cancel();
                } else {
                    // We can't easily modify the packet fields (private/final usually) without
                    // accessors.
                    // Simplest way for partial velocity: Cancel packet, applying velocity manually.
                    event.cancel();
                    double velX = (double) packet.getVelocityX() / 8000.0D;
                    double velY = (double) packet.getVelocityY() / 8000.0D;
                    double velZ = (double) packet.getVelocityZ() / 8000.0D;

                    if (horizontal.getValue() > 0) {
                        velX *= (horizontal.getValue() / 100.0);
                        velZ *= (horizontal.getValue() / 100.0);
                    } else {
                        velX = 0;
                        velZ = 0;
                    }

                    if (vertical.getValue() > 0) {
                        velY *= (vertical.getValue() / 100.0);
                    } else {
                        velY = 0;
                    }

                    mc.player.setVelocity(mc.player.getVelocity().add(velX, velY, velZ));
                }
            }
        } else if (event.getPacket() instanceof ExplosionS2CPacket) {
            // Explosion KB
            if (horizontal.getValue() == 0 && vertical.getValue() == 0) {
                event.cancel();
            }
            // Handling partial explosion KB is harder because it affects blocks too.
            // Usually just cancel for full protection.
        }
    }
}
