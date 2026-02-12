package com.absolute.client.module.combat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Selects the best target from a list of valid candidates based on priority mode.
 * Handles target locking logic and validates locked targets.
 */
public class TargetSelector {
    private final MinecraftClient mc;
    private final Map<Entity, Long> lastDamagedMap;

    public TargetSelector() {
        this.mc = MinecraftClient.getInstance();
        this.lastDamagedMap = new HashMap<>();
    }

    /**
     * Selects the best target from a list of candidates based on the priority mode.
     * Handles target locking logic for Single Target and Switch Target modes.
     * 
     * For Single Target mode (Requirement 4.1):
     * - Maintains lock on the same target if it's still in the candidates list
     * - Clears lock and selects new target if current target becomes invalid (Requirements 4.3, 4.4, 4.5)
     * 
     * For Switch Target mode (Requirement 4.2):
     * - Re-evaluates and potentially switches targets every tick based on priority mode
     * 
     * @param candidates List of valid target candidates (pre-filtered by TargetDetector)
     * @param priority The priority mode to use for selection
     * @param mode The target mode (Single Target or Switch Target)
     * @param currentTarget The currently locked target (may be null)
     * @return The selected target, or null if no valid target exists
     */
    public Entity selectTarget(
            List<Entity> candidates,
            PriorityMode priority,
            TargetMode mode,
            Entity currentTarget
    ) {
        // If no candidates, return null
        if (candidates == null || candidates.isEmpty()) {
            return null;
        }

        // Handle Single Target mode - maintain lock on same target
        if (mode == TargetMode.SINGLE_TARGET && currentTarget != null) {
            // Check if current target is still in the candidate list
            // The candidates list is pre-filtered by TargetDetector, so if the target
            // is in the list, it means it's still alive, in range, and in FOV
            if (candidates.contains(currentTarget)) {
                return currentTarget; // Maintain lock (Requirement 4.1)
            }
            // Current target is no longer valid (died, out of range, or out of FOV)
            // Fall through to select new target (Requirements 4.3, 4.4, 4.5)
        }

        // Handle Switch Target mode - always re-evaluate based on priority
        // Also handles Single Target mode when current target is invalid or null
        switch (priority) {
            case DISTANCE:
                return selectByDistance(candidates);
            case HEALTH:
                return selectByHealth(candidates);
            case FOV:
                return selectByFOV(candidates);
            case LAST_DAMAGED:
                return selectByLastDamaged(candidates);
            default:
                return null;
        }
    }

    /**
     * Selects the closest entity from the candidate list.
     * 
     * @param candidates List of valid target candidates
     * @return The closest entity, or null if list is empty
     */
    public Entity selectByDistance(List<Entity> candidates) {
        if (candidates == null || candidates.isEmpty() || mc.player == null) {
            return null;
        }

        Entity closest = null;
        double minDistance = Double.MAX_VALUE;

        for (Entity entity : candidates) {
            double distance = mc.player.distanceTo(entity);
            if (distance < minDistance) {
                minDistance = distance;
                closest = entity;
            }
        }

        return closest;
    }

