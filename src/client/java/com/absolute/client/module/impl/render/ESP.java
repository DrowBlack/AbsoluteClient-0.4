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
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class ESP extends Module {
    public static ESP INSTANCE;

    private final BooleanSetting showPlayers = new BooleanSetting("Players", true);
    private final BooleanSetting showHostileMobs = new BooleanSetting("Hostile Mobs", true);
    private final BooleanSetting showPassiveMobs = new BooleanSetting("Passive Mobs", true);

    private final ColorSetting playerColor = new ColorSetting("Player Color", 0xFFFF0000);
    private final ColorSetting hostileMobColor = new ColorSetting("Hostile Color", 0xFFFF8800);
    private final ColorSetting passiveMobColor = new ColorSetting("Passive Color", 0xFF00FF00);

    public ESP() {
        super("ESP", "Renders bounding boxes around entities", Category.RENDER, GLFW.GLFW_KEY_UNKNOWN);
        INSTANCE = this;

        addSetting(showPlayers);
        addSetting(showHostileMobs);
        addSetting(showPassiveMobs);
        addSetting(playerColor);
        addSetting(hostileMobColor);
        addSetting(passiveMobColor);
    }

    public BooleanSetting getShowPlayers() { return showPlayers; }
    public BooleanSetting getShowHostileMobs() { return showHostileMobs; }
    public BooleanSetting getShowPassiveMobs() { return showPassiveMobs; }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (mc.world == null || mc.player == null) return;

        Vec3d cameraPos = mc.gameRenderer.getCamera().getPos();

        // Single shared buffer for all entities
        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer buffer = immediate.getBuffer(RenderLayer.getLines());

        float tickDelta = 1.0f;

        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player) continue;

            int color = 0;
            if (entity instanceof PlayerEntity && showPlayers.getValue()) {
                color = playerColor.getValue();
            } else if (entity instanceof Monster && showHostileMobs.getValue()) {
                color = hostileMobColor.getValue();
            } else if (entity instanceof PassiveEntity && showPassiveMobs.getValue()) {
                color = passiveMobColor.getValue();
            }

            if (color == 0) continue;

            // Inline ARGB extraction — no float conversion overhead
            int r = (color >> 16) & 0xFF;
            int g = (color >> 8) & 0xFF;
            int b = color & 0xFF;
            int a = (color >> 24) & 0xFF;
            if (a == 0) a = 255;

            // Interpolated position
            double ix = MathHelper.lerp(tickDelta, entity.lastRenderX, entity.getX());
            double iy = MathHelper.lerp(tickDelta, entity.lastRenderY, entity.getY());
            double iz = MathHelper.lerp(tickDelta, entity.lastRenderZ, entity.getZ());

            Box box = entity.getBoundingBox()
                    .offset(-entity.getX(), -entity.getY(), -entity.getZ())
                    .offset(ix - cameraPos.x, iy - cameraPos.y, iz - cameraPos.z);

            RenderUtil.drawBox(matrices, buffer, box, r, g, b, a);
        }

        // Single flush
        immediate.draw();
    }
}
