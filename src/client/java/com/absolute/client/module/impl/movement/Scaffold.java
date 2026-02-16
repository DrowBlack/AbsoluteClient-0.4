package com.absolute.client.module.impl.movement;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

/**
 * Scaffold Module - Automatically places blocks beneath the player
 * 
 * Features modern anti-cheat bypass techniques:
 * - Smooth rotation with configurable speed
 * - Raytrace validation for line of sight
 * - Randomized timing to avoid pattern detection
 * - Sprint/Sneak support
 * - Tower mode for vertical building
 * - Smart block selection
 */
public class Scaffold extends Module {
    
    // ========== Rotation Settings ==========
    private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
    
    private final ModeSetting rotationMode = new ModeSetting("Rotation Mode", "Smooth",
        "Instant", "Smooth", "Strict", "Silent");
    
    private final NumberSetting rotationSpeed = new NumberSetting("Rotation Speed", 20.0, 5.0, 180.0, 1.0);
    private final NumberSetting rotationRandomness = new NumberSetting("Rotation Randomness", 1.0, 0.0, 5.0, 0.1);
    
    private final BooleanSetting raytrace = new BooleanSetting("Raytrace", true);
    private final BooleanSetting keepRotation = new BooleanSetting("Keep Rotation", false);
    private final NumberSetting keepRotationTicks = new NumberSetting("Keep Rotation Ticks", 3, 1, 20, 1);
    
    // ========== Placement Settings ==========
    private final ModeSetting placementMode = new ModeSetting("Placement Mode", "Normal",
        "Fast", "Normal", "Legit", "Slow");
    
    private final NumberSetting placeDelay = new NumberSetting("Place Delay", 0, 0, 500, 10);
    private final NumberSetting placeRandomness = new NumberSetting("Place Randomness", 20, 0, 100, 5);
    
    private final BooleanSetting smartDelay = new BooleanSetting("Smart Delay", true);
    private final NumberSetting maxMissedPlacements = new NumberSetting("Max Missed Placements", 3, 1, 10, 1);
    
    private final BooleanSetting swing = new BooleanSetting("Swing", true);
    private final BooleanSetting silentSwitch = new BooleanSetting("Silent Switch", true);
    
    // ========== Movement Settings ==========
    private final BooleanSetting tower = new BooleanSetting("Tower", true);
    private final ModeSetting towerMode = new ModeSetting("Tower Mode", "Vanilla",
        "Vanilla", "Jump", "Motion", "Packet");
    
    private final BooleanSetting jumpScaffold = new BooleanSetting("Jump Scaffold", true);
    private final NumberSetting jumpHeight = new NumberSetting("Jump Height", 1, 1, 3, 1);
    
    private final BooleanSetting sprint = new BooleanSetting("Sprint", false);
    private final BooleanSetting sneak = new BooleanSetting("Sneak", false);
    private final BooleanSetting safeWalk = new BooleanSetting("Safe Walk", true);
    
    // ========== Advanced Settings ==========
    private final BooleanSetting autoBlock = new BooleanSetting("Auto Block", true);
    private final BooleanSetting preferHeldBlock = new BooleanSetting("Prefer Held Block", true);
    private final NumberSetting blockSlot = new NumberSetting("Block Slot", 1, 1, 9, 1);
    
    private final BooleanSetting downwards = new BooleanSetting("Downwards", false);
    private final BooleanSetting expand = new BooleanSetting("Expand", false);
    private final NumberSetting expandLength = new NumberSetting("Expand Length", 1, 1, 6, 1);
    
    // ========== Internal State ==========
    private float targetYaw = 0;
    private float targetPitch = 0;
    private float currentYaw = 0;
    private float currentPitch = 0;
    private float serverYaw = 0;
    private float serverPitch = 0;
    
    private long lastPlaceTime = 0;
    private long lastAttemptTime = 0;
    private int ticksEnabled = 0;
    private int ticksSincePlace = 0;
    private int previousSlot = -1;
    private int missedPlacements = 0;
    
    private BlockPos lastPlacedPos = null;
    private Direction lastPlacedFace = null;
    private boolean hasRotated = false;
    
    private boolean wasOnGround = true;
    private boolean hasJumped = false;
    private double jumpStartY = 0;