    /**
     * Selects the entity with the lowest health from the candidate list.
     * 
     * @param candidates List of valid target candidates
     * @return The entity with lowest health, or null if list is empty
     */
    public Entity selectByHealth(List<Entity> candidates) {
        if (candidates == null || candidates.isEmpty()) {
            return null;
        }

        Entity lowestHealth = null;
        float minHealth = Float.MAX_VALUE;

        for (Entity entity : candidates) {
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity) entity;
                float health = livingEntity.getHealth();
                
                if (health < minHealth) {
                    minHealth = health;
                    lowestHealth = entity;
                }
            }
        }

        return lowestHealth;
    }

    /**
     * Selects the entity closest to the player's current look direction.
     * Calculates the angular offset from the crosshair for each entity.
     * 
     * @param candidates List of valid target candidates
     * @return The entity closest to crosshair, or null if list is empty
     */
    public Entity selectByFOV(List<Entity> candidates) {
        if (candidates == null || candidates.isEmpty() || mc.player == null) {
            return null;
        }

        Entity closestToFOV = null;
        double minAngle = Double.MAX_VALUE;

        // Get player's eye position and rotation
        Vec3d playerEyePos = mc.player.getEyePos();
        float playerYaw = mc.player.getYaw();
        float playerPitch = mc.player.getPitch();

        // Calculate player's look direction vector
        float yawRad = (float) Math.toRadians(playerYaw);
        float pitchRad = (float) Math.toRadians(playerPitch);
        
        Vec3d playerLookDirection = new Vec3d(
            -Math.sin(yawRad) * Math.cos(pitchRad),
            -Math.sin(pitchRad),
            Math.cos(yawRad) * Math.cos(pitchRad)
        ).normalize();

        for (Entity entity : candidates) {
            // Get entity center position
            Vec3d entityPos = entity.getBoundingBox().getCenter();

            // Calculate direction vector from player to entity
            Vec3d directionToEntity = entityPos.subtract(playerEyePos).normalize();

            // Calculate angle between player look direction and direction to entity
            double dotProduct = playerLookDirection.dotProduct(directionToEntity);
            double angleRadians = Math.acos(MathHelper.clamp(dotProduct, -1.0, 1.0));
            double angleDegrees = Math.toDegrees(angleRadians);

            if (angleDegrees < minAngle) {
                minAngle = angleDegrees;
                closestToFOV = entity;
            }
        }

        return closestToFOV;
    }

    /**
     * Selects the entity that the player most recently damaged.
     * Tracks damage events and returns the entity with the most recent timestamp.
     * 
     * @param candidates List of valid target candidates
     * @return The most recently damaged entity, or null if no damage history exists
     */
    public Entity selectByLastDamaged(List<Entity> candidates) {
        if (candidates == null || candidates.isEmpty()) {
            return null;
        }

        Entity lastDamaged = null;
        long mostRecentTime = 0;

        for (Entity entity : candidates) {
            Long damageTime = lastDamagedMap.get(entity);
            if (damageTime != null && damageTime > mostRecentTime) {
                mostRecentTime = damageTime;
                lastDamaged = entity;
            }
        }

        // If no damage history exists, fall back to distance priority
        if (lastDamaged == null) {
            return selectByDistance(candidates);
        }

        return lastDamaged;
    }

    /**
     * Records that the player damaged an entity at the current time.
     * This is used by the Last Damaged priority mode.
     * 
     * @param entity The entity that was damaged
     */
    public void recordDamage(Entity entity) {
        if (entity != null) {
            lastDamagedMap.put(entity, System.currentTimeMillis());
        }
    }

    /**
     * Clears the damage history for a specific entity.
     * Should be called when an entity dies or is removed.
     * 
     * @param entity The entity to clear damage history for
     */
    public void clearDamageHistory(Entity entity) {
        if (entity != null) {
            lastDamagedMap.remove(entity);
        }
    }

    /**
     * Clears all damage history.
     * Should be called when the module is disabled.
     */
    public void clearAllDamageHistory() {
        lastDamagedMap.clear();
    }

    /**
     * Validates that a target is still valid for aiming.
     * 
     * Checks multiple conditions to ensure target validity:
     * - Entity is not null and player exists
     * - Entity is not removed from the world
     * - Entity is alive (for LivingEntity) - Requirement 4.3
     * - Entity is within maximum range - Requirement 4.4
     * - Entity is within FOV angle - Requirement 4.5
     * 
     * This method is used to validate locked targets and should be called
     * by the main module to check if the current target should be cleared.
     * 
     * @param target The target to validate
     * @param maxRange Maximum allowed range
     * @param fovAngle Maximum allowed FOV angle
     * @return true if the target is valid, false otherwise
     */
    public boolean isTargetValid(Entity target, double maxRange, double fovAngle) {
        if (target == null || mc.player == null) {
            return false;
        }

        // Check if entity is removed or dead (Requirement 4.3)
        if (target.isRemoved()) {
            return false;
        }

        if (target instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity) target;
            if (livingEntity.isDead() || livingEntity.getHealth() <= 0) {
                return false; // Target died (Requirement 4.3)
            }
        }

        // Check if entity is within range (Requirement 4.4)
        double distance = mc.player.distanceTo(target);
        if (distance > maxRange) {
            return false; // Target moved outside max range (Requirement 4.4)
        }

        // Check if entity is within FOV (Requirement 4.5)
        if (!isInFOV(target, fovAngle)) {
            return false; // Target moved outside FOV angle (Requirement 4.5)
        }

        return true;
    }

    /**
     * Checks if an entity is within the player's field of view.
     * 
     * @param entity The entity to check
     * @param fovAngle The FOV angle in degrees
     * @return true if the entity is within FOV, false otherwise
     */
    private boolean isInFOV(Entity entity, double fovAngle) {
        if (mc.player == null) {
            return false;
        }

        // Get player's eye position and rotation
        Vec3d playerEyePos = mc.player.getEyePos();
        float playerYaw = mc.player.getYaw();
        float playerPitch = mc.player.getPitch();

        // Get entity center position
        Vec3d entityPos = entity.getBoundingBox().getCenter();

        // Calculate direction vector from player to entity
        Vec3d directionToEntity = entityPos.subtract(playerEyePos).normalize();

        // Calculate player's look direction vector
        float yawRad = (float) Math.toRadians(playerYaw);
        float pitchRad = (float) Math.toRadians(playerPitch);
        
        Vec3d playerLookDirection = new Vec3d(
            -Math.sin(yawRad) * Math.cos(pitchRad),
            -Math.sin(pitchRad),
            Math.cos(yawRad) * Math.cos(pitchRad)
        ).normalize();

        // Calculate angle between player look direction and direction to entity
        double dotProduct = playerLookDirection.dotProduct(directionToEntity);
        double angleRadians = Math.acos(MathHelper.clamp(dotProduct, -1.0, 1.0));
        double angleDegrees = Math.toDegrees(angleRadians);

        // Check if angle is within FOV
        return angleDegrees <= fovAngle;
    }
}
