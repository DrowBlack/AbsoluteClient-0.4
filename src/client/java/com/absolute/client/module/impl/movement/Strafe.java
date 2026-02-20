package com.absolute.client.module.impl.movement;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.lwjgl.glfw.GLFW;

import static java.lang.Math.*;

public class Strafe extends Module {
    private final ModeSetting boost = new ModeSetting("Boost", "None", "None", "Elytra", "Damage");
    private final NumberSetting speed = new NumberSetting("Speed", 1.3, 0.0, 2.0, 0.1); // v -> boost.getValue() == Boost.Elytra
    // private final NumberSetting velReduction = new NumberSetting("Reduction", 6.0, 0.1, 10.0, 0.1); // v -> boost.getValue() == Boost.Damage
    // private final NumberSetting maxVelocitySpeed = new NumberSetting("MaxVelocity", 0.8, 0.1, 2.0, 0.1); // v -> boost.getValue() == Boost.Damage
    private final BooleanSetting sunrise = new BooleanSetting("Sunrise", true); // v -> boost.getValue() == Boost.Elytra
    private final BooleanSetting rotateOnArrows = new BooleanSetting("RotateOnArrows", false);
    private final BooleanSetting pauseInLiquids = new BooleanSetting("PauseInLiquids", true);
    private final BooleanSetting pauseWhileSneaking = new BooleanSetting("PauseWhileSneaking", true);

    public static double oldSpeed, contextFriction;
    public static boolean needSwap, needSprintState, disabled;
    public static int noSlowTicks;
    static long disableTime;

    public Strafe() {
        super("Strafe", "Better movement control", Category.MOVEMENT, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(boost);
        addSetting(speed);
        // addSetting(velReduction);
        // addSetting(maxVelocitySpeed);
        addSetting(sunrise);
        addSetting(rotateOnArrows); // Added based on instruction
        addSetting(pauseInLiquids); // Added based on instruction
        addSetting(pauseWhileSneaking); // Added based on instruction
    }

    @Override
    public void onEnable() {
        // stage = 1;
        // ticks = 0;
        // baseSpeed = 0.2873D;
        // prevSlot = -1;
    }
    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        
        // Simplified port due to lack of EventMove
        // Use direct velocity manipulation
        
        if (isMoving()) {
            double speedVal = calculateSpeed();
            setMoveSpeed(speedVal);
        } else {
            mc.player.setVelocity(0, mc.player.getVelocity().y, 0);
        }
    }

    public double calculateSpeed() {
        float speedAttributes = getAIMoveSpeed();
        final float frictionFactor = mc.world.getBlockState(new BlockPos.Mutable().set(mc.player.getX(), mc.player.getBoundingBox().getMin(Direction.Axis.Y) - 1.0, mc.player.getZ())).getBlock().getSlipperiness() * 0.91F;
        float n6 = mc.player.hasStatusEffect(StatusEffects.JUMP_BOOST) && mc.player.isUsingItem() ? 0.88f : (float) (oldSpeed > 0.32 && mc.player.isUsingItem() ? 0.88 : 0.91F);
        if (mc.player.isOnGround())
            n6 = frictionFactor;

        float n7 = (float) (0.1631f / Math.pow(n6, 3.0f));
        float n8;
        if (mc.player.isOnGround()) {
            n8 = speedAttributes * n7;
            if (rotateOnArrows.getValue()) {
                 // Simplified logic as we don't have full inventory util here yet
                 n8 += 0.2f; 
            }
            disabled = false;
        } else n8 = 0.0255f;

        boolean noslow = false;
        double max2 = oldSpeed + n8;
        double max = 0.0;

        if (mc.player.isUsingItem() && !sunrise.getValue()) {
             double n10 = oldSpeed + n8 * 0.25;
            if (max2 > (max = Math.max(0.043, n10))) {
                noslow = true;
                ++noSlowTicks;
            } else {
                noSlowTicks = Math.max(noSlowTicks - 1, 0);
            }
        } else {
            noSlowTicks = 0;
        }

        if (noSlowTicks > 3) max2 = max - 0.019;
        else max2 = Math.max(noslow ? 0 : 0.25, max2) - (mc.player.age % 2 == 0 ? 0.001 : 0.002);

        contextFriction = n6;
        if ((mc.player.isInFluid() && pauseInLiquids.getValue()) || (mc.player.isSneaking() && pauseWhileSneaking.getValue())) {
           // ThunderHack logic variables
    // private double baseSpeed;
    // private int stage, ticks, prevSlot;
        } else {
            needSprintState = !mc.player.isSprinting(); // Correct logic from TH? TH: !mc.player.lastSprinting
            needSwap = true;
        }
        
        oldSpeed = max2;
        return max2;
    }

    public float getAIMoveSpeed() {
        return mc.player.getMovementSpeed() * 1.3f; // Simplified logic
    }

    private boolean isMoving() {
        return mc.player.input.movementForward != 0 || mc.player.input.movementSideways != 0;
    }

    private void setMoveSpeed(double speed) {
        double forward = mc.player.input.movementForward;
        double strafe = mc.player.input.movementSideways;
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
}