    public Scaffold() {
        super("Scaffold", "Automatically places blocks beneath you", Category.MOVEMENT, GLFW.GLFW_KEY_V);
        
        // Add all settings
        addSetting(rotate);
        addSetting(rotationMode);
        addSetting(rotationSpeed);
        addSetting(rotationRandomness);
        addSetting(raytrace);
        addSetting(keepRotation);
        addSetting(keepRotationTicks);
        
        addSetting(placementMode);
        addSetting(placeDelay);
        addSetting(placeRandomness);
        addSetting(swing);
        addSetting(silentSwitch);
        addSetting(smartDelay);
        addSetting(maxMissedPlacements);
        
        addSetting(tower);
        addSetting(towerMode);
        addSetting(jumpScaffold);
        addSetting(jumpHeight);
        addSetting(sprint);
        addSetting(sneak);
        addSetting(safeWalk);
        
        addSetting(autoBlock);
        addSetting(preferHeldBlock);
        addSetting(blockSlot);
        addSetting(downwards);
        addSetting(expand);
        addSetting(expandLength);
    }

    @Override
    public void onEnable() {
        if (mc.player == null) return;
        
        ticksEnabled = 0;
        ticksSincePlace = 0;
        missedPlacements = 0;
        currentYaw = mc.player.getYaw();
        currentPitch = mc.player.getPitch();
        serverYaw = currentYaw;
        serverPitch = currentPitch;
        targetYaw = currentYaw;
        targetPitch = currentPitch;
        lastPlaceTime = 0;
        lastAttemptTime = 0;
        lastPlacedPos = null;
        lastPlacedFace = null;
        hasRotated = false;
        wasOnGround = mc.player.isOnGround();
        hasJumped = false;
        jumpStartY = mc.player.getY();
    }

