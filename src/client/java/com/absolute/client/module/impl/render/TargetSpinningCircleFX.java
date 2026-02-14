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

import java.util.ArrayDeque;
import java.util.Deque;

public class TargetSpinningCircleFX extends Module {

    private final ColorSetting color = new ColorSetting("Color", 0xFF00FFFF);
    private final NumberSetting radius = new NumberSetting("Radius", 0.7, 0.1, 2.0, 0.1);
    private final NumberSetting speed = new NumberSetting("Speed", 5.0, 0.1, 20.0, 0.1);
    private final NumberSetting thickness = new NumberSetting("Thickness", 2.0, 0.5, 10.0, 0.5);
    private final NumberSetting glowMultiplier = new NumberSetting("GlowMultiplier", 1.0, 0.1, 3.0, 0.1);

    private LivingEntity lockedTarget = null;
    private float rotationAngle = 0.0f;

    // Trail system
    private static class TrailPoint {
        double x, y, z;
        double radius;
        double angle;
        TrailPoint(double x, double y, double z, double radius, double angle) {
            this.x = x; this.y = y; this.z = z;
            this.radius = radius; this.angle = angle;
        }
    }
    private final Deque<TrailPoint> trails = new ArrayDeque<>();
    private static final int TRAIL_LENGTH = 15;

    // Pre-computed sin/cos for ring segments
    private static final int SEGMENTS = 40;
    private static final float[] COS_TABLE = new float[SEGMENTS + 1];
    private static final float[] SIN_TABLE = new float[SEGMENTS + 1];
    static {
        for (int i = 0; i <= SEGMENTS; i++) {
            double angle = (Math.PI * 2.0 / SEGMENTS) * i;
            COS_TABLE[i] = (float) Math.cos(angle);
            SIN_TABLE[i] = (float) Math.sin(angle);
        }
    }

    public TargetSpinningCircleFX() {
        super("TargetSpinningCircleFX", "Spinning circle around target", Category.RENDER, 0);
        addSetting(color);
        addSetting(radius);
        addSetting(speed);
        addSetting(thickness);
        addSetting(glowMultiplier);
    }

    @Override
    public void onEnable() {
        lockedTarget = null;
        trails.clear();
    }

    @Override
    public void onDisable() {
        lockedTarget = null;
        trails.clear();
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (mc.world == null || mc.player == null) return;

        // Target logic
        if (mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity le) {
            lockedTarget = le;
        }
        if (lockedTarget != null) {
            if (!lockedTarget.isAlive() || mc.player.distanceTo(lockedTarget) > 5.0f) {
                lockedTarget = null;
            }
        }
        if (lockedTarget == null) {
            trails.clear();
            return;
        }

        // Tick delta — direct API
        float tickDelta = 1.0f;

        // Interpolated position — direct field access
        double interpX = MathHelper.lerp(tickDelta, lockedTarget.lastRenderX, lockedTarget.getX());
        double interpY = MathHelper.lerp(tickDelta, lockedTarget.lastRenderY, lockedTarget.getY());
        double interpZ = MathHelper.lerp(tickDelta, lockedTarget.lastRenderZ, lockedTarget.getZ());

        // Animation: sine wave height
        double height = lockedTarget.getHeight();
        long time = System.currentTimeMillis();
        double cycle = (time % 2000) / 2000.0 * Math.PI * 2;
        double sine = (Math.sin(cycle) + 1.0) / 2.0;
        double animY = sine * height;

        double centerX = interpX;
        double centerY = interpY + animY;
        double centerZ = interpZ;

        // Update rotation
        rotationAngle += speed.getValue().floatValue() * tickDelta;
        rotationAngle %= 360.0f;

        // Direct camera API
        Vec3d camPos = mc.gameRenderer.getCamera().getPos();

        // Store trail
        trails.addFirst(new TrailPoint(centerX, centerY, centerZ, radius.getValue(), rotationAngle));
        while (trails.size() > TRAIL_LENGTH) trails.removeLast();

        // Single shared buffer
        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer buffer = immediate.getBuffer(RenderLayer.getLines());

        // Extract color once
        int baseColor = color.getRGB();
        int r = (baseColor >> 16) & 0xFF;
        int g = (baseColor >> 8) & 0xFF;
        int b = baseColor & 0xFF;

        if (lockedTarget.hurtTime > 0) {
            r = (int) (r * 0.6);
            g = (int) (g * 0.6);
            b = (int) (b * 0.6);
        }

        // Draw trails
        float glow = glowMultiplier.getValue().floatValue();
        int index = 0;
        for (TrailPoint p : trails) {
            float fade = 1.0f - (float) index / (float) TRAIL_LENGTH;
            int ta = (int) (255 * fade * glow);
            if (ta > 255) ta = 255;
            if (ta <= 5) { index++; continue; }

            float drawX = (float) (p.x - camPos.x);
            float drawY = (float) (p.y - camPos.y);
            float drawZ = (float) (p.z - camPos.z);

            drawRing(matrices, buffer, drawX, drawY, drawZ, (float) p.radius, (float) p.angle, r, g, b, ta);
            index++;
        }

        // Single flush
        immediate.draw();
    }

    private void drawRing(MatrixStack matrices, VertexConsumer buffer,
                           float cx, float cy, float cz, float rad, float angleDeg,
                           int r, int g, int b, int a) {
        double rotRad = Math.toRadians(angleDeg);
        float cosRot = (float) Math.cos(rotRad);
        float sinRot = (float) Math.sin(rotRad);

        // Use pre-computed table
        float prevX = COS_TABLE[0] * rad;
        float prevZ = SIN_TABLE[0] * rad;
        float pX = prevX * cosRot - prevZ * sinRot;
        float pZ = prevX * sinRot + prevZ * cosRot;

        for (int i = 1; i <= SEGMENTS; i++) {
            float relX = COS_TABLE[i] * rad;
            float relZ = SIN_TABLE[i] * rad;
            float currX = relX * cosRot - relZ * sinRot;
            float currZ = relX * sinRot + relZ * cosRot;

            RenderUtil.drawLine(matrices, buffer,
                    cx + pX, cy, cz + pZ,
                    cx + currX, cy, cz + currZ,
                    r, g, b, a);

            pX = currX;
            pZ = currZ;
        }
    }
}
