package com.absolute.client.module.impl.movement;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RotationUtils;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class Scaffold extends Module {
    
    private final ModeSetting mode = new ModeSetting("Mode", "Normal", "Normal", "NCP");
    private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
    private final BooleanSetting keepRotation = new BooleanSetting("Keep Rotation", false);
    private final BooleanSetting tower = new BooleanSetting("Tower", true);
    private final BooleanSetting safewalk = new BooleanSetting("SafeWalk", true);
    private final BooleanSetting sneak = new BooleanSetting("Sneak", false);
    private final BooleanSetting autoSwitch = new BooleanSetting("Auto Switch", true);
    private final NumberSetting delay = new NumberSetting("Delay", 0, 0, 10, 1);
    private final NumberSetting extend = new NumberSetting("Extend", 0, 0, 3, 1);
    
    private int tickCounter = 0;
    private int oldSlot = -1;
    private float serverYaw = 0;
    private float serverPitch = 0;

    public Scaffold() {
        super("Scaffold", "Automatically places blocks under you", Category.MOVEMENT, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(mode);
        addSetting(rotate);
        addSetting(keepRotation);
        addSetting(tower);
        addSetting(safewalk);
        addSetting(sneak);
        addSetting(autoSwitch);
        addSetting(delay);
        addSetting(extend);
    }

    @Override
    public void onEnable() {
        if (mc.player == null) return;
        tickCounter = 0;
        oldSlot = -1;
        serverYaw = mc.player.getYaw();
        serverPitch = mc.player.getPitch();
    }

    @Override
    public void onDisable() {
        if (oldSlot != -1 && mc.player != null) {
            mc.player.getInventory().selectedSlot = oldSlot;
            oldSlot = -1;
        }
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        tickCounter++;
        
        // Delay check
        if (tickCounter < delay.getValue()) return;

        // Get target position (below player or extended forward)
        BlockPos targetPos = getTargetPosition();
        if (targetPos == null) return;

        // Check if block at target is air/replaceable
        BlockState targetState = mc.world.getBlockState(targetPos);
        if (!targetState.isReplaceable()) return;

        // Find block in hotbar
        int blockSlot = findBlockSlot();
        if (blockSlot == -1) return;

        // Switch to block
        if (autoSwitch.getValue()) {
            oldSlot = mc.player.getInventory().selectedSlot;
            mc.player.getInventory().selectedSlot = blockSlot;
        } else if (mc.player.getInventory().selectedSlot != blockSlot) {
            return;
        }

        // Find valid placement position
        Direction placementSide = findPlacementSide(targetPos);
        if (placementSide == null) return;

        BlockPos placeAgainst = targetPos.offset(placementSide);
        
        // Create hit result
        Vec3d hitVec = new Vec3d(
            placeAgainst.getX() + 0.5,
            placeAgainst.getY() + 0.5,
            placeAgainst.getZ() + 0.5
        );
        
        BlockHitResult hitResult = new BlockHitResult(
            hitVec,
            placementSide.getOpposite(),
            placeAgainst,
            false
        );

        // Rotate if enabled
        if (rotate.getValue()) {
            float[] rotations = RotationUtils.getRotations(mc.player.getEyePos(), hitVec);
            serverYaw = rotations[0];
            serverPitch = rotations[1];
            
            if (!keepRotation.getValue()) {
                // Change actual player rotation
                mc.player.setYaw(serverYaw);
                mc.player.setPitch(serverPitch);
            }
        }

        // Send sneak packet if needed (for blocks like chests, furnaces, etc.)
        BlockState placeAgainstState = mc.world.getBlockState(placeAgainst);
        boolean needSneak = placeAgainstState.hasBlockEntity();
        
        if (needSneak && !mc.player.isSneaking()) {
            mc.player.networkHandler.sendPacket(
                new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.PRESS_SHIFT_KEY)
            );
        }

        // Send rotation packet before placing (for keep rotation mode)
        if (rotate.getValue() && keepRotation.getValue()) {
            mc.player.networkHandler.sendPacket(
                new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full(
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

        // Place block
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hitResult);
        mc.player.swingHand(Hand.MAIN_HAND);

        // Send rotation back to original (for keep rotation mode)
        if (rotate.getValue() && keepRotation.getValue()) {
            mc.player.networkHandler.sendPacket(
                new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full(
                    mc.player.getX(), 
                    mc.player.getY(), 
                    mc.player.getZ(), 
                    mc.player.getYaw(), 
                    mc.player.getPitch(), 
                    mc.player.isOnGround(),
                    false
                )
            );
        }

        // Release sneak
        if (needSneak && !mc.player.isSneaking()) {
            mc.player.networkHandler.sendPacket(
                new ClientCommandC2SPacket(mc.player, ClientCommandC2SPacket.Mode.RELEASE_SHIFT_KEY)
            );
        }

        // Tower logic
        if (tower.getValue() && mc.options.jumpKey.isPressed() && !isMoving()) {
            if (mc.player.isOnGround()) {
                mc.player.setVelocity(mc.player.getVelocity().x, 0.42, mc.player.getVelocity().z);
            }
        }

        tickCounter = 0;

        // Switch back
        if (autoSwitch.getValue() && oldSlot != -1) {
            mc.player.getInventory().selectedSlot = oldSlot;
            oldSlot = -1;
        }
    }

    private BlockPos getTargetPosition() {
        BlockPos playerPos = mc.player.getBlockPos();
        
        // If not moving or extend is 0, just place below
        if (!isMoving() || extend.getValue() == 0) {
            return playerPos.down();
        }
        
        // Calculate extended position based on movement direction
        Vec3d velocity = mc.player.getVelocity();
        double motionX = velocity.x;
        double motionZ = velocity.z;
        
        // Normalize and extend
        double length = Math.sqrt(motionX * motionX + motionZ * motionZ);
        if (length > 0) {
            motionX = (motionX / length) * extend.getValue();
            motionZ = (motionZ / length) * extend.getValue();
        }
        
        BlockPos extendedPos = new BlockPos(
            (int) Math.floor(mc.player.getX() + motionX),
            (int) Math.floor(mc.player.getY() - 1),
            (int) Math.floor(mc.player.getZ() + motionZ)
        );
        
        return extendedPos;
    }

    private int findBlockSlot() {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() instanceof BlockItem) {
                BlockItem blockItem = (BlockItem) stack.getItem();
                if (!blockItem.getBlock().getDefaultState().isReplaceable()) {
                    return i;
                }
            }
        }
        return -1;
    }

    private Direction findPlacementSide(BlockPos pos) {
        Direction[] directions = {
            Direction.DOWN,
            Direction.NORTH,
            Direction.SOUTH,
            Direction.EAST,
            Direction.WEST,
            Direction.UP
        };

        for (Direction dir : directions) {
            BlockPos neighbor = pos.offset(dir);
            BlockState state = mc.world.getBlockState(neighbor);
            if (!state.isAir() && !state.isReplaceable()) {
                return dir;
            }
        }
        return null;
    }

    private boolean isMoving() {
        return mc.player.input.movementForward != 0 || mc.player.input.movementSideways != 0;
    }

    public boolean isSafeWalkEnabled() {
        return safewalk.getValue();
    }

    public boolean isSneakEnabled() {
        return sneak.getValue();
    }
    
    public float getServerYaw() {
        return serverYaw;
    }
    
    public float getServerPitch() {
        return serverPitch;
    }
}
