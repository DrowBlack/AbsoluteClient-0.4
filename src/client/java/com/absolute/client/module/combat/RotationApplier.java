package com.absolute.client.module.combat;

import com.absolute.client.util.RotationAngles;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

/**
 * Applies calculated rotations to the player camera or network packets.
 * Handles different aim modes: Regular, Linear, Instant, and Silent.
 * 
 * COMPLETELY REWRITTEN based on research of professional aimbot implementations.
 * 
 * Key improvements:
 * - Multi-stage adaptive speed algorithm (close = precise, far = fast)
 * - Exponential decay smoothing (eliminates camera shake)
 * - Smart 180° handling (fast snap with smooth deceleration)
 * - Natural acceleration curves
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
    
    // Track rotation state for smooth transitions
    private float rotationProgress = 0.0f;
    private RotationAngles lastTargetAngles = null;

    public RotationApplier(MinecraftClient client) {
        this.client = client;
    }

    /**
     * Applies rotation to the player based on the aim mode.
     * 
     * @param targetAngles The target rotation angles to aim at
     * @param mode The aim mode to use
     * @param horizontalSpeed The horizontal rotation speed multiplier
     * @param verticalSpeed The vertical rotation speed multiplier
     * @param smoothness The smoothness factor (0.05-1.0)
     */
    public void applyRotation(
            RotationAngles targetAngles,
            AimMode mode,
            float horizontalSpeed,
            float verticalSpeed,
            float smoothness
    ) {
        if (targetAngles == null || client.player == null) {
            return;
        }

        switch (mode) {
            case REGULAR:
                applyRegularMode(targetAngles, horizontalSpeed, verticalSpeed, smoothness);
                break;
            case LINEAR:
                applyLinearMode(targetAngles, horizontalSpeed, verticalSpeed, smoothness);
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
     * Applies Regular mode rotation: professional-grade adaptive smooth aiming.
     * 
     * COMPLETELY REWRITTEN based on research of professional aimbot implementations.
     * Uses multi-stage adaptive algorithm for ultra-smooth, fast, and natural-looking aim:
     * 
     * 1. Distance-based speed scaling (close = precise, far = fast)
     * 2. Exponential decay smoothing (no camera shake)
     * 3. Acceleration curves for natural movement
     * 4. Smart convergence detection
     * 
     * This algorithm handles all scenarios smoothly:
     * - Close targets: Precise, controlled aim
     * - Medium targets: Balanced speed and accuracy
     * - Far/back targets (180°): Fast snap with smooth deceleration
     * 
     * Requirements: 3.1, 3.5, 3.6, 9.1, 9.5
     * 
     * @param targetAngles The target rotation angles
     * @param horizontalSpeed The horizontal speed multiplier
     * @param verticalSpeed The vertical speed multiplier
     * @param baseSmoothness The base smoothness factor from settings (0.05-1.0)
     */
    private void applyRegularMode(RotationAngles targetAngles, float horizontalSpeed, float verticalSpeed, float baseSmoothness) {
        RotationAngles currentAngles = getCurrentRotation();
        
        // Calculate angular differences (properly wrapped for 180° turns)
        float yawDiff = RotationAngles.angleDifference(currentAngles.getYaw(), targetAngles.getYaw());
        float pitchDiff = RotationAngles.angleDifference(currentAngles.getPitch(), targetAngles.getPitch());
        
        // Check convergence - stop if we're close enough (Requirement 3.6)
        if (Math.abs(yawDiff) < CONVERGENCE_EPSILON && Math.abs(pitchDiff) < CONVERGENCE_EPSILON) {
            rotationProgress = 0.0f;
            lastTargetAngles = null;
            return; // Already at target, no rotation needed
        }
        
        // Reset progress if target changed significantly (new target detected)
        if (lastTargetAngles == null || 
            Math.abs(RotationAngles.angleDifference(lastTargetAngles.getYaw(), targetAngles.getYaw())) > 15.0f ||
            Math.abs(RotationAngles.angleDifference(lastTargetAngles.getPitch(), targetAngles.getPitch())) > 15.0f) {
            rotationProgress = 0.0f;
        }
        lastTargetAngles = new RotationAngles(targetAngles.getYaw(), targetAngles.getPitch());
        
        // === STAGE 1: Distance Analysis ===
        // Calculate total angular distance to target
        float totalDistance = (float) Math.sqrt(yawDiff * yawDiff + pitchDiff * pitchDiff);
        
        // === STAGE 2: Adaptive Speed Calculation ===
        // IMPROVED: Çok daha agresif hız multiplier'ları
        // Hem hızlı hem smooth olması için yüksek base değerler
        float distanceMultiplier;
        
        if (totalDistance < 10.0f) {
            // CLOSE RANGE (0-10°): Hassas tracking ama yine de hızlı
            // Linear ramp from 0.8x to 1.2x
            distanceMultiplier = 0.8f + (totalDistance / 10.0f) * 0.4f; // 0.8 -> 1.2
            
        } else if (totalDistance < 30.0f) {
            // MEDIUM RANGE (10-30°): Hızlı ve responsive
            // Linear ramp from 1.2x to 2.0x
            distanceMultiplier = 1.2f + ((totalDistance - 10.0f) / 20.0f) * 0.8f; // 1.2 -> 2.0
            
        } else if (totalDistance < 60.0f) {
            // FAR RANGE (30-60°): Çok hızlı flick
            // Linear ramp from 2.0x to 3.0x
            distanceMultiplier = 2.0f + ((totalDistance - 30.0f) / 30.0f) * 1.0f; // 2.0 -> 3.0
            
        } else {
            // EXTREME RANGE (60°+): Ultra hızlı 180° snap
            // Capped at 4.0x for maximum speed
            distanceMultiplier = 3.0f + Math.min((totalDistance - 60.0f) / 60.0f, 1.0f); // 3.0 -> 4.0
        }
        
        // === STAGE 3: Smoothness Calculation ===
        // IMPROVED: Smoothness artık gerçekten smoothness kontrolü yapıyor
        // Düşük smoothness = daha smooth (daha fazla interpolation step)
        // Yüksek smoothness = daha az smooth (daha az interpolation step)
        // Ama hız distance multiplier'dan geliyor, smoothness sadece curve'ü kontrol ediyor
        
        // Smoothness'i ters çevir: 0.05 -> 0.95, 1.0 -> 0.05
        // Böylece düşük değer = smooth, yüksek değer = aggressive
        float smoothnessFactor = 1.05f - baseSmoothness; // 0.05 -> 1.0, 1.0 -> 0.05
        
        // Combine with distance multiplier
        float effectiveSmoothness = distanceMultiplier * smoothnessFactor;
        
        // Clamp to reasonable range (0.1 - 3.0)
        // Yüksek değerler çok hızlı snap için
        effectiveSmoothness = clamp(effectiveSmoothness, 0.1f, 3.0f);
        
        // === STAGE 4: Exponential Decay Smoothing ===
        // This is the key to smooth, shake-free aiming
        // Each tick, we move a percentage of the remaining distance
        // This creates natural deceleration as we approach the target
        float yawStep = yawDiff * effectiveSmoothness;
        float pitchStep = pitchDiff * effectiveSmoothness;
        
        // === STAGE 5: Speed Limiting ===
        // Apply user-configured speed limits
        // This prevents impossibly fast rotations that look robotic
        yawStep = clamp(yawStep, -horizontalSpeed, horizontalSpeed);
        pitchStep = clamp(pitchStep, -verticalSpeed, verticalSpeed);
        
        // === STAGE 6: Apply Rotation ===
        float newYaw = currentAngles.getYaw() + yawStep;
        float newPitch = currentAngles.getPitch() + pitchStep;
        
        // Update player camera (Requirement 9.1)
        setPlayerRotation(newYaw, newPitch);
    }

    /**
     * Applies Linear mode rotation: smooth constant speed.
     * Uses exponential smoothing for smooth constant speed movement.
     * 
     * Requirements: 3.2, 3.5, 3.6, 9.1, 9.5
     * 
     * @param targetAngles The target rotation angles
     * @param horizontalSpeed The horizontal speed multiplier
     * @param verticalSpeed The vertical speed multiplier
     * @param smoothness The smoothness factor from settings
     */
    private void applyLinearMode(RotationAngles targetAngles, float horizontalSpeed, float verticalSpeed, float smoothness) {
        RotationAngles currentAngles = getCurrentRotation();
        
        // Calculate angular differences
        float yawDiff = RotationAngles.angleDifference(currentAngles.getYaw(), targetAngles.getYaw());
        float pitchDiff = RotationAngles.angleDifference(currentAngles.getPitch(), targetAngles.getPitch());
        
        // Check convergence - stop if we're close enough (Requirement 3.6)
        if (Math.abs(yawDiff) < CONVERGENCE_EPSILON && Math.abs(pitchDiff) < CONVERGENCE_EPSILON) {
            return; // Already at target, no rotation needed
        }
        
        // Smooth exponential interpolation with user-defined smoothness
        float yawStep = yawDiff * smoothness;
        float pitchStep = pitchDiff * smoothness;
        
        // Apply speed limits
        yawStep = clamp(yawStep, -horizontalSpeed, horizontalSpeed);
        pitchStep = clamp(pitchStep, -verticalSpeed, verticalSpeed);
        
        // Apply rotation
        float newYaw = currentAngles.getYaw() + yawStep;
        float newPitch = currentAngles.getPitch() + pitchStep;
        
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
        
        // Update local player head/body rotation for F5 visualization (Client-side visual only)
        // This makes the character look at the target in F5 without moving the actual camera
        if (client.player != null) {
            client.player.setHeadYaw(targetAngles.getYaw());
            client.player.setBodyYaw(targetAngles.getYaw());
        }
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
