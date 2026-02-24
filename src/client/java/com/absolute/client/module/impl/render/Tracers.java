package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class Tracers extends Module {

    private final ColorSetting color = new ColorSetting("Color", 0xFF00FF00);
    private final NumberSetting width = new NumberSetting("Width", 1.0, 0.1, 5.0, 0.1);

    public Tracers() {
        super("Tracers", "Draws lines to players", Category.RENDER, 0);
        addSetting(color);
        addSetting(width);
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (mc.world == null || mc.player == null) return;

        Vec3d cameraPos = mc.gameRenderer.getCamera().getPos();
        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer buffer = immediate.getBuffer(RenderLayer.getLines());

        // Tracer start offset
        Vec3d forward = new Vec3d(0, 0, 1)
                .rotateX(-(float) Math.toRadians(mc.gameRenderer.getCamera().getPitch()))
                .rotateY(-(float) Math.toRadians(mc.gameRenderer.getCamera().getYaw()));
        float startX = (float) (forward.x * 0.1);
        float startY = (float) (forward.y * 0.1);
        float startZ = (float) (forward.z * 0.1);

        // Extract ARGB once — no new Color()
        int argb = color.getValue();
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        int a = (argb >> 24) & 0xFF;
        if (a == 0) a = 255;

        float tickDelta = 1.0f;

        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof PlayerEntity) || entity == mc.player) continue;

            // Interpolated position
            double x = MathHelper.lerp(tickDelta, entity.lastRenderX, entity.getX()) - cameraPos.x;
            double y = MathHelper.lerp(tickDelta, entity.lastRenderY, entity.getY()) - cameraPos.y + entity.getHeight() / 2.0;
            double z = MathHelper.lerp(tickDelta, entity.lastRenderZ, entity.getZ()) - cameraPos.z;

            // Batched draw — uses shared buffer
            RenderUtil2.drawLine(matrices, buffer,
                    startX, startY, startZ,
                    (float) x, (float) y, (float) z,
                    r, g, b, a);
        }

        // Single flush
        immediate.draw();
    }
}
