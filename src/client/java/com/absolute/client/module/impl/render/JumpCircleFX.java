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
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class JumpCircleFX extends Module {

    private final ColorSetting color = new ColorSetting("Color", 0xFFFFFFFF);
    private final NumberSetting maxRadius = new NumberSetting("MaxRadius", 2.5, 1.0, 5.0, 0.1);
    private final NumberSetting speed = new NumberSetting("Speed", 0.05, 0.01, 0.2, 0.01);
    private final NumberSetting thickness = new NumberSetting("Thickness", 2.0, 0.5, 10.0, 0.5);

    private final List<Circle> circles = new ArrayList<>();
    private boolean wasOnGround = false;

    // Pre-computed sin/cos table for ring (40 segments)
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

    public JumpCircleFX() {
        super("JumpCircleFX", "Spawns expanding circles when you jump", Category.RENDER, 0);
        addSetting(color);
        addSetting(maxRadius);
        addSetting(speed);
        addSetting(thickness);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        boolean onGround = mc.player.isOnGround();
        if (wasOnGround && !onGround && mc.player.getVelocity().y > 0) {
            circles.add(new Circle(mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        }
        wasOnGround = onGround;
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (circles.isEmpty()) return;

        // Update circles
        double spd = speed.getValue();
        double maxRad = maxRadius.getValue();
        Iterator<Circle> it = circles.iterator();
        while (it.hasNext()) {
            Circle c = it.next();
            c.update(spd);
            if (c.alpha <= 0 || c.radius >= maxRad) {
                it.remove();
            }
        }
        if (circles.isEmpty()) return;

        // Direct camera API — no reflection
        Vec3d camPos = mc.gameRenderer.getCamera().getPos();

        // Single shared buffer
        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer buffer = immediate.getBuffer(RenderLayer.getLines());

        // Extract color once
        int colInt = color.getRGB();
        int r = (colInt >> 16) & 0xFF;
        int g = (colInt >> 8) & 0xFF;
        int b = colInt & 0xFF;

        for (Circle c : circles) {
            int a = (int) (c.alpha * 255.0);
            if (a <= 0) continue;

            float cx = (float) (c.x - camPos.x);
            float cy = (float) (c.y - camPos.y);
            float cz = (float) (c.z - camPos.z);
            float rad = (float) c.radius;

            // Draw ring using pre-computed table
            float prevX = COS_TABLE[0] * rad;
            float prevZ = SIN_TABLE[0] * rad;

            for (int i = 1; i <= SEGMENTS; i++) {
                float currX = COS_TABLE[i] * rad;
                float currZ = SIN_TABLE[i] * rad;

                RenderUtil.drawLine(matrices, buffer,
                        cx + prevX, cy, cz + prevZ,
                        cx + currX, cy, cz + currZ,
                        r, g, b, a);

                prevX = currX;
                prevZ = currZ;
            }
        }

        // Single flush
        immediate.draw();
    }

    @Override
    public void onDisable() {
        circles.clear();
    }

    private static class Circle {
        double x, y, z;
        double radius;
        double alpha;

        Circle(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.radius = 0;
            this.alpha = 1.0;
        }

        void update(double speed) {
            this.radius += speed;
            this.alpha -= speed / 2.0;
            if (this.alpha < 0) this.alpha = 0;
        }
    }
}
