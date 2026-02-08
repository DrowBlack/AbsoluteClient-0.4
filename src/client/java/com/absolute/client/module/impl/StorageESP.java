package com.absolute.client.module.impl;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.util.RenderUtils;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.WorldChunk;
import org.lwjgl.glfw.GLFW;

public class StorageESP extends Module {
    private final ColorSetting chestColor = new ColorSetting("Chest Color", 0xFFFFAA00); // Orange-ish

    public StorageESP() {
        super("StorageESP", "Highlights chests and barrels", Category.RENDER, GLFW.GLFW_KEY_O);
        addSetting(chestColor);
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (mc.world == null || mc.player == null) return;

        Vec3d cameraPos = mc.gameRenderer.getCamera().getPos();
        
        int radius = mc.options.getClampedViewDistance();
        int playerChunkX = mc.player.getChunkPos().x;
        int playerChunkZ = mc.player.getChunkPos().z;

        float red = ((chestColor.getRGB() >> 16) & 0xFF) / 255f;
        float green = ((chestColor.getRGB() >> 8) & 0xFF) / 255f;
        float blue = (chestColor.getRGB() & 0xFF) / 255f;

        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                WorldChunk chunk = mc.world.getChunkManager().getChunk(playerChunkX + x, playerChunkZ + z, net.minecraft.world.chunk.ChunkStatus.FULL, false);
                if (chunk != null) {
                    for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                        if (blockEntity instanceof ChestBlockEntity || blockEntity instanceof BarrelBlockEntity || blockEntity instanceof EnderChestBlockEntity) {
                            BlockPos pos = blockEntity.getPos();
                            Box box = new Box(pos);
                            Box renderBox = box.offset(-cameraPos.x, -cameraPos.y, -cameraPos.z);
                            
                            RenderUtils.drawBox(matrices, renderBox, red, green, blue, 1.0f);
                            RenderUtils.drawFilledBox(matrices, renderBox, red, green, blue, 0.3f);
                        }
                    }
                }
            }
        }
    }
}
