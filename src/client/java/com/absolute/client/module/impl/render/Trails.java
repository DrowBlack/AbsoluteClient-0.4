package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.util.math.Vec3d;

import java.awt.Color;
import java.util.*;

public class Trails extends Module {

    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting pearls = new BooleanSetting("Pearls", true);
    private final BooleanSetting arrows = new BooleanSetting("Arrows", true);
    private final ColorSetting color = new ColorSetting("Color", new Color(0, 255, 0).getRGB());
    private final NumberSetting lineWidth = new NumberSetting("Width", 1.5, 0.1, 5.0, 0.1);
    private final NumberSetting lifeTime = new NumberSetting("LifeTime", 1000, 100, 5000, 100);

    // Map to store trails: Entity ID -> List of Trail Points
    private final java.util.Map<Integer, List<TrailPoint>> trailMap = new java.util.concurrent.ConcurrentHashMap<>();

    public Trails() {
        super("Trails", "Draws trails behind entities", Category.RENDER, 0);
        addSetting(players);
        addSetting(pearls);
        addSetting(arrows);
        addSetting(color);
        addSetting(lineWidth);
        addSetting(lifeTime);
    }

    private static class TrailPoint {
        Vec3d position;
        long time;

        public TrailPoint(Vec3d position) {
            this.position = position;
            this.time = System.currentTimeMillis();
        }
    }

    @Override
    public void onTick() {
        if (mc.world == null) {
            trailMap.clear();
            return;
        }

        // Clean up invalid entities or old trails
        trailMap.entrySet().removeIf(entry -> mc.world.getEntityById(entry.getKey()) == null && isTrailExpired(entry.getValue()));

        for (Entity entity : mc.world.getEntities()) {
            boolean shouldTrack = false;

            if (entity instanceof PlayerEntity && players.getValue() && entity != mc.player) shouldTrack = true;
            else if (entity instanceof EnderPearlEntity && pearls.getValue()) shouldTrack = true;
            else if (entity instanceof ArrowEntity && arrows.getValue()) shouldTrack = true;
            else if (entity == mc.player && players.getValue()) shouldTrack = true; // Track self too if enabled

            if (shouldTrack) {
                List<TrailPoint> points = trailMap.computeIfAbsent(entity.getId(), k -> new java.util.concurrent.CopyOnWriteArrayList<>());
                
                // Add new point if moved significantly
                Vec3d pos = entity.getPos();
                if (points.isEmpty() || points.get(points.size() - 1).position.distanceTo(pos) > 0.1) {
                    points.add(new TrailPoint(pos));
                }
                
                // Remove old points
                long limit = lifeTime.getValue().longValue();
                points.removeIf(p -> System.currentTimeMillis() - p.time > limit);
            }
        }
    }
    
    private boolean isTrailExpired(List<TrailPoint> points) {
        if(points.isEmpty()) return true;
        long limit = lifeTime.getValue().longValue();
        return System.currentTimeMillis() - points.get(points.size() - 1).time > limit;
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (trailMap.isEmpty()) return;
        
        matrices.push();
        Vec3d camPos = mc.gameRenderer.getCamera().getPos();
        matrices.translate(-camPos.x, -camPos.y, -camPos.z);

        Color c = new Color(color.getRGB());
        float r = c.getRed() / 255f;
        float g = c.getGreen() / 255f;
        float b = c.getBlue() / 255f;
        
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        com.mojang.blaze3d.systems.RenderSystem.disableDepthTest();
        // com.mojang.blaze3d.systems.RenderSystem.disableTexture();
        com.mojang.blaze3d.systems.RenderSystem.lineWidth(lineWidth.getValue().floatValue());
        
        // Check if we have anything valid to draw first
        boolean hasPoints = false;
        for (List<TrailPoint> points : trailMap.values()) {
            if (points.size() >= 2) {
                hasPoints = true;
                break;
            }
        }
        
        if (!hasPoints) {
            matrices.pop();
            return;
        }

        // Using Tesselator for strip
        net.minecraft.client.render.Tessellator tessellator = net.minecraft.client.render.Tessellator.getInstance();
        net.minecraft.client.render.BufferBuilder buffer = tessellator.begin(net.minecraft.client.render.VertexFormat.DrawMode.LINES, net.minecraft.client.render.VertexFormats.POSITION_COLOR);
        
        com.mojang.blaze3d.systems.RenderSystem.setShader(net.minecraft.client.gl.ShaderProgramKeys.POSITION_COLOR);
        
        org.joml.Matrix4f matrix = matrices.peek().getPositionMatrix();
        
        // We render each trail as a separate strip
        // Note: Global buffer building like this for multiple strips is tricky with DEBUG_LINE_STRIP as it connects them.
        // We should draw per entity.
        
        // Ideally reuse DrawContext or RenderUtil2 line batching, but for strips:
        
        for (List<TrailPoint> points : trailMap.values()) {
             if (points.size() < 2) continue;
             
             // To properly fade, we might need individual segments (LINES) instead of STRIP
             // Let's use LINES for gradient alpha support
             
             for (int i = 0; i < points.size() - 1; i++) {
                 TrailPoint p1 = points.get(i);
                 TrailPoint p2 = points.get(i + 1);
                 
                 float age1 = (float)(System.currentTimeMillis() - p1.time) / lifeTime.getValue().floatValue();
                 float age2 = (float)(System.currentTimeMillis() - p2.time) / lifeTime.getValue().floatValue();
                 
                 float alpha1 = Math.max(0, 1.0f - age1);
                 float alpha2 = Math.max(0, 1.0f - age2);
                 
                 buffer.vertex(matrix, (float)p1.position.x, (float)p1.position.y + 0.1f, (float)p1.position.z).color(r, g, b, alpha1);
                 buffer.vertex(matrix, (float)p2.position.x, (float)p2.position.y + 0.1f, (float)p2.position.z).color(r, g, b, alpha2);
             }
        }

        net.minecraft.client.render.BufferRenderer.drawWithGlobalProgram(buffer.end());

        // com.mojang.blaze3d.systems.RenderSystem.enableTexture();
        com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
        com.mojang.blaze3d.systems.RenderSystem.disableBlend();
        matrices.pop();
    }
}
