package com.absolute.client.util;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.combat.NoRotate;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class RotationUtils {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private static float serverYaw;
    private static float serverPitch;
    private static boolean isSilentUpdate;

    public static float[] getRotations(Vec3d start, Vec3d target) {
        double x = target.x - start.x;
        double y = target.y - start.y;
        double z = target.z - start.z;
        double dist = Math.sqrt(x * x + z * z);
        float yaw = (float) (Math.atan2(z, x) * 180.0 / Math.PI) - 90.0f;
        float pitch = (float) (-(Math.atan2(y, dist) * 180.0 / Math.PI));
        return new float[] {
                mc.player.getYaw() + MathHelper.wrapDegrees(yaw - mc.player.getYaw()),
                mc.player.getPitch() + MathHelper.wrapDegrees(pitch - mc.player.getPitch())
        };
    }

    public static float[] getRotations(Entity entity) {
        return getRotations(mc.player.getEyePos(), entity.getBoundingBox().getCenter());
    }

    public static void setRotation(float yaw, float pitch) {
        NoRotate noRotate = (NoRotate) ModuleManager.INSTANCE.getModules().stream()
                .filter(m -> m instanceof NoRotate).findFirst().orElse(null);

        if (noRotate != null && noRotate.isEnabled()) {
            serverYaw = yaw;
            serverPitch = pitch;
            isSilentUpdate = true;
        } else {
            mc.player.setYaw(yaw);
            mc.player.setPitch(pitch);
            isSilentUpdate = false;
        }
    }

    public static float getServerYaw() {
        return serverYaw;
    }

    public static float getServerPitch() {
        return serverPitch;
    }

    public static boolean isSilentUpdate() {
        return isSilentUpdate;
    }

    public static void reset() {
        isSilentUpdate = false;
    }
}
