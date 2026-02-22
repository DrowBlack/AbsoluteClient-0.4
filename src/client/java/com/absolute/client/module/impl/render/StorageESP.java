package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;
import org.lwjgl.opengl.GL11;

import java.util.Map;

public class StorageESP extends Module {

    private final BooleanSetting chests = new BooleanSetting("Chests", true);
    private final BooleanSetting echests = new BooleanSetting("EnderChests", true);
    private final BooleanSetting shulkers = new BooleanSetting("ShulkerBoxes", true);
    private final BooleanSetting furnaces = new BooleanSetting("Furnaces", true);
    private final BooleanSetting tracer = new BooleanSetting("Tracer", false);

    private final ColorSetting chestColor = new ColorSetting("ChestColor", 0xFFFFA000);
    private final ColorSetting echestColor = new ColorSetting("EChestColor", 0xFF9600FF);
    private final ColorSetting shulkerColor = new ColorSetting("ShulkerColor", 0xFFFF0096);
    private final ColorSetting furnaceColor = new ColorSetting("FurnaceColor", 0xFF646464);

    public StorageESP() {
        super("StorageESP", "Highlights storage blocks through walls", Category.RENDER, 0);
        addSetting(chests);
        addSetting(echests);
        addSetting(shulkers);
        addSetting(furnaces);
        addSetting(tracer);
        addSetting(chestColor);
        addSetting(echestColor);
        addSetting(shulkerColor);
        addSetting(furnaceColor);
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (mc.world == null || mc.cameraEntity == null) return;

        Vec3d cameraPos = mc.gameRenderer.getCamera().getPos();

        // Disable depth test for wallhack effect
        GL11.glDisable(GL11.GL_DEPTH_TEST);

        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer buffer = immediate.getBuffer(RenderLayer.LINES);

        // Tracer start point
        float startX = 0, startY = 0, startZ = 0;
        if (tracer.getValue()) {
            Vec3d forward = new Vec3d(0, 0, 1)
                    .rotateX(-(float) Math.toRadians(mc.gameRenderer.getCamera().getPitch()))
                    .rotateY(-(float) Math.toRadians(mc.gameRenderer.getCamera().getYaw()));
            startX = (float) (forward.x * 0.1);
            startY = (float) (forward.y * 0.1);
            startZ = (float) (forward.z * 0.1);
        }

        ClientWorld world = mc.world;
        for (net.minecraft.world.chunk.Chunk chunk : getLoadedChunks(world)) {
            if (!(chunk instanceof WorldChunk wc)) continue;

            Map<BlockPos, BlockEntity> beMap = wc.getBlockEntities();
            for (BlockEntity be : beMap.values()) {
                int argb = getColorForBlockEntity(be);
                if (argb == 0) continue;

                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;
                int a = (argb >> 24) & 0xFF;
                if (a == 0) a = 255;

                BlockPos pos = be.getPos();
                double x = pos.getX() - cameraPos.x;
                double y = pos.getY() - cameraPos.y;
                double z = pos.getZ() - cameraPos.z;

                Box box = new Box(x, y, z, x + 1, y + 1, z + 1);
                RenderUtil2.drawSimpleBox(matrices, box, r / 255f, g / 255f, b / 255f, a / 255f, false);

                if (tracer.getValue()) {
                    float cx = (float) (x + 0.5);
                    float cy = (float) (y + 0.5);
                    float cz = (float) (z + 0.5);
                    RenderUtil2.drawLine(matrices, buffer,
                            startX, startY, startZ,
                            cx, cy, cz, r, g, b, a);
                }
            }
        }

        immediate.draw();

        // Re-enable depth test
        GL11.glEnable(GL11.GL_DEPTH_TEST);
    }

    /**
     * Returns ARGB color for a block entity, or 0 if it should not be rendered.
     */
    private int getColorForBlockEntity(BlockEntity be) {
        if (be instanceof ChestBlockEntity && chests.getValue()) return chestColor.getValue();
        if (be instanceof EnderChestBlockEntity && echests.getValue()) return echestColor.getValue();
        if (be instanceof ShulkerBoxBlockEntity && shulkers.getValue()) return shulkerColor.getValue();
        if (be instanceof AbstractFurnaceBlockEntity && furnaces.getValue()) return furnaceColor.getValue();
        return 0;
    }

    /**
     * Get loaded chunks without reflection — uses ChunkManager API.
     */
    private Iterable<net.minecraft.world.chunk.Chunk> getLoadedChunks(ClientWorld world) {
        java.util.List<net.minecraft.world.chunk.Chunk> chunks = new java.util.ArrayList<>();
        int viewDist = mc.options.getViewDistance().getValue();
        int playerChunkX = (int) mc.player.getX() >> 4;
        int playerChunkZ = (int) mc.player.getZ() >> 4;

        for (int cx = playerChunkX - viewDist; cx <= playerChunkX + viewDist; cx++) {
            for (int cz = playerChunkZ - viewDist; cz <= playerChunkZ + viewDist; cz++) {
                WorldChunk chunk = world.getChunkManager().getWorldChunk(cx, cz);
                if (chunk != null) {
                    chunks.add(chunk);
                }
            }
        }
        return chunks;
    }
}
