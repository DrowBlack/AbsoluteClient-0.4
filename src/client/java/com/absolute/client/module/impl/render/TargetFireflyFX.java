package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.util.RenderUtil2;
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

    private final ModeSetting symbol = new ModeSetting("Symbol", "Cube", "Cube", "Crystal", "Dot", "StarLine", "Plus", "Heart", "Star", "Firefly");
    private final ColorSetting color = new ColorSetting("Color", 0xFFFFAA00);
    private final NumberSetting speed = new NumberSetting("Speed", 1.0, 0.1, 5.0, 0.1);
    private final NumberSetting size = new NumberSetting("Size", 0.1, 0.05, 0.5, 0.01);
    private final NumberSetting count = new NumberSetting("Count", 20, 5, 50, 1);
    private final NumberSetting opacity = new NumberSetting("Opacity", 255, 50, 255, 5);
    private final BooleanSetting rainbow = new BooleanSetting("Rainbow", false);

    private LivingEntity lockedTarget = null;
    private final List<Firefly> fireflies = new ArrayList<>();

    public TargetFireflyFX() {
        super("TargetFireflyFX", "Renders fireflies around the target.", Category.RENDER, 0);
        addSetting(symbol);
        addSetting(color);
        addSetting(speed);
        addSetting(size);
        addSetting(count);
        addSetting(opacity);
        addSetting(rainbow);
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

        // Single shared buffer for lines (only used if not texture mode)
        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer buffer = null;

        String symbolType = symbol.getValue();
        boolean isTextureMode = symbolType.equals("Heart") || symbolType.equals("Star") || symbolType.equals("Firefly");
        
        if (!isTextureMode) {
             buffer = immediate.getBuffer(RenderLayer.getLines());
        }

        // Extract color once
        int colInt = color.getRGB();
        int baseR = (colInt >> 16) & 0xFF;
        int baseG = (colInt >> 8) & 0xFF;
        int baseB = colInt & 0xFF;
        int alpha = opacity.getValue().intValue();

        float s = (float) (size.getValue() * 1.0); // Size multiplier

        for (int i = 0; i < fireflies.size(); i++) {
            Firefly f = fireflies.get(i);
            float fx = (float) (entityX + f.x);
            float fy = (float) (entityY + f.y);
            float fz = (float) (entityZ + f.z);

            // Rainbow mode
            java.awt.Color c = new java.awt.Color(baseR, baseG, baseB, alpha);
            int r = baseR, g = baseG, b = baseB;
            
            if (rainbow.getValue()) {
                float hue = (System.currentTimeMillis() % 3600) / 3600.0f + (i / (float) fireflies.size());
                if (hue > 1.0f) hue -= 1.0f;
                int rgb = java.awt.Color.HSBtoRGB(hue, 1.0f, 1.0f);
                c = new java.awt.Color(rgb);
                r = c.getRed();
                g = c.getGreen();
                b = c.getBlue();
            }

            matrices.push();
            matrices.translate(fx, fy, fz);

            if (isTextureMode) {
                // Face camera
                matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(-mc.gameRenderer.getCamera().getYaw()));
                matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_X.rotationDegrees(mc.gameRenderer.getCamera().getPitch()));
                
                // Render texture
                 if (symbolType.equals("Heart")) {
                    com.absolute.client.util.render.ThunderHackRenderUtil.drawHeart(matrices, c, s * 0.5f);
                } else if (symbolType.equals("Star")) {
                    com.absolute.client.util.render.ThunderHackRenderUtil.drawStar(matrices, c, s * 0.5f);
                } else if (symbolType.equals("Firefly")) {
                    com.absolute.client.util.render.ThunderHackRenderUtil.drawBloom(matrices, c, s * 0.5f); // Reusing bloom/firefly texture
                }
            } else {
                 // Geometric lines - need to translate back effectively or adjust draw methods?
                 // Existing draw methods take absolute coordinates mostly, or relative to matrices?
                 // The existing code calculated fx, fy, fz and passed them to draw...
                 // But now I translated matrices to fx, fy, fz.
                 // So I should pass 0,0,0 to draw methods if I want to use matrix translation?
                 // OR revert matrix usage for lines. 
                 
                 // Existing draw methods like drawCubeLines use RenderUtil.drawLine passed matrices.
                 // RenderUtil.drawLine usually uses matrices.peek().getPositionMatrix().
                 // If I translated matrices, I can pass 0,0,0.
                 
                 // Let's look at drawCubeLines: it takes cx, cy, cz.
                 // If I pass 0,0,0 it will draw around 0,0,0 which is now fx, fy, fz in world.
                 // This seems correct and cleaner.
                 matrices.pop(); // Pop before drawing lines because existing methods likely expect to handle pos?
                 // Actually the existing code didn't push/pop per particle. 
                 // It just looped and called draw...(fx, fy, fz...)
                 
                 // So for lines, I should NOT push/pop and just call existing methods with fx, fy, fz.
                 // But wait, my code above pushes.
                 
                 // Let's restructure loop slightly.
            }
            
            if (!isTextureMode) {
                 drawSymbolGeometric(matrices, buffer, symbolType, fx, fy, fz, (float)(size.getValue() * 0.2), r, g, b, alpha);
            } else {
                 matrices.pop(); // Pop only if we pushed (for texture mode)
            }
        }

        if (!isTextureMode) {
             immediate.draw();
        }
    }



    private void drawSymbolGeometric(MatrixStack matrices, VertexConsumer buffer, String symbolType, float fx, float fy, float fz, float s, int r, int g, int b, int alpha) {
        switch (symbolType) {
            case "Crystal":
                drawCrystal(matrices, buffer, fx, fy, fz, s, r, g, b, alpha);
                break;
            case "Dot":
                drawDot(matrices, buffer, fx, fy, fz, s, r, g, b, alpha);
                break;
            case "StarLine":
                drawStar(matrices, buffer, fx, fy, fz, s, r, g, b, alpha);
                break;
            case "Plus":
                drawPlus(matrices, buffer, fx, fy, fz, s, r, g, b, alpha);
                break;
            default: // Cube
                drawCubeLines(matrices, buffer, fx, fy, fz, s, r, g, b, alpha);
                break;
        }
    }

    private void drawCubeLines(MatrixStack matrices, VertexConsumer buffer,
                                float cx, float cy, float cz, float s,
                                int r, int g, int b, int a) {
        float x1 = cx - s, y1 = cy - s, z1 = cz - s;
        float x2 = cx + s, y2 = cy + s, z2 = cz + s;

        // Bottom
        RenderUtil2.drawLine(matrices, buffer, x1, y1, z1, x2, y1, z1, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, x2, y1, z1, x2, y1, z2, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, x2, y1, z2, x1, y1, z2, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, x1, y1, z2, x1, y1, z1, r, g, b, a);
        // Top
        RenderUtil2.drawLine(matrices, buffer, x1, y2, z1, x2, y2, z1, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, x2, y2, z1, x2, y2, z2, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, x2, y2, z2, x1, y2, z2, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, x1, y2, z2, x1, y2, z1, r, g, b, a);
        // Vertical
        RenderUtil2.drawLine(matrices, buffer, x1, y1, z1, x1, y2, z1, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, x2, y1, z1, x2, y2, z1, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, x2, y1, z2, x2, y2, z2, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, x1, y1, z2, x1, y2, z2, r, g, b, a);
    }

    /**
     * Kristal şekli - elmas/kristal görünümü
     */
    private void drawCrystal(MatrixStack matrices, VertexConsumer buffer,
                            float cx, float cy, float cz, float s,
                            int r, int g, int b, int a) {
        float top = cy + s * 2;
        float bottom = cy - s * 2;
        float mid = cy;
        
        // Üst piramit (4 kenar)
        RenderUtil2.drawLine(matrices, buffer, cx + s, mid, cz, cx, top, cz, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, cx, mid, cz + s, cx, top, cz, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, cx - s, mid, cz, cx, top, cz, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, cx, mid, cz - s, cx, top, cz, r, g, b, a);
        
        // Alt piramit (4 kenar)
        RenderUtil2.drawLine(matrices, buffer, cx + s, mid, cz, cx, bottom, cz, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, cx, mid, cz + s, cx, bottom, cz, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, cx - s, mid, cz, cx, bottom, cz, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, cx, mid, cz - s, cx, bottom, cz, r, g, b, a);
        
        // Orta kare
        RenderUtil2.drawLine(matrices, buffer, cx + s, mid, cz, cx, mid, cz + s, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, cx, mid, cz + s, cx - s, mid, cz, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, cx - s, mid, cz, cx, mid, cz - s, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, cx, mid, cz - s, cx + s, mid, cz, r, g, b, a);
    }

    /**
     * Nokta - küçük X işareti
     */
    private void drawDot(MatrixStack matrices, VertexConsumer buffer,
                        float cx, float cy, float cz, float s,
                        int r, int g, int b, int a) {
        // Çapraz çizgiler (X şekli)
        RenderUtil2.drawLine(matrices, buffer, cx - s, cy - s, cz - s, cx + s, cy + s, cz + s, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, cx + s, cy - s, cz - s, cx - s, cy + s, cz + s, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, cx - s, cy - s, cz + s, cx + s, cy + s, cz - s, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, cx + s, cy - s, cz + s, cx - s, cy + s, cz - s, r, g, b, a);
    }

    /**
     * Yıldız - 3D yıldız şekli
     */
    private void drawStar(MatrixStack matrices, VertexConsumer buffer,
                         float cx, float cy, float cz, float s,
                         int r, int g, int b, int a) {
        float outer = s * 2;
        float inner = s * 0.7f;
        
        // 8 noktalı yıldız (4 ana yön + 4 çapraz)
        // Ana yönler
        RenderUtil2.drawLine(matrices, buffer, cx, cy, cz, cx + outer, cy, cz, r, g, b, a); // Sağ
        RenderUtil2.drawLine(matrices, buffer, cx, cy, cz, cx - outer, cy, cz, r, g, b, a); // Sol
        RenderUtil2.drawLine(matrices, buffer, cx, cy, cz, cx, cy + outer, cz, r, g, b, a); // Yukarı
        RenderUtil2.drawLine(matrices, buffer, cx, cy, cz, cx, cy - outer, cz, r, g, b, a); // Aşağı
        RenderUtil2.drawLine(matrices, buffer, cx, cy, cz, cx, cy, cz + outer, r, g, b, a); // İleri
        RenderUtil2.drawLine(matrices, buffer, cx, cy, cz, cx, cy, cz - outer, r, g, b, a); // Geri
        
        // Çapraz yönler (daha kısa)
        RenderUtil2.drawLine(matrices, buffer, cx, cy, cz, cx + inner, cy + inner, cz, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, cx, cy, cz, cx - inner, cy + inner, cz, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, cx, cy, cz, cx + inner, cy - inner, cz, r, g, b, a);
        RenderUtil2.drawLine(matrices, buffer, cx, cy, cz, cx - inner, cy - inner, cz, r, g, b, a);
    }

    /**
     * Plus - artı işareti (3 eksen)
     */
    private void drawPlus(MatrixStack matrices, VertexConsumer buffer,
                         float cx, float cy, float cz, float s,
                         int r, int g, int b, int a) {
        float len = s * 2;
        
        // X ekseni
        RenderUtil2.drawLine(matrices, buffer, cx - len, cy, cz, cx + len, cy, cz, r, g, b, a);
        // Y ekseni
        RenderUtil2.drawLine(matrices, buffer, cx, cy - len, cz, cx, cy + len, cz, r, g, b, a);
        // Z ekseni
        RenderUtil2.drawLine(matrices, buffer, cx, cy, cz - len, cx, cy, cz + len, r, g, b, a);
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
