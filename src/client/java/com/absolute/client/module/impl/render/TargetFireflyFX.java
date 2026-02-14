package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public class TargetFireflyFX extends Module {

    private final ColorSetting color = new ColorSetting("Color", 0xFFFFAA00);
    private final NumberSetting speed = new NumberSetting("Speed", 1.0, 0.1, 5.0, 0.1);
    private final NumberSetting size = new NumberSetting("Size", 0.1, 0.05, 0.5, 0.01);

    private LivingEntity lockedTarget = null;
    private final List<Firefly> fireflies = new ArrayList<>();

    public TargetFireflyFX() {
        super("TargetFireflyFX", "Renders fireflies around the target.", Category.RENDER, 0);
        addSetting(color);
        addSetting(speed);
        addSetting(size);
    }

    @Override
    public void onDisable() {
        lockedTarget = null;
        fireflies.clear();
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (mc.world == null || mc.player == null) return;

        // Target logic
        LivingEntity newTarget = getTarget();
        if (newTarget != null && newTarget != lockedTarget) {
            lockedTarget = newTarget;
            fireflies.clear();
        } else if (lockedTarget != null) {
            if (!lockedTarget.isAlive() || mc.player.distanceTo(lockedTarget) > 10.0f) {
                lockedTarget = null;
                fireflies.clear();
                return;
            }
        }
        if (lockedTarget == null) return;

        // Interpolated position — direct API, no reflection
        float tickDelta = 1.0f;
        double interpX = MathHelper.lerp(tickDelta, lockedTarget.lastRenderX, lockedTarget.getX());
        double interpY = MathHelper.lerp(tickDelta, lockedTarget.lastRenderY, lockedTarget.getY());
        double interpZ = MathHelper.lerp(tickDelta, lockedTarget.lastRenderZ, lockedTarget.getZ());

        // Direct camera API
        Vec3d camPos = mc.gameRenderer.getCamera().getPos();
        double entityX = interpX - camPos.x;
        double entityY = interpY - camPos.y + lockedTarget.getHeight() * 0.5;
        double entityZ = interpZ - camPos.z;

        // Update fireflies
        updateFireflies();

        // Single shared buffer
        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer buffer = immediate.getBuffer(RenderLayer.getLines());

        // Extract color once — no new Color()
        int colInt = color.getRGB();
        int r = (colInt >> 16) & 0xFF;
        int g = (colInt >> 8) & 0xFF;
        int b = colInt & 0xFF;

        float s = (float) (size.getValue() * 0.2);

        for (Firefly f : fireflies) {
            float fx = (float) (entityX + f.x);
            float fy = (float) (entityY + f.y);
            float fz = (float) (entityZ + f.z);

            // Draw small cube wireframe using batched RenderUtil
            drawCubeLines(matrices, buffer, fx, fy, fz, s, r, g, b, 255);
        }

        // Single flush
        immediate.draw();
    }

    private void drawCubeLines(MatrixStack matrices, VertexConsumer buffer,
                                float cx, float cy, float cz, float s,
                                int r, int g, int b, int a) {
        float x1 = cx - s, y1 = cy - s, z1 = cz - s;
        float x2 = cx + s, y2 = cy + s, z2 = cz + s;

        // Bottom
        RenderUtil.drawLine(matrices, buffer, x1, y1, z1, x2, y1, z1, r, g, b, a);
        RenderUtil.drawLine(matrices, buffer, x2, y1, z1, x2, y1, z2, r, g, b, a);
        RenderUtil.drawLine(matrices, buffer, x2, y1, z2, x1, y1, z2, r, g, b, a);
        RenderUtil.drawLine(matrices, buffer, x1, y1, z2, x1, y1, z1, r, g, b, a);
        // Top
        RenderUtil.drawLine(matrices, buffer, x1, y2, z1, x2, y2, z1, r, g, b, a);
        RenderUtil.drawLine(matrices, buffer, x2, y2, z1, x2, y2, z2, r, g, b, a);
        RenderUtil.drawLine(matrices, buffer, x2, y2, z2, x1, y2, z2, r, g, b, a);
        RenderUtil.drawLine(matrices, buffer, x1, y2, z2, x1, y2, z1, r, g, b, a);
        // Vertical
        RenderUtil.drawLine(matrices, buffer, x1, y1, z1, x1, y2, z1, r, g, b, a);
        RenderUtil.drawLine(matrices, buffer, x2, y1, z1, x2, y2, z1, r, g, b, a);
        RenderUtil.drawLine(matrices, buffer, x2, y1, z2, x2, y2, z2, r, g, b, a);
        RenderUtil.drawLine(matrices, buffer, x1, y1, z2, x1, y2, z2, r, g, b, a);
    }

    private void updateFireflies() {
        if (fireflies.size() < 20) {
            fireflies.add(new Firefly(speed.getValue()));
        }
        fireflies.removeIf(f -> f.update(lockedTarget));
    }

    private LivingEntity getTarget() {
        if (mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity le) return le;

        Vec3d start = mc.player.getCameraPosVec(1.0f);
        Vec3d rot = mc.player.getRotationVec(1.0f);
        Vec3d end = start.add(rot.x * 6.0, rot.y * 6.0, rot.z * 6.0);

        net.minecraft.util.math.Box box = mc.player.getBoundingBox().stretch(rot.multiply(6.0)).expand(1.0);
        for (net.minecraft.entity.Entity entity : mc.world.getEntitiesByClass(LivingEntity.class, box, e -> e != mc.player)) {
            net.minecraft.util.math.Box eb = entity.getBoundingBox().expand(entity.getTargetingMargin());
            if (eb.raycast(start, end).isPresent()) return (LivingEntity) entity;
        }
        return null;
    }

    private static class Firefly {
        double x, y, z;
        double angle;
        double speed;
        double radius;
        double heightOffset;
        int life;
        int maxLife;

        Firefly(double moduleSpeed) {
            this.angle = Math.random() * Math.PI * 2;
            this.speed = (0.05 + Math.random() * 0.05) * moduleSpeed;
            this.heightOffset = (Math.random() - 0.5) * 1.5;
            this.radius = 0.5 + Math.random() * 1.0;
            this.life = 0;
            this.maxLife = 20 + (int) (Math.random() * 100);
            updatePos(1.0);
        }

        boolean update(LivingEntity base) {
            double width = base != null ? base.getWidth() : 0.5;
            double targetRadius = width * 0.6 + (this.radius * 0.3) + Math.sin(life * 0.1) * 0.1;
            this.angle += this.speed;
            this.heightOffset += Math.sin(this.angle) * 0.02;
            updatePos(targetRadius);
            this.life++;
            return this.life >= this.maxLife;
        }

        private void updatePos(double rad) {
            this.x = Math.cos(this.angle) * rad;
            this.z = Math.sin(this.angle) * rad;
            this.y = this.heightOffset;
        }
    }
}
