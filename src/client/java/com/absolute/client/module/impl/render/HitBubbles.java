package com.absolute.client.module.impl.render;

import com.absolute.client.event.PacketEvent;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.render.ThunderHackRenderUtil;
import com.google.common.eventbus.Subscribe;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class HitBubbles extends Module {
    
    private final NumberSetting lifeTime = new NumberSetting("LifeTime", 30, 1, 150, 1);
    private final CopyOnWriteArrayList<HitBubble> bubbles = new CopyOnWriteArrayList<>();

    public HitBubbles() {
        super("HitBubbles", "Renders bubbles when you hit entities.", Category.RENDER, 0);
        addSetting(lifeTime);
    }

    @Override
    public void onPacketSend(PacketEvent event) {
        if (event.getPacket() instanceof PlayerInteractEntityC2SPacket packet) {
             HitResult result = mc.player.raycast(4.0, mc.getRenderTickCounter().getTickDelta(false), false); // 4.0 range approx
             if (result != null && result.getType() == HitResult.Type.ENTITY) {
                 Vec3d point = result.getPos();
                 bubbles.add(new HitBubble((float) point.x, (float) point.y, (float) point.z, -mc.player.getYaw(), mc.player.getPitch(), System.currentTimeMillis()));
             } else {
                 Vec3d point = result != null ? result.getPos() : mc.player.getEyePos().add(mc.player.getRotationVec(1f).multiply(3));
                 bubbles.add(new HitBubble((float) point.x, (float) point.y, (float) point.z, -mc.player.getYaw(), mc.player.getPitch(), System.currentTimeMillis()));
             }
        }
    }

    @Override
    public void onRender3D(MatrixStack matrixStack) {
        RenderSystem.disableDepthTest();
        if (bubbles.isEmpty()) return;

        for (HitBubble b : bubbles) {
            long passedTime = System.currentTimeMillis() - b.time;
            if (passedTime > lifeTime.getValue() * 50) {
                bubbles.remove(b);
                continue;
            }
            
            matrixStack.push();
            double x = b.x - mc.getEntityRenderDispatcher().camera.getPos().getX();
            double y = b.y - mc.getEntityRenderDispatcher().camera.getPos().getY();
            double z = b.z - mc.getEntityRenderDispatcher().camera.getPos().getZ();
            
            matrixStack.translate(x, y, z);
            matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(b.yaw));
            matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(b.pitch));
            
            ThunderHackRenderUtil.drawBubble(matrixStack, -passedTime / 4f, passedTime / 1500f);
            matrixStack.pop();
        }
        
        RenderSystem.enableDepthTest();
    }

    public record HitBubble(float x, float y, float z, float yaw, float pitch, long time) {
    }
}