    @Override
    public void onDisable() {
        if (mc.player == null) return;
        
        // Restore original slot if we switched
        if (previousSlot != -1 && silentSwitch.getValue()) {
            mc.player.getInventory().selectedSlot = previousSlot;
            previousSlot = -1;
        }
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        
        ticksEnabled++;
        ticksSincePlace++;
        
        // Track jump state for jump scaffold
        boolean isOnGround = mc.player.isOnGround();
        if (jumpScaffold.getValue()) {
            // Detect jump start
            if (wasOnGround && !isOnGround && mc.player.getVelocity().y > 0) {
                hasJumped = true;
                jumpStartY = mc.player.getY();
            }
            
            // Reset when landing
            if (!wasOnGround && isOnGround) {
                hasJumped = false;
            }
        }
        wasOnGround = isOnGround;
        
        // Reset rotation if keep rotation is disabled or time expired
        if (!keepRotation.getValue() || ticksSincePlace > keepRotationTicks.getValue().intValue()) {
            if (hasRotated && rotate.getValue() && !rotationMode.getValue().equals("Silent")) {
                // Gradually return to player's current view direction
                currentYaw = mc.player.getYaw();
                currentPitch = mc.player.getPitch();
                hasRotated = false;
            }
        }
        
        // Find block slot
        int blockSlotIndex = findBlockSlot();
        if (blockSlotIndex == -1) {
            return; // No blocks available
        }
        
        // Switch to block slot if needed
        if (silentSwitch.getValue() && mc.player.getInventory().selectedSlot != blockSlotIndex) {
            if (previousSlot == -1) {
                previousSlot = mc.player.getInventory().selectedSlot;
            }
            mc.player.getInventory().selectedSlot = blockSlotIndex;
        }
        
        // Handle tower mode
        if (tower.getValue() && mc.options.jumpKey.isPressed() && !mc.player.isOnGround()) {
            handleTower();
        }
        
        // Handle sprint (sneak is handled by mixin)
        if (sprint.getValue()) {
            mc.player.setSprinting(true);
        }
        
        // Find placement position
        BlockPos targetPos = getTargetPosition();
        if (targetPos == null) return;
        
        // Check if we can place
        if (!canPlace(targetPos)) return;
        
        // Find best face to place on
        PlacementData placementData = findPlacementData(targetPos);
        if (placementData == null) return;
        
        // Calculate rotation to placement position
        Vec3d hitVec = getHitVec(placementData.pos, placementData.face);
        
        // Only rotate if enabled
        if (rotate.getValue()) {
            calculateRotation(hitVec);
            applyRotation();
            
            // Validate raytrace if enabled
            if (raytrace.getValue() && !validateRaytrace(placementData.pos, placementData.face)) {
                return; // Can't see the block, skip placement
            }
        }
        
        // Check placement delay with mode-specific adjustments
        long currentTime = System.currentTimeMillis();
        long baseDelay = placeDelay.getValue().longValue();
        long randomness = placeRandomness.getValue().longValue();
        
        // Jump scaffold: reduce delay significantly when jumping
        if (jumpScaffold.getValue() && hasJumped) {
            baseDelay = Math.max(0, baseDelay - 40);
            randomness = Math.max(0, randomness - 20);
        }
        
        // Apply placement mode modifiers
        String mode = placementMode.getValue();
        boolean isSlowMode = mode.equals("Slow");
        
        switch (mode) {
            case "Fast":
                // Fast mode - minimal delay
                baseDelay = Math.max(0, baseDelay - 30);
                randomness = Math.max(0, randomness - 10);
                break;
                
            case "Normal":
                // Normal mode - use settings as-is
                break;
                
            case "Legit":
                // Legit mode - moderate delay increase
                baseDelay += 40;
                randomness += 20;
                break;
                
            case "Slow":
                // Slow mode - intelligent delay system
                if (smartDelay.getValue()) {
                    // Smart delay: reduce delay if we're missing placements
                    if (missedPlacements > 0) {
                        // Reduce delay based on missed placements
                        long reduction = missedPlacements * 20L;
                        baseDelay = Math.max(30, baseDelay + 60 - reduction);
                        randomness = Math.max(10, randomness + 30 - (missedPlacements * 5L));
                    } else {
                        // Normal slow mode delay
                        baseDelay += 60;
                        randomness += 30;
                    }
                    
                    // Occasional extra delay for human-like behavior (only when not missing)
                    if (missedPlacements == 0 && Math.random() < 0.2) {
                        baseDelay += (long) (Math.random() * 40);
                    }
                } else {
                    // Traditional slow mode
                    baseDelay += 80;
                    randomness += 40;
                    if (Math.random() < 0.3) {
                        baseDelay += (long) (Math.random() * 50);
                    }
                }
                break;
        }
        
        long delay = baseDelay + (long) (Math.random() * randomness);
        
        // Track attempt time for smart delay
        long timeSinceLastAttempt = currentTime - lastAttemptTime;
        
        if (currentTime - lastPlaceTime < delay) {
            // If in slow mode with smart delay, track missed placements
            if (isSlowMode && smartDelay.getValue() && timeSinceLastAttempt > 100) {
                missedPlacements = Math.min(missedPlacements + 1, maxMissedPlacements.getValue().intValue());
                lastAttemptTime = currentTime;
            }
            return;
        }
        
        // Reset missed placements counter on successful placement
        if (isSlowMode && smartDelay.getValue()) {
            missedPlacements = Math.max(0, missedPlacements - 1);
        }
        
        // Place block
        placeBlock(placementData.pos, placementData.face, hitVec);
        lastPlaceTime = currentTime;
        lastPlacedPos = targetPos;
        lastPlacedFace = placementData.face;
        ticksSincePlace = 0;
        hasRotated = true;
    }

