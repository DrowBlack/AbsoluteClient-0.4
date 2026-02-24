package com.absolute.client.util.combat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class RaycastUtil {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static Entity getMouseOverEntity(float range) {
        if (mc.cameraEntity == null || mc.world == null) return null;

        Entity cameraEntity = mc.cameraEntity;
        Vec3d eyePos = cameraEntity.getEyePos();
        Vec3d lookVec = cameraEntity.getRotationVec(1.0F);
        Vec3d endPos = eyePos.add(lookVec.x * range, lookVec.y * range, lookVec.z * range);

        Box box = cameraEntity.getBoundingBox().stretch(lookVec.multiply(range)).expand(1.0D, 1.0D, 1.0D);
        
        // Kristaller vurulabilir sayılmadığı için canHit() yerine isAlive() kullandık
        EntityHitResult hitResult = ProjectileUtil.raycast(
                cameraEntity, 
                eyePos, 
                endPos, 
                box, 
                entity -> !entity.isSpectator() && entity.isAlive(), 
                range * range
        );

        if (hitResult != null) {
            return hitResult.getEntity();
        }

        return null;
    }
}