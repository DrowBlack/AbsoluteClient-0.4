package com.absolute.client.module.combat;

import com.absolute.client.util.RotationAngles;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

/**
 * Applies calculated rotations to the player camera or network packets.
 * Handles different aim modes: Regular, Linear, Instant, and Silent.
 * 
 * IMPROVED: Now uses Bezier curve interpolation for more natural, human-like aim movement.
 * This prevents camera shake and creates smooth acceleration/deceleration curves.
 * 
 * Requirements:
 * - 3.1: Regular mode (distance-based speed scaling)
 * - 3.2: Linear mode (constant speed)
 * - 3.3: Instant mode (immediate snap)
 * - 3.4: Silent mode (server-side packets only)
 * - 3.5: Separate horizontal and vertical speed multipliers
 * - 3.6: Rotation convergence (stop when target reached)
 * - 9.1: Update player camera for Regular/Linear/Instant modes
 * - 9.2: Send rotation packets for Silent mode
 * - 9.5: Smooth interpolation between angles
 */
public class RotationApplier {
    private final MinecraftClient client;
    
    // Convergence threshold - stop rotating when within this many degrees of target
    private static final float CONVERGENCE_EPSILON = 0.1f;
    
    // IMPROVEMENT: Track rotation progress for smooth Bezier interpolation
    private float rotationProgress = 0.0f;
    private RotationAngles lastTargetAngles = null;

    public RotationApplier(MinecraftClient client) {
        this.client = client;
    }
    
    /**
     * Applies a cubic Bezier curve easing function for smooth acceleration/deceleration.
     * This creates more natural-looking aim movement that mimics human behavior.
     * 
     * The curve starts slow, accelerates in the middle, and decelerates at the end.
     * This prevents sudden camera movements and reduces shake.
     * 
     * @param t Progress value between 0.0 and 1.0
     * @return Eased value between 0.0 and 1.0
     */
    private float easeInOutCubic(float t) {
        // Cubic Bezier curve: starts slow, fast in middle, ends slow
        // This mimics natural human aim adjustment
        if (t < 0.5f) {
            return 4.0f * t * t * t;
        } else {
            float f = (2.0f * t) - 2.0f;
            return 0.5f * f * f * f + 1.0f;
        }
    }
    
    /**
     * Applies a quadratic ease-out function for smooth deceleration.
     * This creates a natural slowing effect as the aim approaches the target.
     * 
     * @param t Progress value between 0.0 and 1.0
     * @return Eased value between 0.0 and 1.0
     */
    private float easeOutQuad(float t) {
        return t * (2.0f - t);
    }

    /**
     * Applies rotation to the player based on the aim mode.
     * 
     * @param targetAngles The target rotation angles to aim at
     * @param mode The aim mode to use
     * @param horizontalSpeed The horizontal rotation speed multiplier
     * @param verticalSpeed The vertical rotation speed multiplier
     */
    public void applyRotation(
            RotationAngles targetAngles,
            AimMode mode,
            float horizontalSpeed,
            float verticalSpeed
    ) {
        if (targetAngles == null || client.player == null) {
            return;
        }

        switch (mode) {
            case REGULAR:
                applyRegularMode(targetAngles, horizontalSpeed, verticalSpeed);
                break;
            case LINEAR:
                applyLinearMode(targetAngles, horizontalSpeed, verticalSpeed);
                break;
            case INSTANT:
                applyInstantMode(targetAngles);
                break;
            case SILENT:
                applySilentMode(targetAngles);
                break;
        }
    }

