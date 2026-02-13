package com.absolute.client.module.impl.combat;

import com.absolute.client.mixin.PlayerInventoryAccessor;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class Surround extends Module {
    // Mode Settings
    private final ModeSetting mode = new ModeSetting("Mode", "Normal", "Normal", "Full", "Extended");
    private final ModeSetting support = new ModeSetting("Support", "None", "None", "Floor", "Full");
    private final ModeSetting timing = new ModeSetting("Timing", "Normal", "Normal", "Instant", "Sequential");
    
    // Placement Settings
    private final NumberSetting blocksPerTick = new NumberSetting("Blocks/Tick", 4, 1, 12, 1);
    private final NumberSetting delay = new NumberSetting("Delay", 0, 0, 10, 1);
    private final NumberSetting placeRange = new NumberSetting("Place Range", 5.0, 3.0, 6.0, 0.1);
    private final BooleanSetting airPlace = new BooleanSetting("Air Place", false);
    private final BooleanSetting packet = new BooleanSetting("Packet", false);
    
    // Rotation Settings
    private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
    private final BooleanSetting strictDirection = new BooleanSetting("Strict Direction", false);
    private final BooleanSetting rotateBack = new BooleanSetting("Rotate Back", false);
    
    // Position Settings
    private final BooleanSetting center = new BooleanSetting("Center", true);
    private final ModeSetting centerMode = new ModeSetting("Center Mode", "Snap", "Snap", "Motion");
    private final BooleanSetting onlyGround = new BooleanSetting("Only Ground", true);
    
    // Disable Settings
    private final BooleanSetting autoDisable = new BooleanSetting("Auto Disable", true);
    private final BooleanSetting toggleOnMove = new BooleanSetting("Toggle On Move", false);
    private final BooleanSetting toggleOnJump = new BooleanSetting("Toggle On Jump", false);
    private final NumberSetting disableDelay = new NumberSetting("Disable Delay", 10, 1, 50, 1);
    
    // Block Settings
    private final BooleanSetting allowEChest = new BooleanSetting("Allow EChest", false);
    private final BooleanSetting allowAnchor = new BooleanSetting("Allow Anchor", false);
    
    // Anti Settings
    private final BooleanSetting antiScaffold = new BooleanSetting("Anti Scaffold", true);
    private final BooleanSetting antiStep = new BooleanSetting("Anti Step", false);
    private final BooleanSetting antiWeb = new BooleanSetting("Anti Web", false);
    
    // Bypass Settings
    private final BooleanSetting bypassMode = new BooleanSetting("Bypass Mode", false);
    private final NumberSetting bypassDelay = new NumberSetting("Bypass Delay", 2, 1, 10, 1);
    private final BooleanSetting swingHand = new BooleanSetting("Swing Hand", true);
    private final BooleanSetting raytrace = new BooleanSetting("Raytrace", false);
    
    private boolean centered = false;
    private int tickCounter = 0;
    private int delayCounter = 0;
    private BlockPos startPos = null;
    private float prevYaw = 0;
    private float prevPitch = 0;
    private boolean shouldRotateBack = false;

    public Surround() {
        super("Surround", "Surrounds you with obsidian", Category.COMBAT, GLFW.GLFW_KEY_UNKNOWN);
        // Mode
        addSetting(mode);
        addSetting(support);
        addSetting(timing);
        
        // Placement
        addSetting(blocksPerTick);
        addSetting(delay);
        addSetting(placeRange);
        addSetting(airPlace);
        addSetting(packet);
        
        // Rotation
        addSetting(rotate);
        addSetting(strictDirection);
        addSetting(rotateBack);
        
        // Position
        addSetting(center);
        addSetting(centerMode);
        addSetting(onlyGround);
        
        // Disable
        addSetting(autoDisable);
        addSetting(toggleOnMove);
        addSetting(toggleOnJump);
        addSetting(disableDelay);
        
        // Block
        addSetting(allowEChest);
        addSetting(allowAnchor);
        
        // Anti
        addSetting(antiScaffold);
        addSetting(antiStep);
        addSetting(antiWeb);
        
        // Bypass
        addSetting(bypassMode);
        addSetting(bypassDelay);
        addSetting(swingHand);
        addSetting(raytrace);
    }

    @Override
    public void onEnable() {
        if (mc.player == null)
            return;
        
        centered = false;
        tickCounter = 0;
        startPos = mc.player.getBlockPos();
        shouldRotateBack = false;
        
        if (rotate.getValue()) {
            prevYaw = mc.player.getYaw();
            prevPitch = mc.player.getPitch();
        }
        
        if (center.getValue()) {
            centerPlayer();
        }
        
        // Instant mode - place all blocks immediately
        if (timing.getValue().equals("Instant")) {
            placeInstant();
        }
    }
    
    @Override
    public void onDisable() {
        if (shouldRotateBack && rotateBack.getValue() && mc.player != null) {
            mc.player.setYaw(prevYaw);
            mc.player.setPitch(prevPitch);
        }
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null)
            return;

        // Rotate back if needed
        if (shouldRotateBack && rotateBack.getValue()) {
            mc.player.setYaw(prevYaw);
            mc.player.setPitch(prevPitch);
            shouldRotateBack = false;
        }

        // Skip if instant mode (already placed on enable)
        if (timing.getValue().equals("Instant")) {
            if (autoDisable.getValue()) {
                toggle();
            }
            return;
        }

        // Bypass mode delay
        if (bypassMode.getValue()) {
            delayCounter++;
            if (delayCounter < bypassDelay.getValue()) {
                return;
            }
            delayCounter = 0;
        } else if (delay.getValue() > 0) {
            delayCounter++;
            if (delayCounter < delay.getValue()) {
                return;
            }
            delayCounter = 0;
        }

        // Check if player moved
        if (toggleOnMove.getValue() && startPos != null) {
            BlockPos currentPos = mc.player.getBlockPos();
            if (!currentPos.equals(startPos)) {
                toggle();
                return;
            }
        }

        // Check if player jumped
        if (toggleOnJump.getValue() && mc.player.getVelocity().y > 0.1) {
            toggle();
            return;
        }

        if (onlyGround.getValue() && !mc.player.isOnGround()) {
            return;
        }

        int obbySlot = findBlock();
        if (obbySlot == -1) {
            if (autoDisable.getValue()) {
                toggle();
            }
            return;
        }

        List<BlockPos> positions = getSurroundPositions();
        int placed = 0;

        if (timing.getValue().equals("Sequential")) {
            // Place one block at a time
            for (BlockPos pos : positions) {
                if (canPlace(pos)) {
                    placeBlock(pos, obbySlot);
                    placed++;
                    break; // Only place one
                }
            }
        } else {
            // Normal mode - place multiple blocks per tick
            for (BlockPos pos : positions) {
                if (placed >= blocksPerTick.getValue().intValue())
                    break;

                if (canPlace(pos)) {
                    placeBlock(pos, obbySlot);
                    placed++;
                }
            }
        }

        if (autoDisable.getValue() && placed == 0 && tickCounter++ > disableDelay.getValue()) {
            toggle();
        }
    }
    
    private void placeInstant() {
        if (mc.player == null || mc.world == null)
            return;

        int obbySlot = findBlock();
        if (obbySlot == -1)
            return;

        List<BlockPos> positions = getSurroundPositions();
        
        for (BlockPos pos : positions) {
            if (canPlace(pos)) {
                placeBlock(pos, obbySlot);
            }
        }
    }

    private void centerPlayer() {
        if (mc.player == null || centered)
            return;

        BlockPos pos = mc.player.getBlockPos();
        double x = pos.getX() + 0.5;
        double z = pos.getZ() + 0.5;
        
        if (centerMode.getValue().equals("Snap")) {
            mc.player.setPosition(x, mc.player.getY(), z);
        } else {
            // Motion mode - smooth centering
            double diffX = x - mc.player.getX();
            double diffZ = z - mc.player.getZ();
            mc.player.setVelocity(diffX * 0.3, mc.player.getVelocity().y, diffZ * 0.3);
        }
        
        centered = true;
    }

    private List<BlockPos> getSurroundPositions() {
        List<BlockPos> positions = new ArrayList<>();
        BlockPos playerPos = mc.player.getBlockPos();

        // Main surround positions
        positions.add(playerPos.north());
        positions.add(playerPos.south());
        positions.add(playerPos.east());
        positions.add(playerPos.west());

        if (mode.getValue().equals("Full") || mode.getValue().equals("Extended")) {
            // Diagonal positions
            positions.add(playerPos.north().east());
            positions.add(playerPos.north().west());
            positions.add(playerPos.south().east());
            positions.add(playerPos.south().west());
        }

        if (mode.getValue().equals("Extended")) {
            // Extended positions (2 blocks away)
            positions.add(playerPos.north(2));
            positions.add(playerPos.south(2));
            positions.add(playerPos.east(2));
            positions.add(playerPos.west(2));
        }

        // Support blocks
        if (!support.getValue().equals("None")) {
            List<BlockPos> supportPositions = new ArrayList<>();
            for (BlockPos pos : new ArrayList<>(positions)) {
                BlockPos below = pos.down();
                if (mc.world.getBlockState(below).isAir()) {
                    supportPositions.add(below);
                    
                    if (support.getValue().equals("Full")) {
                        // Add support for support blocks
                        BlockPos belowBelow = below.down();
                        if (mc.world.getBlockState(belowBelow).isAir()) {
                            supportPositions.add(belowBelow);
                        }
                    }
                }
            }
            positions.addAll(0, supportPositions); // Add support blocks first
        }

        // Anti scaffold - place block above player
        if (antiScaffold.getValue()) {
            BlockPos above = playerPos.up(2);
            if (mc.world.getBlockState(above).isAir()) {
                positions.add(above);
            }
        }

        // Anti step - place blocks at head level
        if (antiStep.getValue()) {
            BlockPos headLevel = playerPos.up();
            positions.add(headLevel.north());
            positions.add(headLevel.south());
            positions.add(headLevel.east());
            positions.add(headLevel.west());
        }

        // Anti web
        if (antiWeb.getValue()) {
            BlockPos feetLevel = playerPos;
            if (mc.world.getBlockState(feetLevel).isAir()) {
                positions.add(0, feetLevel);
            }
        }

        return positions;
    }

    private boolean canPlace(BlockPos pos) {
        if (mc.world == null || mc.player == null)
            return false;

        // Range check
        if (mc.player.getEyePos().distanceTo(Vec3d.ofCenter(pos)) > placeRange.getValue())
            return false;

        Block block = mc.world.getBlockState(pos).getBlock();
        if (block != Blocks.AIR && !block.getDefaultState().isReplaceable())
            return false;

        // Check if there's a block to place against (unless air place is enabled)
        if (!airPlace.getValue() && getPlaceSide(pos) == null)
            return false;

        // Check if there's space above the block (unless placing at head level)
        BlockPos above = pos.up();
        if (!mc.world.getBlockState(above).isAir() && !mc.world.getBlockState(above).isReplaceable()) {
            // Allow if it's the player's position
            if (!above.equals(mc.player.getBlockPos()) && !above.equals(mc.player.getBlockPos().up())) {
                return false;
            }
        }

        return true;
    }

    private void placeBlock(BlockPos pos, int slot) {
        if (mc.player == null || mc.interactionManager == null)
            return;

        // Find best direction to place from
        Direction side = getPlaceSide(pos);
        if (side == null)
            return;

        BlockPos neighbor = pos.offset(side);
        Direction opposite = side.getOpposite();

        // Raytrace check for bypass
        if (raytrace.getValue() && !canSeeBlock(neighbor, opposite)) {
            return;
        }

        if (rotate.getValue()) {
            float[] rotations = getRotations(Vec3d.ofCenter(pos));
            mc.player.setYaw(rotations[0]);
            mc.player.setPitch(rotations[1]);
            shouldRotateBack = true;
        }

        // Get current held item slot
        PlayerInventoryAccessor accessor = (PlayerInventoryAccessor) mc.player.getInventory();
        int previousSlot = accessor.getSelectedSlot();
        
        // Switch to obsidian
        accessor.setSelectedSlot(slot);

        // Place block
        Vec3d hitVec = Vec3d.ofCenter(neighbor).add(Vec3d.of(opposite.getVector()).multiply(0.5));
        BlockHitResult result = new BlockHitResult(hitVec, opposite, neighbor, false);

        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, result);
        
        if (swingHand.getValue()) {
            mc.player.swingHand(Hand.MAIN_HAND);
        }

        // Switch back
        accessor.setSelectedSlot(previousSlot);
    }
    
    private boolean canSeeBlock(BlockPos pos, Direction side) {
        if (mc.player == null || mc.world == null)
            return true;

        Vec3d eyePos = mc.player.getEyePos();
        Vec3d targetPos = Vec3d.ofCenter(pos).add(Vec3d.of(side.getVector()).multiply(0.5));
        
        net.minecraft.util.hit.HitResult result = mc.world.raycast(
            new net.minecraft.world.RaycastContext(
                eyePos,
                targetPos,
                net.minecraft.world.RaycastContext.ShapeType.COLLIDER,
                net.minecraft.world.RaycastContext.FluidHandling.NONE,
                mc.player
            )
        );
        
        return result.getType() == net.minecraft.util.hit.HitResult.Type.MISS || 
               (result instanceof BlockHitResult && ((BlockHitResult) result).getBlockPos().equals(pos));
    }

    private Direction getPlaceSide(BlockPos pos) {
        if (strictDirection.getValue()) {
            // Only use valid directions
            Direction[] validDirections = {Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
            for (Direction direction : validDirections) {
                BlockPos neighbor = pos.offset(direction);
                if (mc.world != null && !mc.world.getBlockState(neighbor).isAir() && 
                    !mc.world.getBlockState(neighbor).isReplaceable()) {
                    return direction;
                }
            }
        } else {
            // Use any direction
            for (Direction direction : Direction.values()) {
                BlockPos neighbor = pos.offset(direction);
                if (mc.world != null && !mc.world.getBlockState(neighbor).isAir() && 
                    !mc.world.getBlockState(neighbor).isReplaceable()) {
                    return direction;
                }
            }
        }
        
        // If air place is enabled, use DOWN as default
        if (airPlace.getValue()) {
            return Direction.DOWN;
        }
        
        return null;
    }

    private int findBlock() {
        if (mc.player == null)
            return -1;

        for (int i = 0; i < 9; i++) {
            net.minecraft.item.Item item = mc.player.getInventory().getStack(i).getItem();
            
            if (item == Items.OBSIDIAN) {
                return i;
            }
            
            if (allowEChest.getValue() && item == Items.ENDER_CHEST) {
                return i;
            }
            
            if (allowAnchor.getValue() && item == Items.RESPAWN_ANCHOR) {
                return i;
            }
        }
        return -1;
    }

    private float[] getRotations(Vec3d targetVec) {
        if (mc.player == null)
            return new float[]{0, 0};

        Vec3d eyePos = mc.player.getEyePos();

        double diffX = targetVec.x - eyePos.x;
        double diffY = targetVec.y - eyePos.y;
        double diffZ = targetVec.z - eyePos.z;
        double dist = Math.sqrt(diffX * diffX + diffZ * diffZ);

        float yaw = (float) (Math.toDegrees(Math.atan2(diffZ, diffX)) - 90.0f);
        float pitch = (float) -Math.toDegrees(Math.atan2(diffY, dist));

        return new float[]{yaw, pitch};
    }
}
