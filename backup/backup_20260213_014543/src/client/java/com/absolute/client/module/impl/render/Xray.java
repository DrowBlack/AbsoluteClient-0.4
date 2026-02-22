package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

public class Xray extends Module {
    private static Xray INSTANCE;
    public final Set<String> visibleBlocks = new HashSet<>();
    private boolean enabled = false; // Internal tracking

    public Xray() {
        super("Xray", "See ores through walls", Category.RENDER, GLFW.GLFW_KEY_X);
        INSTANCE = this;
        // Default ores
        visibleBlocks.add("minecraft:diamond_ore");
        visibleBlocks.add("minecraft:deepslate_diamond_ore");
        visibleBlocks.add("minecraft:gold_ore");
        visibleBlocks.add("minecraft:deepslate_gold_ore");
        visibleBlocks.add("minecraft:iron_ore");
        visibleBlocks.add("minecraft:deepslate_iron_ore");
        visibleBlocks.add("minecraft:ancient_debris");
        visibleBlocks.add("minecraft:emerald_ore");
        visibleBlocks.add("minecraft:deepslate_emerald_ore");
    }

    public void addBlock(String name) {
        visibleBlocks.add(name);
        if (isEnabled()) mc.worldRenderer.reload();
    }

    public void removeBlock(String name) {
        visibleBlocks.remove(name);
        if (isEnabled()) mc.worldRenderer.reload();
    }

    public String getBlocks() {
        return visibleBlocks.toString();
    }

    public static boolean isXrayEnabled() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }

    public static boolean isVisible(String blockId) {
        return INSTANCE != null && INSTANCE.visibleBlocks.contains(blockId);
    }
    
    public static boolean isVisible(net.minecraft.block.Block block) {
         return isVisible(net.minecraft.registry.Registries.BLOCK.getId(block).toString());
    }

    @Override
    public void onEnable() {
        mc.worldRenderer.reload();
    }

    @Override
    public void onDisable() {
        mc.worldRenderer.reload();
    }
}
