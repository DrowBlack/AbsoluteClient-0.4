package com.absolute.client.module.impl.movement;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class Speed extends Module {
    private final ModeSetting mode = new ModeSetting("Mode", "Speed", "Speed", "Strafe", "Strict Strafe");
    private final NumberSetting speed = new NumberSetting("Speed", 1.0, 0.1, 10.0, 0.1);

    public Speed() {
        super("Speed", "Makes you move faster", Category.MOVEMENT, GLFW.GLFW_KEY_B);
        addSetting(mode);
        addSetting(speed);
    }

    @Override
    public void onTick() {
        if (mc.player == null)
            return;

        switch (mode.getValue()) {
            case "Speed":
                // Simple velocity multiplier or set
                if (isMoving()) {
                    double yaw = Math.toRadians(mc.player.getYaw());
                    // This is very basic and might not work well with strafing inputs properly
                    // without util
                    // But user asked: "düz speed şeçiliyken şeçtiğimiz hızda koşşun" (run at
                    // selected speed when running straight)

                    // Better approach: Set velocity based on input yaw
                    setMoveSpeed(speed.getValue());
                }
                break;
            case "Strafe":
                // "strafede şeçtiğimiz hızda strafe atsın" (strafe at selected speed)
                if (isMoving()) {
                    setMoveSpeed(speed.getValue());
                } else {
                    mc.player.setVelocity(0, mc.player.getVelocity().y, 0);
                }
                break;
            case "Strict Strafe":
                // "strict strafede hile korumasından atılmayacak şekilde en hızlı strict
                // şekilde strafe atsın"
                // (fastest strict strafe without getting kicked)
                // strict usually means slightly faster than base walking but with air control
                // checks
                if (isMoving()) {
                    // 0.2873 is base speed roughly.
                    // Strict typically means using base speed + potion effects + slight boost.
                    // For now, let's use a safe multiplier or hardcoded strict logic.
                    // User asked for "fastest strict way".
                    if (mc.player.isOnGround()) {
                        if (mc.options.jumpKey.isPressed()) {
                            mc.player.jump();
                            // Add slight boost?
                            setMoveSpeed(0.485); // typical lowhop/strict speed start
                        } else {
                            setMoveSpeed(0.2873); // base
                        }
                    } else {
                        setMoveSpeed(Math.max(getSpeed(), 0.2873)); // Maintain air speed
                    }
                } else {
                    mc.player.setVelocity(0, mc.player.getVelocity().y, 0);
                }
                break;
        }
    }

    private boolean isMoving() {
        return mc.player.forwardSpeed != 0 || mc.player.sidewaysSpeed != 0;
    }

    private void setMoveSpeed(double speed) {
        if (mc.player == null)
            return;

        double forward = mc.player.forwardSpeed;
        double strafe = mc.player.sidewaysSpeed;
        float yaw = mc.player.getYaw();

        if (forward == 0.0 && strafe == 0.0) {
            mc.player.setVelocity(0, mc.player.getVelocity().y, 0);
        } else {
            if (forward != 0.0) {
                if (strafe > 0.0) {
                    yaw += (float) (forward > 0.0 ? -45 : 45);
                } else if (strafe < 0.0) {
                    yaw += (float) (forward > 0.0 ? 45 : -45);
                }
                strafe = 0.0;
                if (forward > 0.0) {
                    forward = 1.0;
                } else if (forward < 0.0) {
                    forward = -1.0;
                }
            }
            double rad = Math.toRadians(yaw);
            double sin = Math.sin(rad);
            double cos = Math.cos(rad);

            mc.player.setVelocity(
                    (forward * speed * -sin) + (strafe * speed * cos),
                    mc.player.getVelocity().y,
                    (forward * speed * cos) - (strafe * speed * -sin));
        }
    }

    // Helper to get current planar speed
    private double getSpeed() {
        return Math.hypot(mc.player.getVelocity().x, mc.player.getVelocity().z);
    }
}
