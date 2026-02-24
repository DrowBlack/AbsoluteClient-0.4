package com.absolute.client.module.impl.combat;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.module.impl.movement.Speed;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class TargetStrafe extends Module {

    private final NumberSetting distance = new NumberSetting("Distance", 3.0, 0.1, 7.0, 0.1);
    private final BooleanSetting jump = new BooleanSetting("Jump", true);
    private final BooleanSetting space = new BooleanSetting("Space", false); // Only strafe when space is held

    private boolean direction = true;

    public TargetStrafe() {
        super("TargetStrafe", "Strafes around your target.", Category.COMBAT, 0);
        addSetting(distance);
        addSetting(jump);
        addSetting(space);
    }
    
    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        
        if (space.getValue() && !mc.options.jumpKey.isPressed()) return;
        
        LivingEntity target = getTarget();
        if (target == null) return;
        
        if (mc.player.horizontalCollision) {
            direction = !direction;
        }
        
        if (mc.player.verticalCollision && jump.getValue() && mc.player.isOnGround()) { // Simplistic auto jump check
             // But usually you want to jump if moving
             if (isMoving()) mc.player.jump();
        }
        
        double speed = getSpeed();
        if (speed == 0) speed = 0.2873; // Base move speed fallback
        
        // Calculate strafe
        float yaw = getRotation(target);
        setSpeed(speed, yaw, direction ? 1 : -1, 0); // Strafe
    }
    
    private LivingEntity getTarget() {
        KillAura ka = KillAura.getInstance();
            
        if (ka != null && ka.isEnabled()) {
             Entity t = ka.getTarget();
             if (t instanceof LivingEntity) return (LivingEntity) t;
        }
        return null;
    }
    
    private float getRotation(Entity target) {
        double x = target.getX() - mc.player.getX();
        double z = target.getZ() - mc.player.getZ();
        return (float)Math.toDegrees(Math.atan2(z, x)) - 90F;
    }
    
    private void setSpeed(double speed, float yaw, double strafe, double forward) {
        if (forward == 0 && strafe == 0) {
            mc.player.setVelocity(0, mc.player.getVelocity().y, 0);
            return;
        }
        
        float strafeYaw = yaw;
        if (forward != 0) {
            if (strafe > 0) {
                strafeYaw += (forward > 0 ? -45 : 45);
            } else if (strafe < 0) {
                strafeYaw += (forward > 0 ? 45 : -45);
            }
            strafe = 0;
            if (forward > 0) forward = 1;
            else if (forward < 0) forward = -1;
        }
        
        // TargetStrafe specific:
        // We want to orbit.
        // Move sideways relative to look at target.
        // yaw is look at target.
        // strafe = 1 (right), -1 (left).
        
        // Adjust for distance
        double dist = mc.player.distanceTo(getTarget());
        if (dist > distance.getValue() + 0.5) {
             // Move closer (forward + strafe)
             // But actually we usually just strafe and let player control forward/back or auto approach?
             // TargetStrafe usually forces maintaining distance.
             // If too far, move forward towards target.
             forward = 1;
        } else if (dist < distance.getValue() - 0.5) {
             // Move away
             forward = -1;
        } else {
             forward = 0;
        }
        
        // Recalculate with forward component
        if (forward != 0) {
              if (strafe > 0) {
                strafeYaw += (forward > 0 ? -45 : 45);
            } else if (strafe < 0) {
                strafeYaw += (forward > 0 ? 45 : -45);
            }
            strafe = 0;
        }
        
        double rad = Math.toRadians(strafeYaw);
        mc.player.setVelocity(-Math.sin(rad) * speed, mc.player.getVelocity().y, Math.cos(rad) * speed);
    }
    
    private double getSpeed() {
        return Math.hypot(mc.player.getVelocity().x, mc.player.getVelocity().z);
    }
    
    private boolean isMoving() {
        return mc.player.forwardSpeed != 0 || mc.player.sidewaysSpeed != 0;
    }
}