    /**
     * Finds the best block slot in hotbar
     * Optimized to prefer held block first, then other blocks
     */
    private int findBlockSlot() {
        if (!autoBlock.getValue()) {
            // Use specified slot
            int slot = blockSlot.getValue().intValue() - 1;
            ItemStack stack = mc.player.getInventory().getStack(slot);
            if (stack.getItem() instanceof BlockItem) {
                return slot;
            }
            return -1;
        }
        
        // Prefer held block if enabled
        if (preferHeldBlock.getValue()) {
            int currentSlot = mc.player.getInventory().selectedSlot;
            ItemStack heldStack = mc.player.getInventory().getStack(currentSlot);
            
            // Check if held item is a valid block
            if (heldStack.getItem() instanceof BlockItem) {
                Block heldBlock = ((BlockItem) heldStack.getItem()).getBlock();
                BlockState heldState = heldBlock.getDefaultState();
                
                // Check if it's a full cube and solid
                if (heldState.isFullCube(mc.world, BlockPos.ORIGIN) && 
                    heldState.isSolidBlock(mc.world, BlockPos.ORIGIN)) {
                    // Use held block if it has items
                    if (!heldStack.isEmpty() && heldStack.getCount() > 0) {
                        return currentSlot;
                    }
                }
            }
        }
        
        // Priority: Find solid, full blocks in hotbar
        int bestSlot = -1;
        int bestPriority = -1;
        
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() instanceof BlockItem) {
                Block block = ((BlockItem) stack.getItem()).getBlock();
                BlockState state = block.getDefaultState();
                
                // Calculate priority
                int priority = 0;
                
                // Must be full cube
                if (!state.isFullCube(mc.world, BlockPos.ORIGIN)) {
                    continue;
                }
                
                // Prefer solid blocks
                if (state.isSolidBlock(mc.world, BlockPos.ORIGIN)) {
                    priority += 10;
                }
                
                // Prefer blocks with more count
                priority += Math.min(stack.getCount() / 16, 4);
                
                // Check block type - prefer common building blocks
                String blockName = block.getTranslationKey().toLowerCase();
                if (blockName.contains("stone") || blockName.contains("dirt") || 
                    blockName.contains("cobblestone") || blockName.contains("netherrack")) {
                    priority += 5;
                }
                
                if (priority > bestPriority) {
                    bestPriority = priority;
                    bestSlot = i;
                }
            }
        }
        
        return bestSlot;
    }

    /**
     * Gets the target position where block should be placed
     * Includes jump scaffold logic
     */
    private BlockPos getTargetPosition() {
        if (mc.player == null) return null;
        
        BlockPos playerPos = mc.player.getBlockPos();
        
        // Jump scaffold - place at higher positions when jumping
        if (jumpScaffold.getValue() && hasJumped) {
            double currentY = mc.player.getY();
            double heightDiff = currentY - jumpStartY;
            int jumpHeightSetting = jumpHeight.getValue().intValue();
            
            // Calculate how many blocks up we should place
            int blocksUp = 0;
            if (heightDiff > 0.5 && heightDiff < 1.2) {
                blocksUp = 1; // First jump level
            } else if (heightDiff >= 1.2 && heightDiff < 2.2 && jumpHeightSetting >= 2) {
                blocksUp = 2; // Second jump level
            } else if (heightDiff >= 2.2 && jumpHeightSetting >= 3) {
                blocksUp = 3; // Third jump level
            }
            
            // Place at the appropriate height
            if (blocksUp > 0) {
                BlockPos jumpPos = playerPos.up(blocksUp - 1);
                // Check if we need to place here
                if (mc.world.getBlockState(jumpPos).isAir()) {
                    return jumpPos;
                }
            }
        }
        
        // Downwards mode - place below current position
        if (downwards.getValue() && mc.player.isSneaking()) {
            return playerPos.down(2);
        }
        
        // Expand mode - place further ahead
        if (expand.getValue()) {
            Vec3d lookVec = mc.player.getRotationVec(1.0f);
            int length = expandLength.getValue().intValue();
            BlockPos expandPos = playerPos.add(
                (int) (lookVec.x * length),
                -1,
                (int) (lookVec.z * length)
            );
            if (mc.world.getBlockState(expandPos).isAir()) {
                return expandPos;
            }
        }
        
        // Normal mode - place below player
        return playerPos.down();
    }

    /**
     * Checks if we can place a block at the position
     */
    private boolean canPlace(BlockPos pos) {
        if (mc.world == null) return false;
        
        // Check if position is air
        BlockState state = mc.world.getBlockState(pos);
        if (!state.isAir() && !state.isReplaceable()) {
            return false;
        }
        
        // Check if we already placed here recently
        if (pos.equals(lastPlacedPos)) {
            return false;
        }
        
        return true;
    }

    /**
     * Finds the best placement data (neighbor block and face)
     * Optimized to prioritize better placement positions
     */
    private PlacementData findPlacementData(BlockPos pos) {
        if (mc.world == null) return null;
        
        // Priority order: DOWN > NORTH/SOUTH/EAST/WEST > UP
        // Placing on bottom is most stable
        Direction[] directions = {
            Direction.DOWN,
            Direction.NORTH, Direction.SOUTH,
            Direction.WEST, Direction.EAST,
            Direction.UP
        };
        
        for (Direction dir : directions) {
            BlockPos neighbor = pos.offset(dir);
            BlockState neighborState = mc.world.getBlockState(neighbor);
            
            // Check if neighbor is solid and suitable for placement
            if (!neighborState.isAir() && neighborState.isFullCube(mc.world, neighbor)) {
                // Additional check: make sure the block is actually solid
                if (neighborState.isSolidBlock(mc.world, neighbor)) {
                    return new PlacementData(neighbor, dir.getOpposite());
                }
            }
        }
        
        return null;
    }

    /**
     * Gets the hit vector on a block face
     */
    private Vec3d getHitVec(BlockPos pos, Direction face) {
        Vec3d center = Vec3d.ofCenter(pos);
        Vec3d offset = new Vec3d(face.getOffsetX() * 0.5, face.getOffsetY() * 0.5, face.getOffsetZ() * 0.5);
        
        // Add small randomness to avoid pattern detection
        double randomX = (Math.random() - 0.5) * 0.3;
        double randomY = (Math.random() - 0.5) * 0.3;
        double randomZ = (Math.random() - 0.5) * 0.3;
        
        return center.add(offset).add(randomX, randomY, randomZ);
    }

    /**
     * Calculates rotation angles to look at a position
     */
    private void calculateRotation(Vec3d target) {
        if (mc.player == null) return;
        
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d diff = target.subtract(eyePos);
        
        double diffX = diff.x;
        double diffY = diff.y;
        double diffZ = diff.z;
        
        double diffXZ = Math.sqrt(diffX * diffX + diffZ * diffZ);
        
        // Calculate target angles
        float yaw = (float) Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0f;
        float pitch = (float) -Math.toDegrees(Math.atan2(diffY, diffXZ));
        
        // Normalize yaw to -180 to 180
        yaw = MathHelper.wrapDegrees(yaw);
        
        // Add randomness for bypass (only if enabled)
        double randomness = rotationRandomness.getValue().doubleValue();
        if (randomness > 0) {
            yaw += (float) ((Math.random() - 0.5) * 2.0 * randomness);
            pitch += (float) ((Math.random() - 0.5) * 2.0 * randomness);
        }
        
        // Clamp pitch to valid range
        pitch = MathHelper.clamp(pitch, -90.0f, 90.0f);
        
        // Normalize yaw again after randomness
        yaw = MathHelper.wrapDegrees(yaw);
        
        targetYaw = yaw;
        targetPitch = pitch;
    }

    /**
     * Applies rotation based on mode
     */
    private void applyRotation() {
        if (mc.player == null) return;
        
        String mode = rotationMode.getValue();
        
        switch (mode) {
            case "Instant":
                // Instant rotation - snap directly to target
                currentYaw = targetYaw;
                currentPitch = targetPitch;
                serverYaw = targetYaw;
                serverPitch = targetPitch;
                
                mc.player.setYaw(currentYaw);
                mc.player.setPitch(currentPitch);
                break;
                
            case "Smooth":
                // Smooth rotation with easing
                float speed = rotationSpeed.getValue().floatValue();
                float smoothFactor = Math.min(speed / 90.0f, 1.0f); // Normalize speed
                
                float yawDiff = MathHelper.wrapDegrees(targetYaw - currentYaw);
                float pitchDiff = targetPitch - currentPitch;
                
                // Apply smooth interpolation
                float yawStep = yawDiff * smoothFactor;
                float pitchStep = pitchDiff * smoothFactor;
                
                // Update current rotation
                currentYaw = MathHelper.wrapDegrees(currentYaw + yawStep);
                currentPitch = MathHelper.clamp(currentPitch + pitchStep, -90.0f, 90.0f);
                
                // Apply to player
                mc.player.setYaw(currentYaw);
                mc.player.setPitch(currentPitch);
                
                // Update server rotation
                serverYaw = currentYaw;
                serverPitch = currentPitch;
                break;
                
            case "Strict":
                // Strict mode - limited rotation per tick
                float strictSpeed = Math.min(rotationSpeed.getValue().floatValue(), 45.0f);
                
                float strictYawDiff = MathHelper.wrapDegrees(targetYaw - currentYaw);
                float strictPitchDiff = targetPitch - currentPitch;
                
                // Limit rotation per tick
                float strictYawStep = MathHelper.clamp(strictYawDiff, -strictSpeed, strictSpeed);
                float strictPitchStep = MathHelper.clamp(strictPitchDiff, -strictSpeed, strictSpeed);
                
                // Update rotation
                currentYaw = MathHelper.wrapDegrees(currentYaw + strictYawStep);
                currentPitch = MathHelper.clamp(currentPitch + strictPitchStep, -90.0f, 90.0f);
                
                // Apply to player
                mc.player.setYaw(currentYaw);
                mc.player.setPitch(currentPitch);
                
                // Update server rotation
                serverYaw = currentYaw;
                serverPitch = currentPitch;
                break;
                
            case "Silent":
                // Silent rotation - only server-side
                float silentSpeed = Math.min(rotationSpeed.getValue().floatValue(), 45.0f);
                
                float silentYawDiff = MathHelper.wrapDegrees(targetYaw - serverYaw);
                float silentPitchDiff = targetPitch - serverPitch;
                
                // Limit rotation per tick
                float silentYawStep = MathHelper.clamp(silentYawDiff, -silentSpeed, silentSpeed);
                float silentPitchStep = MathHelper.clamp(silentPitchDiff, -silentSpeed, silentSpeed);
                
                // Update server rotation only
                serverYaw = MathHelper.wrapDegrees(serverYaw + silentYawStep);
                serverPitch = MathHelper.clamp(serverPitch + silentPitchStep, -90.0f, 90.0f);
                
                // Don't change client rotation - keep player's view
                // Send packet to server with different rotation
                if (mc.player.networkHandler != null) {
                    mc.player.networkHandler.sendPacket(
                        new PlayerMoveC2SPacket.Full(
                            mc.player.getX(), 
                            mc.player.getY(), 
                            mc.player.getZ(), 
                            serverYaw, 
                            serverPitch, 
                            mc.player.isOnGround(),
                            false
                        )
                    );
                }
                break;
        }
    }

    /**
     * Validates if we can see the target position (raytrace check)
     */
    private boolean validateRaytrace(BlockPos pos, Direction face) {
        if (mc.player == null || mc.world == null) return false;
        
        Vec3d eyePos = mc.player.getEyePos();
        Vec3d targetVec = getHitVec(pos, face);
        
        // Perform raytrace
        BlockHitResult result = mc.world.raycast(new net.minecraft.world.RaycastContext(
            eyePos,
            targetVec,
            net.minecraft.world.RaycastContext.ShapeType.OUTLINE,
            net.minecraft.world.RaycastContext.FluidHandling.NONE,
            mc.player
        ));
        
        // Check if we hit the target block
        return result != null && result.getBlockPos().equals(pos);
    }

    /**
     * Places a block at the target position
     */
    private void placeBlock(BlockPos pos, Direction face, Vec3d hitVec) {
        if (mc.player == null || mc.interactionManager == null) return;
        
        // Create hit result
        BlockHitResult hitResult = new BlockHitResult(
            hitVec,
            face,
            pos,
            false
        );
        
        // Place block
        mc.interactionManager.interactBlock(
            mc.player,
            Hand.MAIN_HAND,
            hitResult
        );
        
        // Swing arm if enabled
        if (swing.getValue()) {
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    /**
     * Handles tower mode for vertical building
     */
    private void handleTower() {
        if (mc.player == null) return;
        
        String mode = towerMode.getValue();
        
        switch (mode) {
            case "Vanilla":
                // Simple upward motion
                if (mc.player.getVelocity().y < 0.1) {
                    mc.player.setVelocity(mc.player.getVelocity().x, 0.42, mc.player.getVelocity().z);
                }
                break;
                
            case "Jump":
                // Jump-based tower
                if (mc.player.isOnGround()) {
                    mc.player.jump();
                }
                break;
                
            case "Motion":
                // Constant motion tower
                mc.player.setVelocity(mc.player.getVelocity().x, 0.42, mc.player.getVelocity().z);
                break;
                
            case "Packet":
                // Packet-based tower (bypass mode)
                mc.player.setVelocity(mc.player.getVelocity().x, 0.0, mc.player.getVelocity().z);
                mc.player.setPos(mc.player.getX(), mc.player.getY() + 0.42, mc.player.getZ());
                break;
        }
    }

    /**
     * Helper class to store placement data
     */
    private static class PlacementData {
        public final BlockPos pos;
        public final Direction face;
        
        public PlacementData(BlockPos pos, Direction face) {
            this.pos = pos;
            this.face = face;
        }
    }
    
    /**
     * Public getter for SafeWalk mixin
     */
    public boolean isSafeWalkEnabled() {
        return safeWalk.getValue();
    }
    
    /**
     * Public getter for Sneak mixin
     */
    public boolean isSneakEnabled() {
        return sneak.getValue();
    }
}
