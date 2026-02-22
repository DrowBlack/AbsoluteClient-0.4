package com.absolute.client.module.impl.movement;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.NumberSetting;

public class Bhop extends Module {

    public final NumberSetting multiplier = new NumberSetting("Multiplier", 1.2, 0.5, 2.5, 0.1);

    public Bhop() {
        super("Bhop", "Bhop movement to increase speed", Category.MOVEMENT, 0);
        addSetting(multiplier);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (mc.player.isSneaking() || mc.player.isClimbing() || mc.player.isInFluid()) return;

        double forward = mc.player.input.movementForward;
        double strafe = mc.player.input.movementSideways;
        float yaw = mc.player.getYaw();

        if (forward == 0.0 && strafe == 0.0) {
            mc.player.setVelocity(0.0, mc.player.getVelocity().y, 0.0);
            return;
        }

        if (mc.player.isOnGround()) {
            mc.player.jump();
            double baseSpeed = 0.2873 * multiplier.getValue();
            setMotion(forward, strafe, yaw, baseSpeed);
        } else {
            double speed = Math.sqrt(mc.player.getVelocity().x * mc.player.getVelocity().x + mc.player.getVelocity().z * mc.player.getVelocity().z);
            speed -= speed / 159.0;
            setMotion(forward, strafe, yaw, Math.max(speed, 0.25));
        }
    }

    private void setMotion(double forward, double strafe, float yaw, double speed) {
        double angle = Math.toRadians(yaw);
        if (forward != 0.0) {
            if (strafe > 0.0) {
                angle += (forward > 0.0 ? -Math.PI / 4 : Math.PI / 4);
            } else if (strafe < 0.0) {
                angle += (forward > 0.0 ? Math.PI / 4 : -Math.PI / 4);
            }
            strafe = 0.0;
            if (forward > 0.0) forward = 1.0;
            else if (forward < 0.0) forward = -1.0;
        }

        double x = forward * speed * -Math.sin(angle) + strafe * speed * Math.cos(angle);
        double z = forward * speed * Math.cos(angle) - strafe * speed * -Math.sin(angle);

        mc.player.setVelocity(x, mc.player.getVelocity().y, z);
    }
}