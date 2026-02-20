package com.absolute.client.module.impl.movement;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.lwjgl.glfw.GLFW;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class Strafe extends Module {
    private final NumberSetting range = new NumberSetting("Range", 4.0, 1.0, 6.0, 0.1);
    private final NumberSetting distance = new NumberSetting("Distance", 3.3, 0.1, 6.0, 0.1);
    private final NumberSetting speed = new NumberSetting("Speed", 0.5, 0.1, 1.0, 0.1);
    private final NumberSetting targetMinAngle = new NumberSetting("Target Min Angle", 120.0, 1.0, 360.0, 1.0);
    private final NumberSetting selfMinAngle = new NumberSetting("Self Min Angle", 90.0, 1.0, 360.0, 1.0);
    
    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs", true);
    private final BooleanSetting animals = new BooleanSetting("Animals", false);

    private boolean wasSprinting = false;
    private LivingEntity target = null;

    public Strafe() {
        super("Strafe", "Simple strafe movement around targets", Category.MOVEMENT, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(range);
        addSetting(distance);
        addSetting(speed);
        addSetting(targetMinAngle);
        addSetting(selfMinAngle);
        addSetting(players);
        addSetting(mobs);
        addSetting(animals);
    }

    @Override
    public void onEnable() {
        wasSprinting = false;
        target = null;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.currentScreen != null) {
            return;
        }

        // Reset sprint state if needed
        if (wasSprinting) {
            mc.player.setSprinting(false);
            wasSprinting = false;
        }

        // Find closest target
        target = getClosestTarget();
        if (target == null) {
            return;
        }

        // Find closest target
        target = getClosestTarget();
        if (target == null) {
            return;
        }

        // Check angles
        boolean targetLookingAtPlayer = isLookingAt(target, mc.player, targetMinAngle.getValue() / 2.0);
        boolean playerLookingAtTarget = isLookingAt(mc.player, target, selfMinAngle.getValue() / 2.0);

        if (!targetLookingAtPlayer || !playerLookingAtTarget) {
            return;
        }

        // Check distance and conditions
        double dist = mc.player.distanceTo(target);
        if (dist >= distance.getValue()) {
            return;
        }

        if (mc.player.isTouchingWater() || mc.player.isInLava() || 
            mc.player.horizontalCollision || mc.player.isClimbing() || 
            !mc.player.isOnGround() || mc.player.isUsingItem()) {
            return;
        }

        // Apply strafe movement
        double speedMultiplier = speed.getValue() / 5.0 * 0.1;
        
        double targetX = target.getX();
        double targetZ = target.getZ();
        double playerX = mc.player.getX();
        double playerZ = mc.player.getZ();

        double motionX = mc.player.getVelocity().x;
        double motionZ = mc.player.getVelocity().z;

        if (playerX - targetX > 0.5) {
            motionX += speedMultiplier;
        }
        if (playerX - targetX < -0.5) {
            motionX -= speedMultiplier;
        }
        if (playerZ - targetZ > 0.5) {
            motionZ += speedMultiplier;
        }
        if (playerZ - targetZ < -0.5) {
            motionZ -= speedMultiplier;
        }

        mc.player.setVelocity(motionX, mc.player.getVelocity().y, motionZ);
        wasSprinting = true;
    }

    private LivingEntity getClosestTarget() {
        if (mc.player == null || mc.world == null) {
            return null;
        }

        List<Entity> targets = StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(entity -> entity instanceof LivingEntity)
                .filter(entity -> entity != mc.player)
                .filter(entity -> mc.player.distanceTo(entity) <= range.getValue())
                .filter(entity -> !entity.isRemoved())
                .filter(entity -> ((LivingEntity) entity).getHealth() > 0)
                .filter(this::isValidTarget)
                .sorted(Comparator.comparingDouble(entity -> mc.player.distanceTo(entity)))
                .collect(Collectors.toList());

        if (targets.isEmpty()) {
            return null;
        }
        return (LivingEntity) targets.get(0);
    }

    private boolean isValidTarget(Entity entity) {
        if (entity instanceof PlayerEntity) {
            return players.getValue() && entity != mc.player;
        }
        if (entity instanceof Monster) {
            return mobs.getValue();
        }
        if (entity instanceof AnimalEntity) {
            return animals.getValue();
        }
        return false;
    }

    private boolean isLookingAt(Entity looker, Entity target, double maxAngle) {
        if (looker == null || target == null) {
            return false;
        }

        // Calculate direction vector from looker to target
        double dx = target.getX() - looker.getX();
        double dz = target.getZ() - looker.getZ();
        double targetYaw = Math.toDegrees(Math.atan2(dz, dx)) - 90.0;

        // Get looker's yaw
        float lookerYaw = looker.getYaw();

        // Calculate angle difference
        double angleDiff = Math.abs(wrapDegrees(targetYaw - lookerYaw));

        return angleDiff <= maxAngle;
    }

    private double wrapDegrees(double degrees) {
        double wrapped = degrees % 360.0;
        if (wrapped > 180.0) {
            wrapped -= 360.0;
        } else if (wrapped < -180.0) {
            wrapped += 360.0;
        }
        return wrapped;
    }
}
