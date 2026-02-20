package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class Trails extends Module {

    private final ModeSetting mode = new ModeSetting("Mode", "Default", "Default", "Default2", "Points", "Particles");
    private final ModeSetting targets = new ModeSetting("Targets", "All&Self", "Self", "All&Self", "Others");
    private final ModeSetting particle = new ModeSetting("Particle", "Fire", "Fire", "Spark", "Enchant");
    private final NumberSetting maxDistance = new NumberSetting("Max Points", 60.0, 10.0, 200.0, 5.0);
    private final NumberSetting alpha = new NumberSetting("Alpha", 200.0, 0.0, 255.0, 5.0);
    private final ColorSetting color1 = new ColorSetting("Color 1", 0xFF0096FF);
    private final ColorSetting color2 = new ColorSetting("Color 2", 0xFFFF00FF);

    // Per-entity trail: entity ID → list of past positions
    private final Map<Integer, CopyOnWriteArrayList<TrailPos>> trails = new ConcurrentHashMap<>();

    public Trails() {
        super("Trails", "Draws trails behind players.", Category.RENDER, 0);
        addSetting(mode);
        addSetting(targets);
        addSetting(particle);
        addSetting(maxDistance);
        addSetting(alpha);
        addSetting(color1);
        addSetting(color2);
    }

    @Override
    public void onDisable() {
        trails.clear();
    }

    @Override
    public void onTick() {
        if (mc.world == null) { trails.clear(); return; }

        int max = maxDistance.getValue().intValue();

        // Collect eligible players
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (!shouldTrail(player)) continue;

            int id = player.getId();
            CopyOnWriteArrayList<TrailPos> pts = trails.computeIfAbsent(id, k -> new CopyOnWriteArrayList<>());

            Vec3d pos = player.getPos();
            // Only add if moved enough
            if (pts.isEmpty() || pts.get(pts.size() - 1).pos.distanceTo(pos) > 0.05) {
                pts.add(new TrailPos(pos, player.getHeight()));
            }
            // Cap size
            while (pts.size() > max) pts.remove(0);
        }

        // "Particles" mode — spawn in tick
        if (mode.getValue().equals("Particles")) {
            for (PlayerEntity player : mc.world.getPlayers()) {
                if (!shouldTrail(player)) continue;
                double yaw = Math.toRadians(player.getYaw());
                double x = player.getX();
                double y = player.getY();
                double z = player.getZ();
                switch (particle.getValue()) {
                    case "Fire" ->
                        mc.world.addParticle(ParticleTypes.LAVA, x - Math.sin(yaw) * 0.45, y + 0.1, z + Math.cos(yaw) * 0.45, 0, 0, 0);
                    case "Spark" ->
                        mc.world.addParticle(ParticleTypes.FIREWORK, x, y + 0.4, z, 0, 0, 0);
                    case "Enchant" -> {
                        for (float h = 0; h < player.getHeight() - 0.05f; h += 0.15f)
                            mc.world.addParticle(ParticleTypes.ENCHANT, x, y + h, z, 0, 0, 0);
                    }
                }
            }
        }

        // Remove trails for players no longer present / not tracked
        trails.entrySet().removeIf(e -> {
            if (mc.world.getEntityById(e.getKey()) == null) return true;
            return false;
        });
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (trails.isEmpty()) return;
        if (mode.getValue().equals("Particles")) return; // handled in onTick

        Vec3d cam = mc.gameRenderer.getCamera().getPos();

        matrices.push();
        matrices.translate(-cam.x, -cam.y, -cam.z);

        RenderSystem.enableBlend();
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_CULL_FACE);
        RenderSystem.setShader(net.minecraft.client.gl.ShaderProgramKeys.POSITION_COLOR);

        Tessellator tess = Tessellator.getInstance();
        Matrix4f mat = matrices.peek().getPositionMatrix();
        float alphaF = alpha.getValue().floatValue() / 255f;

        switch (mode.getValue()) {
            case "Default"  -> drawRibbonTrails(tess, mat, alphaF, false);
            case "Default2" -> drawRibbonTrails(tess, mat, alphaF, true);
            case "Points"   -> drawPointTrails(tess, mat, matrices, cam, alphaF);
        }

        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        RenderSystem.disableBlend();
        matrices.pop();
    }

    // ── RIBBON (Default / Default2) ──────────────────────────────────────────

    private void drawRibbonTrails(Tessellator tess, Matrix4f mat, float alphaF, boolean doubleEdge) {
        for (CopyOnWriteArrayList<TrailPos> pts : trails.values()) {
            if (pts.size() < 2) continue;

            BufferBuilder buf = tess.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
            int sz = pts.size();

            for (int i = 0; i < sz; i++) {
                TrailPos tp = pts.get(i);
                float t = (float) i / sz;               // 0 = oldest, 1 = newest
                float a = t * t * alphaF;               // fade in toward body
                int col = lerpColor(color1.getValue(), color2.getValue(), t);
                float r = ((col >> 16) & 0xFF) / 255f;
                float g = ((col >> 8)  & 0xFF) / 255f;
                float b = ( col        & 0xFF) / 255f;

                float px = (float) tp.pos.x;
                float py = (float) tp.pos.y;
                float pz = (float) tp.pos.z;
                float height = tp.height;

                buf.vertex(mat, px, py + height, pz).color(r, g, b, a);
                buf.vertex(mat, px, py,           pz).color(r, g, b, doubleEdge ? 0 : a);
            }

            BufferRenderer.drawWithGlobalProgram(buf.end());

            if (doubleEdge) {
                // Top thin edge
                BufferBuilder edgeBuf = tess.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
                for (int i = 0; i < sz; i++) {
                    TrailPos tp = pts.get(i);
                    float t = (float) i / sz;
                    float a = t * t * alphaF;
                    int col = lerpColor(color1.getValue(), color2.getValue(), t);
                    float r = ((col >> 16) & 0xFF) / 255f;
                    float g = ((col >> 8)  & 0xFF) / 255f;
                    float bv = ( col        & 0xFF) / 255f;
                    float ss = t;
                    float px = (float) tp.pos.x;
                    float py = (float) tp.pos.y;
                    float pz = (float) tp.pos.z;
                    edgeBuf.vertex(mat, px, py + tp.height,            pz).color(r, g, bv, a);
                    edgeBuf.vertex(mat, px, py + tp.height - 0.07f*ss, pz).color(r, g, bv, 0);
                }
                BufferRenderer.drawWithGlobalProgram(edgeBuf.end());

                // Bottom thin edge
                BufferBuilder edgeBuf2 = tess.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
                for (int i = 0; i < sz; i++) {
                    TrailPos tp = pts.get(i);
                    float t = (float) i / sz;
                    float a = t * t * alphaF;
                    int col = lerpColor(color1.getValue(), color2.getValue(), t);
                    float r = ((col >> 16) & 0xFF) / 255f;
                    float g = ((col >> 8)  & 0xFF) / 255f;
                    float bv = ( col        & 0xFF) / 255f;
                    float ss = t;
                    float px = (float) tp.pos.x;
                    float py = (float) tp.pos.y;
                    float pz = (float) tp.pos.z;
                    edgeBuf2.vertex(mat, px, py,            pz).color(r, g, bv, a);
                    edgeBuf2.vertex(mat, px, py + 0.07f*ss, pz).color(r, g, bv, 0);
                }
                BufferRenderer.drawWithGlobalProgram(edgeBuf2.end());
            }
        }
    }

    // ── POINTS ───────────────────────────────────────────────────────────────

    private void drawPointTrails(Tessellator tess, Matrix4f mat, MatrixStack matrices, Vec3d cam, float alphaF) {
        float camYaw   =  mc.gameRenderer.getCamera().getYaw();
        float camPitch =  mc.gameRenderer.getCamera().getPitch();

        for (CopyOnWriteArrayList<TrailPos> pts : trails.values()) {
            int sz = pts.size();
            for (int i = 0; i < sz; i++) {
                TrailPos tp = pts.get(i);
                float t = (float) i / sz;
                float a = t * t * alphaF;
                float scale = (0.5f + 0.5f * t) * 0.25f;

                int col = lerpColor(color1.getValue(), color2.getValue(), t);
                float r = ((col >> 16) & 0xFF) / 255f;
                float g = ((col >> 8)  & 0xFF) / 255f;
                float b = ( col        & 0xFF) / 255f;

                matrices.push();
                matrices.translate(tp.pos.x, tp.pos.y + tp.height * 0.5, tp.pos.z);
                matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(-camYaw));
                matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_X.rotationDegrees(camPitch));
                matrices.scale(scale, scale, scale);

                Matrix4f localMat = matrices.peek().getPositionMatrix();
                BufferBuilder buf = tess.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
                buf.vertex(localMat, -0.5f, -0.5f, 0).color(r, g, b, a);
                buf.vertex(localMat,  0.5f, -0.5f, 0).color(r, g, b, a);
                buf.vertex(localMat,  0.5f,  0.5f, 0).color(r, g, b, a);
                buf.vertex(localMat, -0.5f,  0.5f, 0).color(r, g, b, a);
                BufferRenderer.drawWithGlobalProgram(buf.end());

                matrices.pop();
            }
        }
    }

    // ── HELPERS ───────────────────────────────────────────────────────────────

    private boolean shouldTrail(PlayerEntity player) {
        boolean isSelf = player == mc.player;
        return switch (targets.getValue()) {
            case "Self"     ->  isSelf;
            case "Others"   -> !isSelf;
            case "All&Self" ->  true;
            default         ->  false;
        };
    }

    private static int lerpColor(int a, int b, float t) {
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        int r = (int)(ar + (br - ar) * t);
        int g = (int)(ag + (bg - ag) * t);
        int bv = (int)(ab + (bb - ab) * t);
        return (r << 16) | (g << 8) | bv;
    }

    private static class TrailPos {
        Vec3d pos;
        float height;
        TrailPos(Vec3d pos, float height) { this.pos = pos; this.height = height; }
    }
}
