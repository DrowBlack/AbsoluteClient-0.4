package com.absolute.client.util;

import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.DamageUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.RaycastContext.ShapeType;
import net.minecraft.world.RaycastContext.FluidHandling;

public class DamageUtils {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static float getExplosionDamage(Vec3d explosionPos, float power, LivingEntity target) {
        if (mc.world.getDifficulty() == Difficulty.PEACEFUL)
            return 0f;

        double maxDist = power * 2.0;
        double dist = Math.sqrt(target.squaredDistanceTo(explosionPos));

        if (dist > maxDist)
            return 0f;

        double exposure = getExposure(explosionPos, target);
        double impact = (1.0 - (dist / maxDist)) * exposure;

        float damage = (float) ((impact * impact + impact) / 2.0 * 7.0 * maxDist + 1.0);

        damage = getDamageAfterAbsorb(damage, target, mc.world.getDifficulty());

        return damage;
    }

    private static float getDamageAfterAbsorb(float damage, LivingEntity entity, Difficulty difficulty) {
        // Simplified damage calculation
        if (difficulty == Difficulty.PEACEFUL)
            return 0;
        if (difficulty == Difficulty.EASY)
            damage = Math.min(damage / 2f + 1f, damage);
        if (difficulty == Difficulty.HARD)
            damage = damage * 3f / 2f;

        // Armor
        if (entity.getArmor() > 0) {
            damage = getDamageLeft(damage, (float) entity.getArmor(),
                    (float) entity.getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS));
        }

        // Enchantments (Blast Protection) - simplified approximation
        if (entity.hasStatusEffect(StatusEffects.RESISTANCE)) {
            int amplifier = (entity.getStatusEffect(StatusEffects.RESISTANCE).getAmplifier() + 1) * 5;
            damage = damage * (1 - (amplifier / 25f));
        }

        return Math.max(damage, 0f);
    }

    public static float getDamageLeft(float damage, float armor, float armorToughness) {
        float f = 2.0F + armorToughness / 4.0F;
        float g = MathHelper.clamp(armor - damage / f, armor * 0.2F, 20.0F);
        return damage * (1.0F - g / 25.0F);
    }

    public static float getExposure(Vec3d source, Entity entity) {
        Box box = entity.getBoundingBox();
        double d = 1.0 / ((box.maxX - box.minX) * 2.0 + 1.0);
        double e = 1.0 / ((box.maxY - box.minY) * 2.0 + 1.0);
        double f = 1.0 / ((box.maxZ - box.minZ) * 2.0 + 1.0);
        double g = (1.0 - Math.floor(1.0 / d) * d) / 2.0;
        double h = (1.0 - Math.floor(1.0 / e) * e) / 2.0;
        double i = (1.0 - Math.floor(1.0 / f) * f) / 2.0;
        if (d >= 0.0 && e >= 0.0 && f >= 0.0) {
            int j = 0;
            int k = 0;
            for (float l = 0.0F; l <= 1.0F; l = (float) ((double) l + d)) {
                for (float m = 0.0F; m <= 1.0F; m = (float) ((double) m + e)) {
                    for (float n = 0.0F; n <= 1.0F; n = (float) ((double) n + f)) {
                        double o = MathHelper.lerp((double) l, box.minX, box.maxX);
                        double p = MathHelper.lerp((double) m, box.minY, box.maxY);
                        double q = MathHelper.lerp((double) n, box.minZ, box.maxZ);
                        Vec3d vec3d = new Vec3d(o + g, p + h, q + i);
                        if (mc.world.raycast(
                                new RaycastContext(vec3d, source, ShapeType.COLLIDER, FluidHandling.NONE, entity))
                                .getType() == HitResult.Type.MISS) {
                            ++j;
                        }
                        ++k;
                    }
                }
            }
            return (float) j / (float) k;
        } else {
            return 0.0F;
        }
    }
}