    /**
     * Applies Regular mode rotation: smooth Bezier curve interpolation.
     * IMPROVED: Uses cubic Bezier easing for natural acceleration/deceleration.
     * This prevents camera shake and creates human-like aim movement.
     * 
     * Requirements: 3.1, 3.5, 3.6, 9.1, 9.5
     * 
     * @param targetAngles The target rotation angles
     * @param horizontalSpeed The horizontal speed multiplier
     * @param verticalSpeed The vertical speed multiplier
     */
    private void applyRegularMode(RotationAngles targetAngles, float horizontalSpeed, float verticalSpeed) {
        RotationAngles currentAngles = getCurrentRotation();
        
        // Calculate angular differences
        float yawDiff = RotationAngles.angleDifference(currentAngles.getYaw(), targetAngles.getYaw());
        float pitchDiff = RotationAngles.angleDifference(currentAngles.getPitch(), targetAngles.getPitch());
        
        // Check convergence - stop if we're close enough (Requirement 3.6)
        if (Math.abs(yawDiff) < CONVERGENCE_EPSILON && Math.abs(pitchDiff) < CONVERGENCE_EPSILON) {
            rotationProgress = 0.0f;
            lastTargetAngles = null;
            return; // Already at target, no rotation needed
        }
        
        // IMPROVEMENT: Reset progress if target changed significantly
        if (lastTargetAngles == null || 
            Math.abs(RotationAngles.angleDifference(lastTargetAngles.getYaw(), targetAngles.getYaw())) > 10.0f ||
            Math.abs(RotationAngles.angleDifference(lastTargetAngles.getPitch(), targetAngles.getPitch())) > 10.0f) {
            rotationProgress = 0.0f;
        }
        lastTargetAngles = new RotationAngles(targetAngles.getYaw(), targetAngles.getPitch());
        
        // IMPROVEMENT: Calculate total angular distance for adaptive speed
        float totalDistance = (float) Math.sqrt(yawDiff * yawDiff + pitchDiff * pitchDiff);
        
        // IMPROVEMENT: Adaptive speed based on distance (closer = slower for precision)
        float distanceFactor = Math.min(totalDistance / 90.0f, 1.0f); // Normalize to 0-1
        float adaptiveYawSpeed = horizontalSpeed * distanceFactor * 0.3f; // Reduced for smoothness
        float adaptivePitchSpeed = verticalSpeed * distanceFactor * 0.3f;
        
        // IMPROVEMENT: Apply Bezier curve easing for smooth acceleration/deceleration
        // This creates natural-looking aim that starts slow, speeds up, then slows down
        float easedProgress = easeInOutCubic(Math.min(rotationProgress, 1.0f));
        
        // IMPROVEMENT: Calculate smooth rotation step with easing
        float yawStep = yawDiff * easedProgress * 0.15f; // Smaller steps for smoothness
        float pitchStep = pitchDiff * easedProgress * 0.15f;
        
        // Clamp to speed limits
        yawStep = clamp(yawStep, -adaptiveYawSpeed, adaptiveYawSpeed);
        pitchStep = clamp(pitchStep, -adaptivePitchSpeed, adaptivePitchSpeed);
        
        // Apply rotation with independent speed multipliers (Requirement 3.5)
        float newYaw = currentAngles.getYaw() + yawStep;
        float newPitch = currentAngles.getPitch() + pitchStep;
        
        // Update rotation progress for next frame
        rotationProgress += 0.08f; // Increment progress (slower = smoother)
        if (rotationProgress > 1.0f) {
            rotationProgress = 1.0f;
        }
        
        // Update player camera (Requirement 9.1)
        setPlayerRotation(newYaw, newPitch);
    }

    /**
     * Applies Linear mode rotation: constant speed with smooth easing.
     * IMPROVED: Uses ease-out quadratic for smooth deceleration near target.
     * 
     * Requirements: 3.2, 3.5, 3.6, 9.1, 9.5
     * 
     * @param targetAngles The target rotation angles
     * @param horizontalSpeed The horizontal speed multiplier
     * @param verticalSpeed The vertical speed multiplier
     */
    private void applyLinearMode(RotationAngles targetAngles, float horizontalSpeed, float verticalSpeed) {
        RotationAngles currentAngles = getCurrentRotation();
        
        // Calculate angular differences
        float yawDiff = RotationAngles.angleDifference(currentAngles.getYaw(), targetAngles.getYaw());
        float pitchDiff = RotationAngles.angleDifference(currentAngles.getPitch(), targetAngles.getPitch());
        
        // Check convergence - stop if we're close enough (Requirement 3.6)
        if (Math.abs(yawDiff) < CONVERGENCE_EPSILON && Math.abs(pitchDiff) < CONVERGENCE_EPSILON) {
            return; // Already at target, no rotation needed
        }
        
        // IMPROVEMENT: Calculate distance to target for smooth deceleration
        float totalDistance = (float) Math.sqrt(yawDiff * yawDiff + pitchDiff * pitchDiff);
        float distanceRatio = Math.min(totalDistance / 45.0f, 1.0f); // Normalize
        
        // IMPROVEMENT: Apply ease-out for smooth deceleration near target
        float easedRatio = easeOutQuad(distanceRatio);
        
        // IMPROVEMENT: Reduce speed significantly for smoother movement
        float effectiveYawSpeed = horizontalSpeed * easedRatio * 0.25f;
        float effectivePitchSpeed = verticalSpeed * easedRatio * 0.25f;
        
        // Apply constant speed rotation with independent speed multipliers (Requirement 3.5)
        float newYaw = currentAngles.getYaw() + clamp(yawDiff, -effectiveYawSpeed, effectiveYawSpeed);
        float newPitch = currentAngles.getPitch() + clamp(pitchDiff, -effectivePitchSpeed, effectivePitchSpeed);
        
        // Update player camera (Requirement 9.1)
        setPlayerRotation(newYaw, newPitch);
    }

