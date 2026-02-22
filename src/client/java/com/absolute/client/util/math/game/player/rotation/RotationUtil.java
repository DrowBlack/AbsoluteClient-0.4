package com.absolute.client.util.math.game.player.rotation;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

import static java.lang.Math.hypot;
import static java.lang.Math.toDegrees;
import static net.minecraft.util.math.MathHelper.wrapDegrees;

public final class RotationUtil {
    
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    // Utility sınıfı olduğu için dışarıdan örneklenmesini (new'lenmesini) engelliyoruz
    private RotationUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static Rotation getClientRotation() {
        if (mc.player == null) return Rotation.ZERO;
        return new Rotation(mc.player.getYaw(), mc.player.getPitch());
    }

    public static Rotation fromVec3d(Vec3d vector) {
        return new Rotation(
                (float) wrapDegrees(toDegrees(Math.atan2(vector.z, vector.x)) - 90), 
                (float) wrapDegrees(toDegrees(-Math.atan2(vector.y, hypot(vector.x, vector.z))))
        );
    }

    public static Rotation calculateAngle(Vec3d to) {
        if (mc.player == null) return Rotation.ZERO;
        return fromVec3d(to.subtract(mc.player.getEyePos()));
    }
}