package com.absolute.client.util.math.game.player.rotation;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.Vec3d;

public class MovementUtil {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static boolean isMoving() {
        return mc.player != null && (mc.player.input.movementForward != 0 || mc.player.input.movementSideways != 0);
    }

    public static void setSpeed(double speed) {
        if (mc.player == null) return;
        
        float forward = mc.player.input.movementForward;
        float strafe = mc.player.input.movementSideways;
        float yaw = mc.player.getYaw();

        if (forward == 0 && strafe == 0) {
            mc.player.setVelocity(0, mc.player.getVelocity().y, 0);
        } else {
            if (forward != 0.0D) {
                if (strafe > 0.0D) {
                    yaw += (forward > 0.0D ? -45 : 45);
                } else if (strafe < 0.0D) {
                    yaw += (forward > 0.0D ? 45 : -45);
                }
                strafe = 0.0F;
                if (forward > 0.0F) forward = 1.0F;
                else if (forward < 0.0F) forward = -1.0F;
            }

            double rad = Math.toRadians(yaw + 90.0F);
            double x = forward * speed * Math.cos(rad) + strafe * speed * Math.sin(rad);
            double z = forward * speed * Math.sin(rad) - strafe * speed * Math.cos(rad);
            
            mc.player.setVelocity(x, mc.player.getVelocity().y, z);
        }
    }

    public static void strafe() {
        if (mc.player == null) return;
        double speed = Math.sqrt(mc.player.getVelocity().x * mc.player.getVelocity().x + mc.player.getVelocity().z * mc.player.getVelocity().z);
        setSpeed(Math.max(speed, getBaseMoveSpeed()));
    }

    public static double getBaseMoveSpeed() {
        if (mc.player == null) return 0.2873;
        double baseSpeed = 0.2873;
        if (mc.player.hasStatusEffect(StatusEffects.SPEED)) {
            int amplifier = mc.player.getStatusEffect(StatusEffects.SPEED).getAmplifier();
            baseSpeed *= 1.0 + (0.2 * (amplifier + 1));
        }
        return baseSpeed;
    }
}