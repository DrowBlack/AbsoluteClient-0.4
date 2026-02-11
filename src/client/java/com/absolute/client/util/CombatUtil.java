package com.absolute.client.util;

import com.absolute.client.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import java.util.ArrayList;
import java.util.List;

public class CombatUtil {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    public static final Timer breakTimer = new Timer();
    public static BlockPos modifyPos;
    public static net.minecraft.block.BlockState modifyBlockState;
    public static boolean terrainIgnore = false;

    public static List<PlayerEntity> getEnemies(float range) {
        List<PlayerEntity> enemies = new ArrayList<>();
        if (mc.world == null || mc.player == null) return enemies;

        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player) continue;
            if (mc.player.distanceTo(player) <= range) {
                enemies.add(player);
            }
        }
        return enemies;
    }
    
    public static Vec3d getMotionVec(Entity entity, int ticks, boolean collision) {
        // Simplified prediction
        double dX = entity.getX() - entity.lastRenderX;
        double dZ = entity.getZ() - entity.lastRenderZ;
        double dY = entity.getY() - entity.lastRenderY;
        
        return new Vec3d(dX * ticks, dY * ticks, dZ * ticks);
    }
}
