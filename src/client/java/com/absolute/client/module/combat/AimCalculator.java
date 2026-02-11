package com.absolute.client.module.combat;

import com.absolute.client.util.RotationAngles;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Calculates aim angles and target points for the Combat Aimbot.
 * Handles multipoint targeting, velocity prediction, and angle conversion.
 */
public class AimCalculator {
    private final MinecraftClient client;
    private final java.util.Random random;

    public AimCalculator(MinecraftClient client) {
        this.client = client;
        this.random = new java.util.Random();
    }

    /**
     * Calculates the optimal aim point on the target's hitbox based on the multipoint mode.
     * 
     * @param target The entity to aim at
     * @param mode The multipoint mode (Center, Closest, or Mixed)
     * @return The 3D position to aim at
     */
    public Vec3d getAimPoint(Entity target, MultipointMode mode) {
        if (target == null) {
            return Vec3d.ZERO;
        }

        Box hitbox = target.getBoundingBox();
        
        switch (mode) {
            case CENTER:
                return getHitboxCenter(hitbox);
            
            case CLOSEST:
                return getClosestPointOnHitbox(hitbox);
            
            case MIXED:
                Vec3d center = getHitboxCenter(hitbox);
                Vec3d closest = getClosestPointOnHitbox(hitbox);
                // Interpolate 50% between center and closest
                return center.lerp(closest, 0.5);
            
            default:
                return getHitboxCenter(hitbox);
        }
    }

    /**
     * Calculates the center point of an entity's hitbox.
     * 
     * @param hitbox The entity's bounding box
     * @return The center position of the hitbox
     */
    private Vec3d getHitboxCenter(Box hitbox) {
        return hitbox.getCenter();
    }

    /**
     * Calculates the closest point on the entity's hitbox to the player's eye position.
     * 
     * @param hitbox The entity's bounding box
     * @return The closest point on the hitbox to the player
     */
    private Vec3d getClosestPointOnHitbox(Box hitbox) {
        if (client.player == null) {
            return hitbox.getCenter();
        }

        Vec3d eyePos = client.player.getEyePos();
        
        // Clamp the player's eye position to the hitbox bounds
        // This gives us the closest point on the box to the player
        double closestX = clamp(eyePos.x, hitbox.minX, hitbox.maxX);
        double closestY = clamp(eyePos.y, hitbox.minY, hitbox.maxY);
        double closestZ = clamp(eyePos.z, hitbox.minZ, hitbox.maxZ);
        
        return new Vec3d(closestX, closestY, closestZ);
    }

    /**
     * Predicts the future position of a moving target based on its velocity.
     * Uses the target's current velocity and estimated time to impact to calculate
     * where the target will be when the attack reaches it.
     * 
     * @param target The entity to predict position for
     * @param currentAimPoint The current aim point on the target
     * @return The predicted future position, or current position if target is stationary
     */
    public Vec3d predictPosition(Entity target, Vec3d currentAimPoint) {
        if (target == null || client.player == null) {
            return currentAimPoint;
        }

        // Get target's velocity
        Vec3d velocity = target.getVelocity();
        
        // Check if target is stationary (zero or near-zero velocity)
        // Use a small epsilon to handle floating point precision
        double velocityMagnitude = velocity.length();
        if (velocityMagnitude < 0.001) {
            // Target is stationary, return current position
            return currentAimPoint;
        }

        // Calculate distance to target
        Vec3d playerEyePos = client.player.getEyePos();
        double distanceToTarget = playerEyePos.distanceTo(currentAimPoint);
        
        // Estimate time to impact based on projectile speed
        // For melee attacks or instant hits, this will be very small
        // For projectiles, we use a typical arrow speed (~3.0 blocks/tick or ~60 blocks/second)
        double projectileSpeed = 3.0; // blocks per tick
        double timeToImpact = distanceToTarget / projectileSpeed;
        
        // Clamp time to impact to reasonable values (0.1 to 5.0 ticks)
        // This prevents over-prediction for very far targets
        timeToImpact = clamp(timeToImpact, 0.1, 5.0);
        
        // Calculate predicted position: current position + (velocity * time)
        Vec3d predictedOffset = velocity.multiply(timeToImpact);
        Vec3d predictedPosition = currentAimPoint.add(predictedOffset);
        
        return predictedPosition;
    }

