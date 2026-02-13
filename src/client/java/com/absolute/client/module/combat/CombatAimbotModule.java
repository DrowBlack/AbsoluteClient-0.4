package com.absolute.client.module.combat;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RotationAngles;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Combat Aimbot Module - Automatically aims at nearby entities during combat.
 * 
 * This module provides sophisticated PvP assistance with multiple targeting modes,
 * customizable aim behavior, and intelligent target selection. It integrates all
 * aimbot components into a cohesive system that operates on a tick-based update cycle.
 * 
 * Architecture:
 * - TargetDetector: Scans for valid entities within range and FOV
 * - TargetSelector: Chooses the best target based on priority mode
 * - AimCalculator: Computes target angles with prediction and smoothness
 * - RotationApplier: Applies rotations to camera or sends packets
 * - VisualRenderer: Renders FOV circle and target indicators
 * 
 * Requirements: 1.1-1.9, 2.1-2.6, 3.1-3.6, 4.1-4.5, 5.1-5.6, 6.1-6.4, 7.1-7.8, 8.1-8.4, 9.1-9.5, 10.1-10.5
 */
public class CombatAimbotModule extends Module {
    
    // ========== Components ==========
    private final TargetDetector targetDetector;
    private final TargetSelector targetSelector;
    private final AimCalculator aimCalculator;
    private final RotationApplier rotationApplier;
    private final VisualRenderer visualRenderer;
    
    // ========== State ==========
    private Entity currentTarget;
    
    // ========== Performance Optimization - Cached Values (Requirement 10.1) ==========
    // These are reused to avoid allocations in the hot path
    private RotationAngles cachedCurrentRotation;
    private RotationAngles cachedTargetAngles;
    private Vec3d cachedPlayerEyePos;
    private long lastCacheUpdate = 0;
    private static final long CACHE_VALIDITY_MS = 50; // Cache valid for 50ms (1 tick)
    
    // ========== Mode Settings ==========
    private final ModeSetting aimMode;
    private final ModeSetting targetMode;
    private final ModeSetting priorityMode;
    private final ModeSetting entityFilter;
    private final ModeSetting multipointMode;
    
    // ========== Range and FOV Settings ==========
    private final NumberSetting minRange;
    private final NumberSetting maxRange;
    private final NumberSetting fovAngle;
    
    // ========== Speed Settings ==========
    private final NumberSetting horizontalSpeed;
    private final NumberSetting verticalSpeed;
    private final NumberSetting smoothness; // YENİ: Smoothness ayarı
    
    // ========== Feature Toggles ==========
    private final BooleanSetting prediction;
    private final BooleanSetting requireWeapon;
    private final BooleanSetting requireVisible;
    private final BooleanSetting ignoreTeammates;
    private final BooleanSetting visualFeedback;
    
