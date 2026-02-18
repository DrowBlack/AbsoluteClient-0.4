package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BlockESP extends Module {
    private final ColorSetting color = new ColorSetting("Color", 0xFF00FF00);
    private final List<Block> targetBlocks = new ArrayList<>();

    // Cache system: rescan every 2 seconds instead of every frame
    private final Set<BlockPos> cachedPositions = new HashSet<>();
    private long lastScanTime = 0;
    private static final long SCAN_INTERVAL_MS = 2000; // 2 seconds
    private static final int RANGE = 24; // Reduced from 32 for better perf

    public BlockESP() {
        super("BlockESP", "Highlights specific blocks", Category.RENDER, 0);
        addSetting(color);
        targetBlocks.add(Blocks.DIAMOND_ORE);
        targetBlocks.add(Blocks.DEEPSLATE_DIAMOND_ORE);
        targetBlocks.add(Blocks.ANCIENT_DEBRIS);
    }

    public void addBlock(String name) {
        try {
            Block block = Registries.BLOCK.get(Identifier.of(name));
            if (block != Blocks.AIR && !targetBlocks.contains(block)) {
                targetBlocks.add(block);
                cachedPositions.clear(); // Force rescan
                lastScanTime = 0;
            }
        } catch (Exception e) {
        }
    }

    public void removeBlock(String name) {
        try {
            Block block = Registries.BLOCK.get(Identifier.of(name));
            targetBlocks.remove(block);
            cachedPositions.clear(); // Force rescan
            lastScanTime = 0;
        } catch (Exception e) {
        }
    }

    public boolean containsBlock(Block block) {
        return targetBlocks.contains(block);
    }

    public String getBlocks() {
        return targetBlocks.toString();
    }

    @Override
    public void onDisable() {
        cachedPositions.clear();
        lastScanTime = 0;
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (mc.world == null || mc.player == null) return;

        // Timer-based rescan instead of every frame
        long now = System.currentTimeMillis();
        if (now - lastScanTime > SCAN_INTERVAL_MS) {
            lastScanTime = now;
            rescanBlocks();
        }

        if (cachedPositions.isEmpty()) return;

        Vec3d cameraPos = mc.gameRenderer.getCamera().getPos();

        // Extract color once — no per-block allocation
        int argb = color.getRGB();
        float red = ((argb >> 16) & 0xFF) / 255f;
        float green = ((argb >> 8) & 0xFF) / 255f;
        float blue = (argb & 0xFF) / 255f;

        // Single shared buffer
        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer buffer = immediate.getBuffer(RenderLayer.getLines());

        int r = (int)(red * 255);
        int g = (int)(green * 255);
        int b = (int)(blue * 255);

        for (BlockPos pos : cachedPositions) {
            double x = pos.getX() - cameraPos.x;
            double y = pos.getY() - cameraPos.y;
            double z = pos.getZ() - cameraPos.z;

            Box renderBox = new Box(x, y, z, x + 1, y + 1, z + 1);
            RenderUtil2.drawBox(matrices, buffer, renderBox, r, g, b, 255);
        }

        // Single flush
        immediate.draw();
    }

    /**
     * Rescan blocks in range and update cache.
     * Called every SCAN_INTERVAL_MS instead of every frame.
     */
    private void rescanBlocks() {
        cachedPositions.clear();
        if (mc.world == null || mc.player == null) return;

        BlockPos playerPos = mc.player.getBlockPos();
        for (int x = -RANGE; x <= RANGE; x++) {
            for (int y = -RANGE; y <= RANGE; y++) {
                for (int z = -RANGE; z <= RANGE; z++) {
                    BlockPos pos = playerPos.add(x, y, z);
                    Block block = mc.world.getBlockState(pos).getBlock();
                    if (targetBlocks.contains(block)) {
                        cachedPositions.add(pos.toImmutable());
                    }
                }
            }
        }
    }
}
