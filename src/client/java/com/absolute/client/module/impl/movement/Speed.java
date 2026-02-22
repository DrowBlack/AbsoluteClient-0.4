package com.absolute.client.module.impl.movement;

import com.absolute.client.event.PacketEvent;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class Speed extends Module {
    public final ModeSetting mode = new ModeSetting("Mode", "NCP", "StrictStrafe", "MatrixJB", "NCP", "ElytraLowHop", "MatrixDamage", "GrimEntity", "GrimEntity2", "FireWork", "Vanilla", "GrimIce", "GrimCombo");
    public final BooleanSetting useTimer = new BooleanSetting("Use Timer", false);
    public final BooleanSetting pauseInLiquids = new BooleanSetting("PauseInLiquids", false);
    public final BooleanSetting pauseWhileSneaking = new BooleanSetting("PauseWhileSneaking", false);
    public final NumberSetting speed = new NumberSetting("Speed", 1.0, 0.1, 10.0, 0.1); // For Vanilla mode

    // ThunderHack logic variables
    // private double baseSpeed;
    // private int stage, ticks, prevSlot;
    // private float prevForward = 0;
    // private thunder.hack.utility.Timer elytraDelay...

    public Speed() {
        super("Speed", "Makes you move faster", Category.MOVEMENT, GLFW.GLFW_KEY_B);
        addSetting(mode);
        addSetting(useTimer);
        addSetting(pauseInLiquids);
        addSetting(pauseWhileSneaking);
        addSetting(speed);
    }

    @Override
    public void onEnable() {
        // stage = 1;
        // ticks = 0;
        // baseSpeed = 0.2873D;
        // prevSlot = -1;
    }

    @Override
    public void onDisable() {
        // Reset timer if we had one
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        if ((mc.player.isInFluid() && pauseInLiquids.getValue()) || (mc.player.isSneaking() && pauseWhileSneaking.getValue())) {
            return;
        }

        switch (mode.getValue()) {
            case "Vanilla":
                if (isMoving()) {
                    setMoveSpeed(speed.getValue());
                } else {
                    mc.player.setVelocity(0, mc.player.getVelocity().y, 0);
                }
                break;
            case "NCP":
                if (isMoving()) {
                    if (mc.player.isOnGround()) {
                         mc.player.jump();
                         setMoveSpeed(0.485);
                    } else {
                        setMoveSpeed(getSpeed()); // maintain speed
                    }
                }
                break;
             // Other modes would require more complex porting of utility classes
             // For now, providing basic implementation for core requested modes
        }
    }

    private boolean isMoving() {
        return mc.player.input.movementForward != 0 || mc.player.input.movementSideways != 0;
    }
    
    // Helper to get current planar speed
    private double getSpeed() {
        return Math.hypot(mc.player.getVelocity().x, mc.player.getVelocity().z);
    }

    private void setMoveSpeed(double speed) {
        if (mc.player == null) return;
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
            mc.player.setVelocity((forward * speed * -sin) + (strafe * speed * cos), mc.player.getVelocity().y, (forward * speed * cos) - (strafe * speed * -sin));
        }
    }
}
