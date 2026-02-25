package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Arrows extends Module {

    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs", false);
    private final BooleanSetting animals = new BooleanSetting("Animals", false);
    private final NumberSetting distance = new NumberSetting("Distance", 40, 10, 100, 5);
    private final NumberSetting scale = new NumberSetting("Scale", 2.0, 0.5, 5.0, 0.1);
    private final ColorSetting color = new ColorSetting("Color", 0xFF00CCFF);

    private final Map<Entity, Float> entityAlphas = new HashMap<>();

    public Arrows() {
        super("Arrows", "Shows arrows pointing to entities", Category.RENDER, 0);
        addSetting(players);
        addSetting(mobs);
        addSetting(animals);
        addSetting(distance);
        addSetting(scale);
        addSetting(color);
    }

    private boolean shouldShowArrow(Entity entity) {
        if (entity == mc.player) return false;
        if (!(entity instanceof LivingEntity)) return false;
        if (entity.distanceTo(mc.player) > distance.getValue().doubleValue()) return false;

        if (entity instanceof PlayerEntity && players.getValue()) return true;
        if (entity instanceof HostileEntity && mobs.getValue()) return true;
        if (entity instanceof PassiveEntity && animals.getValue()) return true;

        return false;
    }

    public void onRenderHud(DrawContext context) {
        if (mc.player == null || mc.world == null) return;

        try {
            // Update animations
            Set<Entity> toRemove = new HashSet<>();
            for (Map.Entry<Entity, Float> entry : entityAlphas.entrySet()) {
                Entity entity = entry.getKey();
                boolean shouldShow = entity.isAlive() && !entity.isRemoved() && shouldShowArrow(entity);
                
                float current = entry.getValue();
                if (shouldShow) {
                    entityAlphas.put(entity, Math.min(1f, current + 0.05f));
                } else {
                    float newAlpha = Math.max(0f, current - 0.05f);
                    if (newAlpha <= 0) {
                        toRemove.add(entity);
                    } else {
                        entityAlphas.put(entity, newAlpha);
                    }
                }
            }
            
            toRemove.forEach(entityAlphas::remove);

            // Add new entities
            for (Entity entity : mc.world.getEntities()) {
                if (shouldShowArrow(entity) && !entityAlphas.containsKey(entity)) {
                    entityAlphas.put(entity, 0f);
                }
            }

            if (entityAlphas.isEmpty()) return;

            MatrixStack matrices = context.getMatrices();
            int screenWidth = mc.getWindow().getScaledWidth();
            int screenHeight = mc.getWindow().getScaledHeight();

            matrices.push();
            matrices.translate(screenWidth / 2.0f, screenHeight / 2.0f, 0);

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();
            RenderSystem.enableDepthTest();

            Identifier arrowTexture = Identifier.of("absolute", "textures/arrow.png");

            int argb = color.getValue();
            int r = (argb >> 16) & 0xFF;
            int g = (argb >> 8) & 0xFF;
            int b = argb & 0xFF;

            for (Map.Entry<Entity, Float> entry : entityAlphas.entrySet()) {
                Entity entity = entry.getKey();
                float alpha = entry.getValue();

                if (alpha <= 0) continue;

                float angle = calculateAngle(entity);
                float arrowScale = scale.getValue().floatValue() * (2.0f - alpha);

                matrices.push();
                matrices.multiply(new org.joml.Quaternionf().rotationZ((float)Math.toRadians(angle)));
                matrices.translate(0, 40, 0);
                matrices.scale(arrowScale, arrowScale, 1);

                int a = (int)(alpha * 255);
                RenderSystem.setShaderColor(r / 255f, g / 255f, b / 255f, a / 255f);
                RenderSystem.setShaderTexture(0, arrowTexture);
                RenderSystem.setShader(net.minecraft.client.gl.ShaderProgramKeys.POSITION_TEX_COLOR);
                
                Matrix4f matrix = matrices.peek().getPositionMatrix();
                Tessellator tessellator = Tessellator.getInstance();
                BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
                
                buffer.vertex(matrix, -10, -10, 0).texture(0, 0).color(r, g, b, a);
                buffer.vertex(matrix, 10, -10, 0).texture(1, 0).color(r, g, b, a);
                buffer.vertex(matrix, 10, 10, 0).texture(1, 1).color(r, g, b, a);
                buffer.vertex(matrix, -10, 10, 0).texture(0, 1).color(r, g, b, a);
                
                BufferRenderer.drawWithGlobalProgram(buffer.end());
                RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
                
                matrices.pop();
            }

            matrices.pop();
            RenderSystem.disableDepthTest();
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
        } catch (Exception e) {
            // Silently catch errors
        }
    }

    private float calculateAngle(Entity entity) {
        Vec3d entityPos = entity.getPos().subtract(mc.gameRenderer.getCamera().getPos());
        double cos = MathHelper.cos((float)(mc.gameRenderer.getCamera().getYaw() * (Math.PI / 180.0)));
        double sin = MathHelper.sin((float)(mc.gameRenderer.getCamera().getYaw() * (Math.PI / 180.0)));
        double rotY = -(entityPos.z * cos - entityPos.x * sin);
        double rotX = -(entityPos.x * cos + entityPos.z * sin);
        return (float)(Math.atan2(rotY, rotX) * 180.0 / Math.PI - 90.0);
    }
}
