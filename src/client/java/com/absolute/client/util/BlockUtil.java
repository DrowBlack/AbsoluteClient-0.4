package com.absolute.client.util;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import java.util.ArrayList;
import java.util.List;

public class BlockUtil {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static Block getBlock(BlockPos pos) {
        return getState(pos).getBlock();
    }

    public static BlockState getState(BlockPos pos) {
        return mc.world.getBlockState(pos);
    }

    public static boolean hasCrystal(BlockPos pos) {
        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof EndCrystalEntity && new BlockPos((int)entity.getX(), (int)entity.getY(), (int)entity.getZ()).equals(pos)) {
                return true;
            }
        }
        return false;
    }

    public static Direction getClickSideStrict(BlockPos pos) {
        return getClickSide(pos);
    }

    public static Direction getClickSide(BlockPos pos) {
        for (Direction side : Direction.values()) {
            BlockPos neighbor = pos.offset(side);
            if (!mc.world.getBlockState(neighbor).isAir()) {
                return side.getOpposite();
            }
        }
        return Direction.UP;
    }

    public static List<Entity> getEntities(Box box) {
        return new ArrayList<>(mc.world.getOtherEntities(null, box));
    }

    public static List<EndCrystalEntity> getEndCrystals(Box box) {
        List<EndCrystalEntity> crystals = new ArrayList<>();
        for (Entity entity : getEntities(box)) {
            if (entity instanceof EndCrystalEntity) {
                crystals.add((EndCrystalEntity) entity);
            }
        }
        return crystals;
    }

    public static void clickBlock(BlockPos pos, Direction side, boolean rotate, Hand hand, String swingSide) {
        Vec3d hitVec = pos.toCenterPos().add(new Vec3d(side.getVector().getX() * 0.5, side.getVector().getY() * 0.5, side.getVector().getZ() * 0.5));
        
        if (rotate) {
            float[] rots = RotationUtils.getRotations(mc.player.getEyePos(), hitVec);
            RotationUtils.setRotation(rots[0], rots[1]);
        }
        
        BlockHitResult result = new BlockHitResult(hitVec, side, pos, false);
        mc.interactionManager.interactBlock(mc.player, hand, result);
        
        if (swingSide.equals("All") || swingSide.equals("Client")) {
             mc.player.swingHand(hand);
        } else if (swingSide.equals("Server")) {
             mc.getNetworkHandler().sendPacket(new HandSwingC2SPacket(hand));
        }
    }

    public static List<BlockPos> getSphere(float radius) {
        List<BlockPos> sphere = new ArrayList<>();
        int iRadius = (int) Math.ceil(radius);
        for (int x = -iRadius; x <= iRadius; x++) {
            for (int y = -iRadius; y <= iRadius; y++) {
                for (int z = -iRadius; z <= iRadius; z++) {
                    BlockPos pos = mc.player.getBlockPos().add(x, y, z);
                    if (mc.player.getEyePos().distanceTo(pos.toCenterPos()) <= radius) {
                        sphere.add(pos);
                    }
                }
            }
        }
        return sphere;
    }

    public static boolean hasEntity(BlockPos pos, boolean ignoreCrystals) {
        for (Entity entity : mc.world.getOtherEntities(null, new Box(pos))) {
            if (ignoreCrystals && entity instanceof EndCrystalEntity) continue;
            return true;
        }
        return false;
    }    
}