    /**
     * Constructs the Combat Aimbot module with all settings and components.
     * 
     * Requirements: 7.1, 7.2
     */
    public CombatAimbotModule() {
        super("Aimbot", "Automatically aims at nearby entities", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN);
        
        // Initialize components
        this.targetDetector = new TargetDetector();
        this.targetSelector = new TargetSelector();
        this.aimCalculator = new AimCalculator(mc);
        this.rotationApplier = new RotationApplier(mc);
        this.visualRenderer = new VisualRenderer(mc);
        
        // Initialize state
        this.currentTarget = null;
        
        // Initialize cached values for performance (Requirement 10.1)
        this.cachedCurrentRotation = new RotationAngles(0, 0);
        this.cachedTargetAngles = new RotationAngles(0, 0);
        this.cachedPlayerEyePos = Vec3d.ZERO;
        
        // ========== Mode Settings (Requirement 7.7) ==========
        // SAFE ANTI-CHEAT DEFAULTS - Ban yedirtmeyen ayarlar
        this.aimMode = new ModeSetting("Aim Mode", "Regular", 
            "Regular", "Linear", "Instant", "Silent");
        
        this.targetMode = new ModeSetting("Target Mode", "Single Target",
            "Single Target", "Switch Target");
        
        this.priorityMode = new ModeSetting("Priority Mode", "Distance",
            "Distance", "Health", "FOV", "Last Damaged");
        
        this.entityFilter = new ModeSetting("Entity Filter", "Players Only",
            "Players Only", "Mobs Only", "Both");
        
        this.multipointMode = new ModeSetting("Multipoint Mode", "Center",
            "Center", "Closest", "Mixed");
        
        // ========== Range and FOV Settings (Requirement 7.6) ==========
        // IMPROVED: Geniş FOV (arkadaki düşmanları da görmek için)
        this.minRange = new NumberSetting("Min Range", 0.0, 0.0, 10.0, 0.1);
        this.maxRange = new NumberSetting("Max Range", 4.5, 1.0, 100.0, 0.1);
        this.fovAngle = new NumberSetting("FOV Angle", 180.0, 1.0, 180.0, 1.0);
        
        // ========== Speed Settings (Requirement 7.6) ==========
        // PROFESSIONAL SETTINGS: Optimized for fast and smooth aim
        // High speed limits allow fast 180° turns
        this.horizontalSpeed = new NumberSetting("Horizontal Speed", 30.0, 0.1, 50.0, 0.1);
        this.verticalSpeed = new NumberSetting("Vertical Speed", 30.0, 0.1, 50.0, 0.1);
        
        // SMOOTHNESS: Controls aim smoothness (INVERTED SCALE)
        // 0.05 = Maximum smoothness (slow, very smooth curves)
        // 0.5 = Balanced (fast AND smooth) ← RECOMMENDED
        // 1.0 = Minimum smoothness (instant, aggressive)
        // Default 0.5 provides best balance: fast response with smooth movement
        this.smoothness = new NumberSetting("Smoothness", 0.5, 0.05, 1.0, 0.05);
        
        // ========== Feature Toggles (Requirement 7.8) ==========
        this.prediction = new BooleanSetting("Prediction", false);
        this.requireWeapon = new BooleanSetting("Require Weapon", true);
        this.requireVisible = new BooleanSetting("Require Visible", true);
        this.ignoreTeammates = new BooleanSetting("Ignore Teammates", true);
        this.visualFeedback = new BooleanSetting("Visual Feedback", false);
        
        // Register all settings (Requirement 7.2)
        addSetting(aimMode);
        addSetting(targetMode);
        addSetting(priorityMode);
        addSetting(entityFilter);
        addSetting(multipointMode);
        addSetting(minRange);
        addSetting(maxRange);
        addSetting(fovAngle);
        addSetting(horizontalSpeed);
        addSetting(verticalSpeed);
        addSetting(smoothness); // YENİ: Smoothness setting'i ekle
        addSetting(prediction);
        addSetting(requireWeapon);
        addSetting(requireVisible);
        addSetting(ignoreTeammates);
        addSetting(visualFeedback);
    }
    
    /**
     * Called when the module is enabled.
     * Starts aiming and clears any previous state.
     * 
     * Requirements: 7.3
     */
    @Override
    public void onEnable() {
        // Clear any previous target
        currentTarget = null;
        
        // Clear damage history in target selector
        targetSelector.clearAllDamageHistory();
        
        // Reset cache
        lastCacheUpdate = 0;
    }
    
    /**
     * Called when the module is disabled.
     * Stops all aiming behavior and clears locked targets.
     * 
     * Requirements: 7.4
     */
    @Override
    public void onDisable() {
        // Clear current target
        currentTarget = null;
        
        // Clear damage history
        targetSelector.clearAllDamageHistory();
    }
    
