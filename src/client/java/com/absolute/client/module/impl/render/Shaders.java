package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

public class Shaders extends Module {

    public static Shaders INSTANCE;

    private final BooleanSetting players   = new BooleanSetting("Players",   true);
    private final BooleanSetting monsters  = new BooleanSetting("Monsters",  true);
    private final BooleanSetting creatures = new BooleanSetting("Creatures", false);
    private final BooleanSetting crystals  = new BooleanSetting("Crystals",  true);
    private final BooleanSetting items     = new BooleanSetting("Items",     false);
    private final BooleanSetting tracers   = new BooleanSetting("Tracers",   false);

    private final ColorSetting playerColor   = new ColorSetting("Player Color",   0xFF00AAFF);
    private final ColorSetting monsterColor  = new ColorSetting("Monster Color",  0xFFFF3030);
    private final ColorSetting creatureColor = new ColorSetting("Creature Color", 0xFF30FF30);
    private final ColorSetting crystalColor  = new ColorSetting("Crystal Color",  0xFFFF00FF);
    private final ColorSetting itemColor     = new ColorSetting("Item Color",     0xFFFFFF00);

    public Shaders() {
        super("Shaders", "ESP: Renders entity boxes through walls.", Category.RENDER, 0);
        INSTANCE = this;
        addSetting(players);
        addSetting(playerColor);
        addSetting(monsters);
        addSetting(monsterColor);
        addSetting(creatures);
        addSetting(creatureColor);
        addSetting(crystals);
        addSetting(crystalColor);
        addSetting(items);
        addSetting(itemColor);
        addSetting(tracers);
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (mc.world == null || mc.player == null) return;

        Vec3d cam = mc.gameRenderer.getCamera().getPos();

        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer lineBuffer = immediate.getBuffer(RenderLayer.getLines());

        Vec3d forward = new Vec3d(0, 0, 1)
                .rotateX(-(float) Math.toRadians(mc.gameRenderer.getCamera().getPitch()))
                .rotateY(-(float) Math.toRadians(mc.gameRenderer.getCamera().getYaw()));

        GL11.glDisable(GL11.GL_DEPTH_TEST);

        for (Entity entity : mc.world.getEntities()) {
            if (entity == mc.player) continue;

            int argb = getColor(entity);
            if (argb == 0) continue;

            int r = (argb >> 16) & 0xFF;
            int g = (argb >> 8)  & 0xFF;
            int b =  argb        & 0xFF;

            float tickDelta = 1.0f;
            double ix = MathHelper.lerp(tickDelta, entity.lastRenderX, entity.getX());
            double iy = MathHelper.lerp(tickDelta, entity.lastRenderY, entity.getY());
            double iz = MathHelper.lerp(tickDelta, entity.lastRenderZ, entity.getZ());

            double dx = ix - cam.x;
            double dy = iy - cam.y;
            double dz = iz - cam.z;

            Box box = entity.getBoundingBox()
                    .offset(-entity.getX(), -entity.getY(), -entity.getZ())
                    .offset(dx, dy, dz);

            RenderUtil2.drawBox(matrices, lineBuffer, box, r, g, b, 255);

            if (tracers.getValue()) {
                float cx = (float)((box.minX + box.maxX) / 2.0);
                float cy = (float)((box.minY + box.maxY) / 2.0);
                float cz = (float)((box.minZ + box.maxZ) / 2.0);
                RenderUtil2.drawLine(matrices, lineBuffer,
                        (float)(forward.x * 0.1), (float)(forward.y * 0.1), (float)(forward.z * 0.1),
                        cx, cy, cz, r, g, b, 200);
            }
        }

        immediate.draw();
        GL11.glEnable(GL11.GL_DEPTH_TEST);
    }

    private int getColor(Entity entity) {
        if (entity instanceof PlayerEntity  && players.getValue())  return playerColor.getValue();
        if (entity instanceof EndCrystalEntity && crystals.getValue()) return crystalColor.getValue();
        if (entity instanceof HostileEntity  && monsters.getValue()) return monsterColor.getValue();
        if (entity instanceof PassiveEntity  && creatures.getValue()) return creatureColor.getValue();
        if (entity instanceof ItemEntity     && items.getValue())    return itemColor.getValue();
        return 0;
    }
}
