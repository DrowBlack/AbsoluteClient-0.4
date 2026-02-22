package com.absolute.client.module.combat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.StreamSupport;

/**
 * Scans the game world for valid entities within range and FOV.
 * Applies various filters including range, FOV, entity type, visibility, weapon requirement, and teammate filtering.
 */
public class TargetDetector {
    private final MinecraftClient mc;

    public TargetDetector() {
        this.mc = MinecraftClient.getInstance();
    }

    /**
     * Detects all valid targets based on the provided filtering criteria.
     * 
     * @param minRange Minimum distance from player (entities closer are excluded)
     * @param maxRange Maximum distance from player (entities farther are excluded)
     * @param fovAngle Field of view angle in degrees (entities outside FOV are excluded)
     * @param filter Entity type filter (Players Only, Mobs Only, or Both)
     * @param requireVisible If true, only entities with unobstructed line of sight are included
     * @param requireWeapon If true, only detect targets when player is holding a weapon
     * @param ignoreTeammates If true, exclude entities marked as teammates
     * @return List of valid target entities
     */
    public List<Entity> detectTargets(
            double minRange,
            double maxRange,
            double fovAngle,
            EntityFilter filter,
            boolean requireVisible,
            boolean requireWeapon,
            boolean ignoreTeammates
    ) {
        // Performance profiling (Requirement 10.1)
        long startTime = System.nanoTime();
        
        // Validate preconditions
        if (mc.player == null || mc.world == null) {
            return new ArrayList<>();
        }

        // Check weapon requirement
        if (requireWeapon && !isHoldingWeapon()) {
            return new ArrayList<>();
        }

        List<Entity> validTargets = new ArrayList<>();
        int scannedCount = 0;

        // Scan all entities in the world
        for (Entity entity : mc.world.getEntities()) {
            scannedCount++;
            
            // Skip the player itself
            if (entity == mc.player) {
                continue;
            }

            // Skip non-living entities
            if (!(entity instanceof LivingEntity)) {
                continue;
            }

            // Skip removed entities
            if (entity.isRemoved()) {
                continue;
            }

            // Apply entity type filter
            if (!filter.matches(entity)) {
                continue;
            }

            // Apply teammate filter
            if (ignoreTeammates && isTeammate(entity)) {
                continue;
            }

            // Calculate distance to entity
            double distance = getDistanceToEntity(entity);

            // Apply minimum range filter
            if (distance < minRange) {
                continue;
            }

            // Apply maximum range filter
            if (distance > maxRange) {
                continue;
            }

            // Apply FOV filter
            if (!isInFOV(entity, fovAngle)) {
                continue;
            }

            // Apply visibility filter
            if (requireVisible && !isVisible(entity)) {
                continue;
            }

            // Entity passed all filters
            validTargets.add(entity);
        }
        
        // Performance profiling - log if detection takes too long (Requirement 10.1)
        long endTime = System.nanoTime();
        long durationNanos = endTime - startTime;
        double durationMs = durationNanos / 1_000_000.0;
        
        // Only log if detection takes more than 1ms (performance threshold)
        if (durationMs > 1.0) {
            System.err.printf("[CombatAimbot] WARNING: Target detection took %.3f ms (scanned %d entities, found %d targets)%n", 
                durationMs, scannedCount, validTargets.size());
        }

        return validTargets;
    }

    /**
     * Checks if an entity is within the player's field of view.
     * 
     * IMPROVED: Now supports 360° targeting when FOV is set to 180°.
     * This allows targeting enemies behind the player for better combat awareness.
     * 
     * @param entity The entity to check
     * @param fovAngle The FOV angle in degrees (180 = full 360° targeting)
     * @return true if the entity is within FOV, false otherwise
     */
    public boolean isInFOV(Entity entity, double fovAngle) {
        if (mc.player == null) {
            return false;
        }

        // IMPROVEMENT: If FOV is 180°, allow 360° targeting (no FOV restriction)
        // This lets the aimbot target enemies behind the player
        if (fovAngle >= 180.0) {
            return true; // Accept all entities regardless of angle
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

    /**
     * Checks if there is an unobstructed line of sight to the entity.
     * Uses Minecraft's built-in canSee method which performs raycasting.
     * 
     * @param entity The entity to check
     * @return true if the entity is visible, false otherwise
     */
    public boolean isVisible(Entity entity) {
        if (mc.player == null) {
            return false;
        }

        return mc.player.canSee(entity);
    }

    /**
     * Checks if the player is currently holding a weapon item.
     * A weapon is defined as any item with "Sword", "Axe", "Trident", "Bow", or "Crossbow" in its class name.
     * 
     * @return true if holding a weapon, false otherwise
     */
    public boolean isHoldingWeapon() {
        if (mc.player == null) {
            return false;
        }

        Item item = mc.player.getMainHandStack().getItem();
        String className = item.getClass().getSimpleName();
        
        return className.contains("Sword") || 
               className.contains("Axe") || 
               className.contains("Trident") ||
               className.contains("Bow") ||
               className.contains("Crossbow");
    }

    /**
     * Checks if an entity is marked as a teammate.
     * In Minecraft, teammates are entities on the same team as the player.
     * 
     * @param entity The entity to check
     * @return true if the entity is a teammate, false otherwise
     */
    public boolean isTeammate(Entity entity) {
        if (mc.player == null) {
            return false;
        }

        // Check if both player and entity are on the same team
        return entity.isTeammate(mc.player);
    }

    /**
     * Calculates the distance from the player to the entity.
     * 
     * @param entity The entity to measure distance to
     * @return The distance in blocks
     */
    public double getDistanceToEntity(Entity entity) {
        if (mc.player == null) {
            return Double.MAX_VALUE;
        }

        return mc.player.distanceTo(entity);
    }
}