    /**
     * Converts a 3D target position to yaw and pitch rotation angles.
     * Uses trigonometry to calculate the angles needed to look from the player's
     * eye position toward the target position.
     * 
     * @param targetPosition The 3D position to aim at
     * @return RotationAngles with yaw and pitch needed to look at the target
     */
    public RotationAngles positionToAngles(Vec3d targetPosition) {
        if (targetPosition == null || client.player == null) {
            return new RotationAngles(0, 0);
        }

        // Get player's eye position (camera position)
        Vec3d eyePos = client.player.getEyePos();
        
        // Calculate the difference vector from eye to target
        double deltaX = targetPosition.x - eyePos.x;
        double deltaY = targetPosition.y - eyePos.y;
        double deltaZ = targetPosition.z - eyePos.z;
        
        // Calculate horizontal distance (distance in XZ plane)
        double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
        
        // Calculate yaw (horizontal rotation)
        // atan2 returns angle in radians, convert to degrees
        // Minecraft's yaw: 0 = south (+Z), 90 = west (-X), 180/-180 = north (-Z), -90 = east (+X)
        float yaw = (float) Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0f;
        
        // Calculate pitch (vertical rotation)
        // Negative because looking up is negative pitch in Minecraft
        float pitch = (float) -Math.toDegrees(Math.atan2(deltaY, horizontalDistance));
        
        // RotationAngles constructor automatically applies normalization and clamping
        return new RotationAngles(yaw, pitch);
    }

    /**
     * Applies smoothness and subtle randomization to target angles to create more natural-looking aim.
     * IMPROVED: Reduced randomization for smoother, less jittery aim movement.
     * 
     * Adds very small random variations to create human-like micro-adjustments.
     * The randomization is minimal to prevent camera shake while maintaining natural appearance.
     * 
     * @param targetAngles The calculated target rotation angles
     * @param currentAngles The current rotation angles
     * @param horizontalSpeed The configured horizontal rotation speed limit
     * @param verticalSpeed The configured vertical rotation speed limit
     * @return Modified target angles with smoothness applied
     */
    public RotationAngles applySmoothness(RotationAngles targetAngles, RotationAngles currentAngles, 
                                          float horizontalSpeed, float verticalSpeed) {
        if (targetAngles == null || currentAngles == null) {
            return targetAngles;
        }

        // Calculate the angular differences
        float yawDiff = RotationAngles.angleDifference(currentAngles.getYaw(), targetAngles.getYaw());
        float pitchDiff = RotationAngles.angleDifference(currentAngles.getPitch(), targetAngles.getPitch());

        // IMPROVEMENT: Significantly reduced speed variations (±5% instead of ±20%)
        // This creates smoother movement with less jitter
        float yawSpeedVariation = horizontalSpeed * (random.nextFloat() * 0.1f - 0.05f);
        float pitchSpeedVariation = verticalSpeed * (random.nextFloat() * 0.1f - 0.05f);
        
        float effectiveYawSpeed = horizontalSpeed + yawSpeedVariation;
        float effectivePitchSpeed = verticalSpeed + pitchSpeedVariation;
        
        // Ensure speeds remain positive and within reasonable bounds
        effectiveYawSpeed = Math.max(0.1f, Math.min(effectiveYawSpeed, horizontalSpeed * 1.05f));
        effectivePitchSpeed = Math.max(0.1f, Math.min(effectivePitchSpeed, verticalSpeed * 1.05f));

        // IMPROVEMENT: Much smaller random offsets (±0.1 degrees instead of ±0.5)
        // This reduces camera shake while maintaining subtle human-like variations
        float yawOffset = (random.nextFloat() * 0.2f - 0.1f);
        float pitchOffset = (random.nextFloat() * 0.2f - 0.1f);

        // Apply the offsets to the target angles
        float modifiedTargetYaw = targetAngles.getYaw() + yawOffset;
        float modifiedTargetPitch = targetAngles.getPitch() + pitchOffset;

        // Calculate the new rotation with speed limits applied
        // Clamp the rotation change to the effective speed limits
        float newYaw = currentAngles.getYaw() + clampFloat(yawDiff, -effectiveYawSpeed, effectiveYawSpeed);
        float newPitch = currentAngles.getPitch() + clampFloat(pitchDiff, -effectivePitchSpeed, effectivePitchSpeed);

        // Return the smoothed rotation angles
        return new RotationAngles(newYaw, newPitch);
    }

    /**
     * Applies very subtle random offsets to a target aim point to create natural-looking variations.
     * IMPROVED: Reduced offsets (±0.05 blocks instead of ±0.1) for smoother, less jittery aim.
     * 
     * The offsets are minimal and independent for each axis to prevent camera shake
     * while maintaining subtle human-like micro-adjustments.
     * 
     * @param aimPoint The original aim point
     * @return The aim point with subtle random offsets applied
     */
    public Vec3d applyAimPointRandomization(Vec3d aimPoint) {
        if (aimPoint == null) {
            return aimPoint;
        }

        // IMPROVEMENT: Much smaller random offsets (±0.05 blocks instead of ±0.1)
        // This significantly reduces camera shake while maintaining natural appearance
        double xOffset = (random.nextDouble() * 0.1 - 0.05);
        double yOffset = (random.nextDouble() * 0.1 - 0.05);
        double zOffset = (random.nextDouble() * 0.1 - 0.05);

        return aimPoint.add(xOffset, yOffset, zOffset);
    }

    /**
     * Clamps a float value between min and max.
     */
    private float clampFloat(float value, float min, float max) {
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }

    /**
     * Clamps a value between min and max.
     */
    private double clamp(double value, double min, double max) {
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }
}
