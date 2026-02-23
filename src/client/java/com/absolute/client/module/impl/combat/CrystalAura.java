package com.absolute.client.module.impl.combat;

import java.util.stream.StreamSupport;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.DamageUtils;
import com.absolute.client.util.RotationUtils;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CrystalAura extends Module {
    // Settings
    private final NumberSetting range = new NumberSetting("Range", 5.0, 1.0, 6.0, 0.1);
    private final NumberSetting wallRange = new NumberSetting("Wall Range", 3.0, 1.0, 6.0, 0.1);
    private final BooleanSetting rotate = new BooleanSetting("Rotate", true);
    private final BooleanSetting silent = new BooleanSetting("Silent", true); // Module specific silent toggle
                                                                              // (redundant with NoRotate but user asked
                                                                              // for "rotate" setting in CA)
    private final BooleanSetting basePlace = new BooleanSetting("Base Place", false);
    private final NumberSetting minDamage = new NumberSetting("Min Damage", 4.0, 1.0, 20.0, 0.5);
    private final NumberSetting maxSelf = new NumberSetting("Max Self", 8.0, 0.0, 20.0, 0.5);

    private BlockPos bestPos;
    private LivingEntity target;

    public CrystalAura() {
        super("CrystalAura", "Automatically places and breaks crystals", Category.COMBAT, GLFW.GLFW_KEY_Y);
        addSetting(range);
        addSetting(wallRange);
        addSetting(rotate);
        addSetting(silent);
        addSetting(basePlace);
        addSetting(minDamage);
        addSetting(maxSelf);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null)
            return;

        // 1. Find Target
        target = getClosestTarget();
        if (target == null)
            return;

        // 2. Break existing crystals
        breakCrystals();

        // 3. Place new crystals
        placeCrystal();
    }

    private void breakCrystals() {
        // Find best crystal to break
        EndCrystalEntity bestCrystal = null;
        float bestDamage = 0;

        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof EndCrystalEntity))
                continue;
            if (mc.player.distanceTo(entity) > (mc.player.canSee(entity) ? range.getValue() : wallRange.getValue()))
                continue;

            float damage = DamageUtils.getExplosionDamage(entity.getPos(), 6.0f, target);
            float selfDamage = DamageUtils.getExplosionDamage(entity.getPos(), 6.0f, mc.player);

            if (selfDamage > maxSelf.getValue())
                continue;
            if (damage < minDamage.getValue())
                continue;

            if (damage > bestDamage) {
                bestDamage = damage;
                bestCrystal = (EndCrystalEntity) entity;
            }
        }

        if (bestCrystal != null) {
            rotateTo(bestCrystal.getPos());
            mc.interactionManager.attackEntity(mc.player, bestCrystal);
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    private void placeCrystal() {
        // Check for crystal in hand
        boolean offhand = mc.player.getOffHandStack().getItem() == Items.END_CRYSTAL;
        boolean mainhand = mc.player.getMainHandStack().getItem() == Items.END_CRYSTAL;
        if (!offhand && !mainhand)
            return;

        bestPos = null;
        float maxDamage = 0;

        // Iterate blocks in range
        BlockPos playerPos = mc.player.getBlockPos();
        int r = (int) Math.ceil(range.getValue());

        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    BlockPos pos = playerPos.add(x, y, z);
                    double dist = mc.player.getEyePos().distanceTo(Vec3d.ofCenter(pos));
                    if (dist > range.getValue())
                        continue;

                    // Check logic for valid spot (Obsidian/Bedrock + Air Above)
                    // 1.12 logic: Need 2 air blocks? 1.13+ logic: Need 1 air block?
                    // Assuming client is 1.21, we use 1.13+ placement logic usually.
                    if (!canPlaceCrystal(pos)) {
                        // Base Place Logic
                        if (basePlace.getValue() && canPlaceObsidian(pos)) {
                            // This is a candidate for base placement if it yields good damage
                            // But placement requires switching to obby first.
                            // For simplicity: If we can place crystal DIRECTLY, calculate damage.
                            // If not, check if we can place obby.
                        }
                        continue;
                    }

                    // Calculate damage at this pos (Crystal sits at pos.up() + 0.5)
                    Vec3d crystalPos = Vec3d.ofBottomCenter(pos.up());
                    float damage = DamageUtils.getExplosionDamage(crystalPos, 6.0f, target);
                    float selfDamage = DamageUtils.getExplosionDamage(crystalPos, 6.0f, mc.player);

                    if (selfDamage > maxSelf.getValue())
                        continue;
                    if (damage < minDamage.getValue())
                        continue;

                    if (damage > maxDamage) {
                        maxDamage = damage;
                        bestPos = pos;
                    }
                }
            }
        }

        if (bestPos != null) {
            rotateTo(Vec3d.ofCenter(bestPos));
            // Send interact packet
            BlockHitResult result = new BlockHitResult(Vec3d.ofCenter(bestPos), Direction.UP, bestPos, false);
            mc.interactionManager.interactBlock(mc.player, (offhand ? Hand.OFF_HAND : Hand.MAIN_HAND), result);
            mc.player.swingHand(offhand ? Hand.OFF_HAND : Hand.MAIN_HAND);
        } else if (basePlace.getValue()) {
            // Try to place Base (Obsidian)
            placeBase();
        }
    }

    private void placeBase() {
        int obbySlot = -1;
        for (int i = 0; i < 9; i++) {
            if (mc.player.getInventory().getStack(i).getItem() == Items.OBSIDIAN) {
                obbySlot = i;
                break;
            }
        }
        if (obbySlot == -1)
            return;

        // Find pos to place obby
        // Simple logic: Find spot near target to put obby
    }

    private boolean canPlaceCrystal(BlockPos pos) {
        BlockState state = mc.world.getBlockState(pos);
        if (state.getBlock() != Blocks.OBSIDIAN && state.getBlock() != Blocks.BEDROCK)
            return false;

        BlockPos up = pos.up();
        if (!mc.world.isAir(up))
            return false;

        // Entity check
        Box box = new Box(up.getX(), up.getY(), up.getZ(), up.getX() + 1, up.getY() + 2, up.getZ() + 1);
        return StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(e -> e.getBoundingBox().intersects(box)).findAny().isEmpty();
    }

    private boolean canPlaceObsidian(BlockPos pos) {
        return mc.world.isAir(pos) || mc.world.getBlockState(pos).isReplaceable();
    }

    private LivingEntity getClosestTarget() {
        return StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(e -> e instanceof PlayerEntity)
                .filter(e -> e != mc.player)
                .filter(e -> !e.isSpectator())
                .filter(e -> mc.player.distanceTo(e) <= range.getValue() + 3.0) // slightly larger search range
                .map(e -> (LivingEntity) e)
                .min(Comparator.comparingDouble(e -> mc.player.distanceTo(e)))
                .orElse(null);
    }

    private void rotateTo(Vec3d targetVec) {
        if (!rotate.getValue())
            return;

        float[] rots = RotationUtils.getRotations(mc.player.getEyePos(), targetVec);
        RotationUtils.setRotation(rots[0], rots[1]);
    }
}
