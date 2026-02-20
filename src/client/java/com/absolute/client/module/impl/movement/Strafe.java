package com.absolute.client.module.impl.movement;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;

public class Strafe extends Module {

    public Strafe() {
        super("Strafe", "Allows free movement and turning in mid-air", Category.MOVEMENT, 0);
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

        double speed = Math.sqrt(mc.player.getVelocity().x * mc.player.getVelocity().x + mc.player.getVelocity().z * mc.player.getVelocity().z);
        if (speed < 0.22) speed = 0.22;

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