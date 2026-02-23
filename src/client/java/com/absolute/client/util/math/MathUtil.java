package com.absolute.client.util.math;

import com.absolute.client.event.Player.EventMoveInput;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class MathUtil {

    private static final MinecraftClient mc = MinecraftClient.getInstance();

    // Vektörden Yaw ve Pitch hesaplar (RotationUtil yerine)
    public static float[] calculateRotations(Vec3d from, Vec3d to) {
        double diffX = to.x - from.x;
        double diffY = to.y - from.y;
        double diffZ = to.z - from.z;

        double dist = Math.sqrt(diffX * diffX + diffZ * diffZ);
        
        float yaw = (float) (Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0F);
        float pitch = (float) -Math.toDegrees(Math.atan2(diffY, dist));

        return new float[]{
                MathHelper.wrapDegrees(yaw),
                MathHelper.wrapDegrees(pitch)
        };
    }

    // Silent Rotation yaparken karakterin sağa/sola kaymasını engeller (MovingUtil yerine)
    public static void fixMovement(EventMoveInput event, float targetYaw) {
        float forward = event.getForward();
        float strafe = event.getStrafe();
        
        if (forward == 0.0F && strafe == 0.0F) return;

        float angle = targetYaw - mc.player.getYaw();
        float moveYaw = (float) Math.toDegrees(Math.atan2(-strafe, forward)) + angle;
        float speed = (float) Math.sqrt(forward * forward + strafe * strafe);

        double radians = Math.toRadians(moveYaw);
        event.setForward((float) (Math.cos(radians) * speed));
        event.setStrafe((float) (-Math.sin(radians) * speed));
    }
}