    /**
     * Applies Instant mode rotation: immediate snap to target.
     * 
     * Requirements: 3.3, 9.1
     * 
     * @param targetAngles The target rotation angles
     */
    private void applyInstantMode(RotationAngles targetAngles) {
        // Immediately set rotation to target (Requirement 3.3)
        setPlayerRotation(targetAngles.getYaw(), targetAngles.getPitch());
    }

    /**
     * Applies Silent mode rotation: sends rotation packets to server without updating camera.
     * 
     * Requirements: 3.4, 9.2
     * 
     * @param targetAngles The target rotation angles
     */
    private void applySilentMode(RotationAngles targetAngles) {
        // Send rotation packet to server without modifying client camera (Requirement 9.2)
        sendRotationPacket(targetAngles.getYaw(), targetAngles.getPitch());
    }

    /**
     * Gets the current player rotation.
     * 
     * @return The current rotation angles
     */
    public RotationAngles getCurrentRotation() {
        if (client.player == null) {
            return new RotationAngles(0, 0);
        }
        return new RotationAngles(client.player.getYaw(), client.player.getPitch());
    }

    /**
     * Sets the player's camera rotation.
     * Automatically applies normalization and clamping through RotationAngles.
     * 
     * Requirements: 9.1, 9.3, 9.4
     * 
     * @param yaw The yaw angle to set
     * @param pitch The pitch angle to set
     */
    private void setPlayerRotation(float yaw, float pitch) {
        if (client.player == null) {
            return;
        }
        
        // RotationAngles constructor automatically normalizes yaw and clamps pitch
        RotationAngles normalized = new RotationAngles(yaw, pitch);
        
        client.player.setYaw(normalized.getYaw());
        client.player.setPitch(normalized.getPitch());
    }

    /**
     * Sends a rotation packet to the server without updating the client camera.
     * Used for Silent mode aiming.
     * 
     * Requirements: 9.2, 9.3, 9.4
     * 
     * @param yaw The yaw angle to send
     * @param pitch The pitch angle to send
     */
    private void sendRotationPacket(float yaw, float pitch) {
        if (client.player == null || client.getNetworkHandler() == null) {
            return;
        }
        
        // RotationAngles constructor automatically normalizes yaw and clamps pitch
        RotationAngles normalized = new RotationAngles(yaw, pitch);
        
        // Get current player position
        double x = client.player.getX();
        double y = client.player.getY();
        double z = client.player.getZ();
        boolean onGround = client.player.isOnGround();
        
        // Send packet with rotation but keep position the same
        // This updates server-side rotation without affecting client camera
        PlayerMoveC2SPacket packet = new PlayerMoveC2SPacket.Full(
            x, y, z,
            normalized.getYaw(),
            normalized.getPitch(),
            onGround,
            false // horizontalCollision
        );
        
        client.getNetworkHandler().sendPacket(packet);
    }

    /**
     * Clamps a value between min and max.
     * 
     * @param value The value to clamp
     * @param min The minimum value
     * @param max The maximum value
     * @return The clamped value
     */
    private float clamp(float value, float min, float max) {
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }
}
