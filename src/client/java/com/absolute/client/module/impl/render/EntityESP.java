package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class EntityESP extends Module {

    private final BooleanSetting players = new BooleanSetting("Players", true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs", true);
    private final BooleanSetting animals = new BooleanSetting("Animals", true);
    private final BooleanSetting items = new BooleanSetting("Items", true);
    private final BooleanSetting tracers = new BooleanSetting("Tracers", false);
    private final ColorSetting color = new ColorSetting("Color", 0xFFFFFFFF);

    public EntityESP() {
        super("EntityESP", "Highlights entities through walls", Category.RENDER, 0);
        addSetting(players);
        addSetting(mobs);
        addSetting(animals);
        addSetting(items);
        addSetting(tracers);
        addSetting(color);
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (mc.world == null || mc.player == null) return;

        // Direct API — no reflection
        Vec3d cameraPos = mc.gameRenderer.getCamera().getPos();

        // Single shared buffer for ALL entities — massive perf win
        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer buffer = immediate.getBuffer(RenderLayer.getLines());

        // Extract ARGB once — no java.awt.Color allocation
        int argb = color.getValue();
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        int a = (argb >> 24) & 0xFF;
        if (a == 0) a = 255;

        // Tick delta for interpolation
        float tickDelta = 1.0f;

        // Tracer start point
        Vec3d forward = new Vec3d(0, 0, 1)
                .rotateX(-(float) Math.toRadians(mc.gameRenderer.getCamera().getPitch()))
                .rotateY(-(float) Math.toRadians(mc.gameRenderer.getCamera().getYaw()));
        float startX = (float) (forward.x * 0.1);
        float startY = (float) (forward.y * 0.1);
        float startZ = (float) (forward.z * 0.1);

        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player) continue;

            boolean shouldRender = false;
            if (entity instanceof PlayerEntity && players.getValue()) shouldRender = true;
            else if (entity instanceof MobEntity && mobs.getValue()) shouldRender = true;
            else if (entity instanceof AnimalEntity && animals.getValue()) shouldRender = true;
            else if (entity instanceof ItemEntity && items.getValue()) shouldRender = true;

            if (!shouldRender) continue;

            // Interpolated position — direct field access, no reflection
            double interpX = MathHelper.lerp(tickDelta, entity.lastRenderX, entity.getX());
            double interpY = MathHelper.lerp(tickDelta, entity.lastRenderY, entity.getY());
            double interpZ = MathHelper.lerp(tickDelta, entity.lastRenderZ, entity.getZ());

            double x = interpX - cameraPos.x;
            double y = interpY - cameraPos.y;
            double z = interpZ - cameraPos.z;

            Box box = entity.getBoundingBox()
                    .offset(-entity.getX(), -entity.getY(), -entity.getZ())
                    .offset(x, y, z);

            RenderUtil.drawBox(matrices, buffer, box, r, g, b, a);

            if (tracers.getValue()) {
                float centerX = (float) ((box.minX + box.maxX) / 2.0);
                float centerY = (float) ((box.minY + box.maxY) / 2.0);
                float centerZ = (float) ((box.minZ + box.maxZ) / 2.0);
                RenderUtil.drawLine(matrices, buffer,
                        startX, startY, startZ,
                        centerX, centerY, centerZ,
                        r, g, b, a);
            }
        }

        // Single flush for ALL entities
        immediate.draw();
    }
}
