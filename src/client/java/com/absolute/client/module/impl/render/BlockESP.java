package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.util.RenderUtils;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BlockESP extends Module {
    private final ColorSetting color = new ColorSetting("Color", 0xFF00FF00);
    // Ideally this would be a ListSetting or similar, but for now we hardcode or use a command to add blocks.
    // For this prototype, I'll add a few default valuable blocks.
    private final List<Block> targetBlocks = new ArrayList<>();

    public BlockESP() {
        super("BlockESP", "Highlights specific blocks", Category.RENDER, GLFW.GLFW_KEY_UNKNOWN);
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
            }
        } catch (Exception e) {
        }
    }

    public void removeBlock(String name) {
        try {
            Block block = Registries.BLOCK.get(Identifier.of(name));
            targetBlocks.remove(block);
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
    public void onRender3D(MatrixStack matrices) {
        if (mc.world == null || mc.player == null) return;
        
        Vec3d cameraPos = mc.gameRenderer.getCamera().getPos();
        BlockPos playerPos = mc.player.getBlockPos();
        int range = 32; // Limit range for performance

        float red = ((color.getRGB() >> 16) & 0xFF) / 255f;
        float green = ((color.getRGB() >> 8) & 0xFF) / 255f;
        float blue = (color.getRGB() & 0xFF) / 255f;

        // Simple inefficient scan for demonstration. In a real client, use chunk updates or a separate thread/cache.
        for (int x = -range; x <= range; x++) {
            for (int y = -range; y <= range; y++) {
                for (int z = -range; z <= range; z++) {
                    BlockPos pos = playerPos.add(x, y, z);
                    Block block = mc.world.getBlockState(pos).getBlock();
                    
                    if (targetBlocks.contains(block)) {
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
