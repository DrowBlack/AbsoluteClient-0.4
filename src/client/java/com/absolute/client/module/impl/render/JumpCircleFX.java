package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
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

    private final ModeSetting colorMode = new ModeSetting("Color Mode", "Static", "Static", "RGB Chroma", "Gradient");
    private final ColorSetting color = new ColorSetting("Color", 0xFFFF00FF);
    private final ColorSetting gradientColor = new ColorSetting("Gradient Color", 0xFF00FFFF);
    private final NumberSetting maxRadius = new NumberSetting("Max Radius", 3.0, 1.0, 10.0, 0.1);
    private final NumberSetting speed = new NumberSetting("Speed", 0.08, 0.01, 0.3, 0.01);
    private final NumberSetting thickness = new NumberSetting("Thickness", 4.0, 1.0, 15.0, 0.5);
    private final NumberSetting opacity = new NumberSetting("Opacity", 255, 50, 255, 5);
    private final NumberSetting glowLayers = new NumberSetting("Glow Layers", 3.0, 1.0, 10.0, 1.0);
    private final NumberSetting segments = new NumberSetting("Segments", 60, 20, 120, 5);
    private final BooleanSetting fadeOut = new BooleanSetting("Fade Out", true);
    private final BooleanSetting pulse = new BooleanSetting("Pulse", false);

    private final List<Circle> circles = new ArrayList<>();
    private boolean wasOnGround = false;

    public JumpCircleFX() {
        super("JumpCircleFX", "Spawns expanding circles when you jump", Category.RENDER, 0);
        addSetting(colorMode);
        addSetting(color);
        addSetting(gradientColor);
        addSetting(maxRadius);
        addSetting(speed);
        addSetting(thickness);
        addSetting(opacity);
        addSetting(glowLayers);
        addSetting(segments);
        addSetting(fadeOut);
        addSetting(pulse);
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

        // Camera position
        Vec3d camPos = mc.gameRenderer.getCamera().getPos();

        // Buffer
        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer buffer = immediate.getBuffer(RenderLayer.getLines());

        int segs = segments.getValue().intValue();
        int layers = glowLayers.getValue().intValue();
        float thick = thickness.getValue().floatValue();

        for (Circle c : circles) {
            // Calculate alpha
            float alpha = fadeOut.getValue() ? (float) c.alpha : 1.0f;
            if (pulse.getValue()) {
                alpha *= (float) (0.7 + 0.3 * Math.sin(System.currentTimeMillis() / 200.0));
            }
            alpha *= (opacity.getValue().floatValue() / 255.0f);
            
            if (alpha <= 0) continue;

            float cx = (float) (c.x - camPos.x);
            float cy = (float) (c.y - camPos.y);
            float cz = (float) (c.z - camPos.z);
            float rad = (float) c.radius;

            // Draw multiple layers for glow effect
            for (int layer = 0; layer < layers; layer++) {
                float layerAlpha = alpha * (1.0f - (layer / (float) layers) * 0.7f);
                float layerThickness = thick + (layer * 0.5f);
                float layerRadius = rad + (layer * 0.02f);
                
                int a = (int) (layerAlpha * 255);
                if (a <= 0) continue;

                // Get color for this segment
                drawCircle(matrices, buffer, cx, cy, cz, layerRadius, segs, layerThickness, a, c.radius / maxRad);
            }
        }

        immediate.draw();
    }

    private void drawCircle(MatrixStack matrices, VertexConsumer buffer, 
                           float cx, float cy, float cz, float radius, int segments,
                           float thickness, int alpha, double progress) {
        String mode = colorMode.getValue();
        
        // Pre-calculate angle step
        float angleStep = (float) (Math.PI * 2.0 / segments);
        
        // Draw thick circle
        for (int t = 0; t < (int) thickness; t++) {
            float offset = (t - thickness / 2.0f) * 0.002f;
            
            for (int i = 0; i < segments; i++) {
                float angle1 = angleStep * i;
                float angle2 = angleStep * (i + 1);
                
                float x1 = (float) Math.cos(angle1) * radius;
                float z1 = (float) Math.sin(angle1) * radius;
                float x2 = (float) Math.cos(angle2) * radius;
                float z2 = (float) Math.sin(angle2) * radius;
                
                // Get color based on mode
                int[] color1 = getColor(mode, i / (float) segments, progress);
                int[] color2 = getColor(mode, (i + 1) / (float) segments, progress);
                
                // Draw line segment
                drawLineSegment(matrices, buffer, 
                    cx + x1, cy + offset, cz + z1, color1[0], color1[1], color1[2], alpha,
                    cx + x2, cy + offset, cz + z2, color2[0], color2[1], color2[2], alpha);
            }
        }
    }

    private int[] getColor(String mode, float segmentProgress, double circleProgress) {
        int baseCol = color.getRGB();
        int gradCol = gradientColor.getRGB();
        
        switch (mode) {
            case "RGB Chroma": {
                float hue = (System.currentTimeMillis() % 3600) / 3600.0f + segmentProgress;
                if (hue > 1.0f) hue -= 1.0f;
                int rgb = java.awt.Color.HSBtoRGB(hue, 1.0f, 1.0f);
                return new int[]{(rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF};
            }
            case "Gradient": {
                int r1 = (baseCol >> 16) & 0xFF;
                int g1 = (baseCol >> 8) & 0xFF;
                int b1 = baseCol & 0xFF;
                
                int r2 = (gradCol >> 16) & 0xFF;
                int g2 = (gradCol >> 8) & 0xFF;
                int b2 = gradCol & 0xFF;
                
                float t = segmentProgress;
                int r = (int) (r1 + (r2 - r1) * t);
                int g = (int) (g1 + (g2 - g1) * t);
                int b = (int) (b1 + (b2 - b1) * t);
                
                return new int[]{r, g, b};
            }
            default: // Static
                return new int[]{(baseCol >> 16) & 0xFF, (baseCol >> 8) & 0xFF, baseCol & 0xFF};
        }
    }

    private void drawLineSegment(MatrixStack matrices, VertexConsumer buffer,
                                 float x1, float y1, float z1, int r1, int g1, int b1, int a1,
                                 float x2, float y2, float z2, int r2, int g2, int b2, int a2) {
        RenderUtil.drawLine(matrices, buffer, x1, y1, z1, x2, y2, z2, r1, g1, b1, a1);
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