    /**
     * Called every game tick to update target selection.
     * 
     * Requirements: 7.5, 1.1, 1.2, 10.2
     */
    @Override
    public void onTick() {
        try {
            updateTargetSelection();
        } catch (Exception e) {
            // Log error and continue operation (Requirement 10.3)
            System.err.println("[CombatAimbot] Error in onTick: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Called every render frame to update aim and draw visual feedback.
     * Handles aim calculation and rotation application for smooth movement.
     * 
     * Requirements: 8.4, Smoothness
     */
    @Override
    public void onRender3D(MatrixStack matrices) {
        // Update Aim (Per Frame)
        try {
            updateAim();
        } catch (Exception e) {
            System.err.println("[CombatAimbot] Error in updateAim (Render): " + e.getMessage());
        }

        // Only render if visual feedback is enabled (Requirement 8.3)
        if (!visualFeedback.getValue()) {
            return;
        }
        
        try {
            // Render FOV detection cone (Requirement 8.1)
            visualRenderer.renderFOVCircle(matrices, fovAngle.getValue(), maxRange.getValue());
            
            // Render target indicator if a target is selected (Requirement 8.2)
            if (currentTarget != null) {
                visualRenderer.renderTargetIndicator(matrices, currentTarget);
            }
        } catch (Exception e) {
            // Log error and continue operation
            System.err.println("[CombatAimbot] Error in onRender3D: " + e.getMessage());
        }
    }
    
    /**
     * Orchestrates the target selection pipeline (Heavy logic).
     * Coordinates detection and selection.
     * 
     * Requirements: 1.1, 1.2
     */
    private void updateTargetSelection() {
        // Validate preconditions
        if (mc.player == null || mc.world == null) {
            currentTarget = null;
            return;
        }
        
        // Performance optimization: Update cache at the start of each tick (Requirement 10.1)
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastCacheUpdate > CACHE_VALIDITY_MS) {
            updateCache();
            lastCacheUpdate = currentTime;
        }
        
        // Validate configuration (Requirement 10.5)
        validateConfiguration();
        
        // ========== Phase 1: Target Detection (Requirement 1.1) ==========
        List<Entity> validTargets;
        try {
            validTargets = targetDetector.detectTargets(
                minRange.getValue(),
                maxRange.getValue(),
                fovAngle.getValue(),
                getEntityFilterEnum(),
                requireVisible.getValue(),
                requireWeapon.getValue(),
                ignoreTeammates.getValue()
            );
        } catch (Exception e) {
            // Log error and skip this tick (Requirement 10.3)
            System.err.println("[CombatAimbot] Error in target detection: " + e.getMessage());
            return;
        }
        
        // If no valid targets, clear current target and skip (Requirement 10.2)
        if (validTargets.isEmpty()) {
            currentTarget = null;
            return;
        }
        
        // ========== Phase 2: Target Selection (Requirement 1.2) ==========
        try {
            currentTarget = targetSelector.selectTarget(
                validTargets,
                getPriorityModeEnum(),
                getTargetModeEnum(),
                currentTarget
            );
        } catch (Exception e) {
            // Log error and skip this tick (Requirement 10.3)
            System.err.println("[CombatAimbot] Error in target selection: " + e.getMessage());
            return;
        }
    }

    /**
     * Orchestrates the aim calculation and application (Light logic, Per Frame).
     * 
     * Requirements: 10.2, Smoothness
     */
    private void updateAim() {
        // Validate preconditions
        if (mc.player == null || mc.world == null || currentTarget == null) {
            return;
        }

        // Check if target is still valid/alive
        if (!currentTarget.isAlive()) {
             currentTarget = null;
             return;
        }
        
        // ========== Phase 3: Aim Calculation ==========
        try {
            // Calculate aim point on target hitbox
            Vec3d aimPoint = aimCalculator.getAimPoint(currentTarget, getMultipointModeEnum());
            
            // Apply velocity prediction if enabled
            if (prediction.getValue()) {
                aimPoint = aimCalculator.predictPosition(currentTarget, aimPoint);
            }
            
            // Convert 3D position to rotation angles
            RotationAngles targetAngles = aimCalculator.positionToAngles(aimPoint);
            
            // Direct set target angles for caching
            cachedTargetAngles.setYaw(targetAngles.getYaw());
            cachedTargetAngles.setPitch(targetAngles.getPitch());
        } catch (Exception e) {
            // Log error and skip rotation update (Requirement 10.4)
            System.err.println("[CombatAimbot] Error in aim calculation: " + e.getMessage());
            return;
        }
        
        // ========== Phase 4: Rotation Application ==========
        try {
            // Adjust speed based on frame time if needed, but horizontalSpeed is likely in degrees/tick
            // For per-frame smoothness, we might want to scale speed by delta time? 
            // Standard Aimbot usually defines speed as degrees per tick.
            // If running at 60fps (3 frames per tick), we should apply 1/3rd speed per frame?
            // Or just rely on the 'smoothness' factor.
            
            rotationApplier.applyRotation(
                cachedTargetAngles,
                getAimModeEnum(),
                horizontalSpeed.getValue().floatValue(), // Speed is effectively "per update" now
                verticalSpeed.getValue().floatValue(),
                smoothness.getValue().floatValue() 
            );
        } catch (Exception e) {
            // Log error and continue operation
            System.err.println("[CombatAimbot] Error in rotation application: " + e.getMessage());
        }
    }
    
    /**
     * Updates cached values for performance optimization.
     * Caches frequently accessed values to avoid repeated calculations.
     * 
     * Requirements: 10.1
     */
    private void updateCache() {
        if (mc.player == null) {
            return;
        }
        
        // Cache current rotation
        cachedCurrentRotation.setYaw(mc.player.getYaw());
        cachedCurrentRotation.setPitch(mc.player.getPitch());
        
        // Cache player eye position
        cachedPlayerEyePos = mc.player.getEyePos();
    }
    
    /**
     * Validates and corrects configuration values to ensure they are within acceptable ranges.
     * 
     * Requirements: 10.5
     */
    private void validateConfiguration() {
        // Ensure min range is less than max range
        if (minRange.getValue() >= maxRange.getValue()) {
            // Swap values if necessary
            double temp = minRange.getValue();
            minRange.setValue(maxRange.getValue());
            maxRange.setValue(temp);
        }
        
        // Clamp FOV angle to valid range (1-180)
        if (fovAngle.getValue() < 1.0) {
            fovAngle.setValue(1.0);
        } else if (fovAngle.getValue() > 180.0) {
            fovAngle.setValue(180.0);
        }
        
        // Ensure speed values are positive
        if (horizontalSpeed.getValue() <= 0) {
            horizontalSpeed.setValue(0.1);
        }
        if (verticalSpeed.getValue() <= 0) {
            verticalSpeed.setValue(0.1);
        }
    }
    
    // ========== Helper Methods for Enum Conversion ==========
    
    /**
     * Converts the aim mode setting to the AimMode enum.
     */
    private AimMode getAimModeEnum() {
        switch (aimMode.getValue()) {
            case "Regular": return AimMode.REGULAR;
            case "Linear": return AimMode.LINEAR;
            case "Instant": return AimMode.INSTANT;
            case "Silent": return AimMode.SILENT;
            default: return AimMode.REGULAR;
        }
    }
    
    /**
     * Converts the target mode setting to the TargetMode enum.
     */
    private TargetMode getTargetModeEnum() {
        switch (targetMode.getValue()) {
            case "Single Target": return TargetMode.SINGLE_TARGET;
            case "Switch Target": return TargetMode.SWITCH_TARGET;
            default: return TargetMode.SINGLE_TARGET;
        }
    }
    
    /**
     * Converts the priority mode setting to the PriorityMode enum.
     */
    private PriorityMode getPriorityModeEnum() {
        switch (priorityMode.getValue()) {
            case "Distance": return PriorityMode.DISTANCE;
            case "Health": return PriorityMode.HEALTH;
            case "FOV": return PriorityMode.FOV;
            case "Last Damaged": return PriorityMode.LAST_DAMAGED;
            default: return PriorityMode.DISTANCE;
        }
    }
    
    /**
     * Converts the entity filter setting to the EntityFilter enum.
     */
    private EntityFilter getEntityFilterEnum() {
        switch (entityFilter.getValue()) {
            case "Players Only": return EntityFilter.PLAYERS_ONLY;
            case "Mobs Only": return EntityFilter.MOBS_ONLY;
            case "Both": return EntityFilter.BOTH;
            default: return EntityFilter.PLAYERS_ONLY;
        }
    }
    
    /**
     * Converts the multipoint mode setting to the MultipointMode enum.
     */
    private MultipointMode getMultipointModeEnum() {
        switch (multipointMode.getValue()) {
            case "Center": return MultipointMode.CENTER;
            case "Closest": return MultipointMode.CLOSEST;
            case "Mixed": return MultipointMode.MIXED;
            default: return MultipointMode.CENTER;
        }
    }
    
    // ========== Public API ==========
    
    /**
     * Gets the current target entity.
     * 
     * @return The current target, or null if no target is selected
     */
    public Entity getCurrentTarget() {
        return currentTarget;
    }
    
    /**
     * Sets the current target entity.
     * Used for manual target override or testing.
     * 
     * @param target The target to set
     */
    public void setCurrentTarget(Entity target) {
        this.currentTarget = target;
    }
    
    /**
     * Clears the current target.
     */
    public void clearTarget() {
        this.currentTarget = null;
    }
    
    /**
     * Records that the player damaged an entity.
     * This is used by the Last Damaged priority mode.
     * Should be called from a damage event handler.
     * 
     * @param entity The entity that was damaged
     */
    public void recordDamage(Entity entity) {
        targetSelector.recordDamage(entity);
    }
}
