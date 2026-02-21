package com.absolute.client.module.impl.combat;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

public class AnchorPlacer extends Module {

    public final ModeSetting mode = new ModeSetting("Mode", "Normal", "Normal", "Glowstone");
    public final NumberSetting delay = new NumberSetting("Delay", 30.0, 0.0, 200.0, 1.0);
    public final BooleanSetting glowstone = new BooleanSetting("Glowstone", true);
    public final BooleanSetting switchBack = new BooleanSetting("Switch Back", true);
    public final NumberSetting switchSlot = new NumberSetting("Switch Slot", 1.0, 1.0, 9.0, 1.0);

    private int progress;
    private long lastActionTime;

    public AnchorPlacer() {
        super("AnchorPlacer", "Places an anchor and charges it with glowstone", Category.COMBAT, 0);
        addSetting(mode);
        addSetting(delay);
        addSetting(glowstone);
        addSetting(switchBack);
        addSetting(switchSlot);
    }

    @Override
    public void onEnable() {
        progress = 0;
        lastActionTime = System.currentTimeMillis();
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;

        if (System.currentTimeMillis() - lastActionTime >= delay.getValue().longValue()) {
            
            HitResult hitResult = mc.crosshairTarget;
            BlockHitResult blockHit = (hitResult instanceof BlockHitResult) ? (BlockHitResult) hitResult : null;

            if (mode.getValue().equals("Normal")) {
                switch (progress) {
                    case 0 -> {
                        int anchorSlot = findItemInHotbar(Items.RESPAWN_ANCHOR);
                        if (anchorSlot != -1) {
                            mc.player.getInventory().selectedSlot = anchorSlot;
                            increaseProgress();
                        } else {
                            toggle(); // Çapa yoksa kapat
                        }
                    }
                    case 1 -> {
                        if (blockHit != null && !mc.world.getBlockState(blockHit.getBlockPos()).isAir()) {
                            Direction side = blockHit.getSide();
                            BlockPos placePos = blockHit.getBlockPos().offset(side);
                            // Koyacağımız yerde entity (adam) var mı kontrolü
                            if (mc.world.getOtherEntities(null, new Box(placePos)).isEmpty()) {
                                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, blockHit);
                                mc.player.swingHand(Hand.MAIN_HAND);
                                increaseProgress();
                            }
                        }
                    }
                    case 2 -> {
                        if (glowstone.getValue()) {
                            int glowSlot = findItemInHotbar(Items.GLOWSTONE);
                            if (glowSlot != -1) {
                                mc.player.getInventory().selectedSlot = glowSlot;
                                increaseProgress();
                            } else {
                                toggle(); // Glowstone yoksa kapat
                            }
                        } else {
                            toggle();
                        }
                    }
                    case 3 -> {
                        if (blockHit != null && mc.world.getBlockState(blockHit.getBlockPos()).isOf(Blocks.RESPAWN_ANCHOR)) {
                            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, blockHit);
                            mc.player.swingHand(Hand.MAIN_HAND);
                            increaseProgress();
                        }
                    }
                    case 4 -> toggle(); // İşlem bitti, modülü kapat
                }
            } else {
                // Sadece Glowstone basma modu
                switch (progress) {
                    case 0 -> {
                        if (blockHit != null && mc.world.getBlockState(blockHit.getBlockPos()).isOf(Blocks.RESPAWN_ANCHOR)) {
                            int charges = mc.world.getBlockState(blockHit.getBlockPos()).get(Properties.CHARGES);
                            if (charges == 0) {
                                int glowSlot = findItemInHotbar(Items.GLOWSTONE);
                                if (glowSlot != -1) {
                                    mc.player.getInventory().selectedSlot = glowSlot;
                                    increaseProgress();
                                } else {
                                    toggle();
                                }
                            }
                        }
                    }
                    case 1 -> {
                        if (blockHit != null && mc.world.getBlockState(blockHit.getBlockPos()).isOf(Blocks.RESPAWN_ANCHOR)) {
                            int charges = mc.world.getBlockState(blockHit.getBlockPos()).get(Properties.CHARGES);
                            if (charges == 0) {
                                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, blockHit);
                                mc.player.swingHand(Hand.MAIN_HAND);
                                increaseProgress();
                            }
                        }
                        if (switchBack.getValue()) {
                            mc.player.getInventory().selectedSlot = switchSlot.getValue().intValue() - 1;
                            progress = 0;
                            lastActionTime = System.currentTimeMillis();
                        }
                    }
                    case 2 -> {
                        if (switchBack.getValue()) {
                            mc.player.getInventory().selectedSlot = switchSlot.getValue().intValue() - 1;
                            progress = 0;
                            lastActionTime = System.currentTimeMillis();
                        }
                    }
                }
            }
        }
    }

    private void increaseProgress() {
        lastActionTime = System.currentTimeMillis();
        progress++;
    }

    private int findItemInHotbar(Item item) {
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).isOf(item)) {
                return i;
            }
        }
        return -1;
    }
}