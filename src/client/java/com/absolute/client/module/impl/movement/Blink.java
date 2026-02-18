package com.absolute.client.module.impl.movement;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil2;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.*;
import net.minecraft.util.math.Vec3d;

import java.awt.Color;
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicBoolean;

public class Blink extends Module {
    
    private final BooleanSetting pulse = new BooleanSetting("Pulse", false);
    private final BooleanSetting autoDisable = new BooleanSetting("AutoDisable", false);
    private final NumberSetting disablePackets = new NumberSetting("DisablePackets", 100, 1, 1000, 1);
    private final NumberSetting pulsePackets = new NumberSetting("PulsePackets", 20, 1, 100, 1);
    private final BooleanSetting render = new BooleanSetting("Render", true);
    private final ModeSetting renderMode = new ModeSetting("Render Mode", "Both", "Circle", "Model", "Both");
    private final ColorSetting color = new ColorSetting("Color", new Color(218, 100, 100).getRGB());

    private OtherClientPlayerEntity blinkEntity;
    private Vec3d startPos;
    private final Queue<Packet<?>> storedPackets = new LinkedList<>();
    private final AtomicBoolean sending = new AtomicBoolean(false);

    public Blink() {
        super("Blink", "Supresses packets for a short time", Category.MOVEMENT, 0);
        addSetting(pulse);
        addSetting(autoDisable);
        addSetting(disablePackets);
        addSetting(pulsePackets);
        addSetting(render);
        addSetting(renderMode);
        addSetting(color);
    }

    @Override
    public void onEnable() {
        if (mc.player == null || mc.world == null) {
            toggle();
            return;
        }

        storedPackets.clear();
        startPos = mc.player.getPos();
        sending.set(false);

        if (render.getValue() && (renderMode.getValue().equals("Model") || renderMode.getValue().equals("Both"))) {
            blinkEntity = new OtherClientPlayerEntity(mc.world, mc.player.getGameProfile());
            blinkEntity.copyPositionAndRotation(mc.player);
            blinkEntity.setYaw(mc.player.getYaw());
            blinkEntity.setPitch(mc.player.getPitch());
            blinkEntity.bodyYaw = mc.player.bodyYaw;
            blinkEntity.headYaw = mc.player.headYaw;
            mc.world.addEntity(blinkEntity);
        }
    }

    @Override
    public void onDisable() {
        if (mc.world == null || mc.player == null) return;
        
        while (!storedPackets.isEmpty()) {
            Packet<?> packet = storedPackets.poll();
            if(packet != null) {
                mc.getNetworkHandler().sendPacket(packet);
            }
        }
        
        if (blinkEntity != null) {
            mc.world.removeEntity(blinkEntity.getId(), Entity.RemovalReason.DISCARDED);
            blinkEntity = null;
        }
    }
    
    @Override
    public void onTick() {
        if (mc.player == null) return;
        
        if (pulse.getValue() && storedPackets.size() >= pulsePackets.getValue()) {
            sendPackets();
        }
        
        if (autoDisable.getValue() && storedPackets.size() >= disablePackets.getValue()) {
            toggle();
        }
    }
    
    public boolean onSendPacket(Packet<?> packet) {
        if (mc.world == null || mc.player == null) return false;
        if (sending.get()) return false;
        
        // Don't cancel chat or some important packets
        if (packet instanceof ChatMessageC2SPacket || packet instanceof TeleportConfirmC2SPacket || packet instanceof KeepAliveC2SPacket || packet instanceof AdvancementTabC2SPacket || packet instanceof ClientStatusC2SPacket || packet instanceof CommonPongC2SPacket) {
            return false;
        }
        
        storedPackets.add(packet);
        return true; 
    }
    
    private void sendPackets() {
        if (mc.getNetworkHandler() == null) return;
        sending.set(true);
        while (!storedPackets.isEmpty()) {
            Packet<?> packet = storedPackets.poll();
            if(packet != null) {
                mc.getNetworkHandler().sendPacket(packet);
                
                // Update blink entity position if moving
                if (packet instanceof PlayerMoveC2SPacket && (renderMode.getValue().equals("Model") || renderMode.getValue().equals("Both"))) {
                     PlayerMoveC2SPacket move = (PlayerMoveC2SPacket) packet;
                     if(blinkEntity != null) {
                         double x = move.getX(blinkEntity.getX());
                         double y = move.getY(blinkEntity.getY());
                         double z = move.getZ(blinkEntity.getZ());
                         float yaw = move.getYaw(blinkEntity.getYaw());
                         float pitch = move.getPitch(blinkEntity.getPitch());
                         blinkEntity.updatePositionAndAngles(x, y, z, yaw, pitch);
                     }
                }
            }
        }
        sending.set(false);
        
        // Reset start pos for render lines
        if(mc.player != null) {
            startPos = mc.player.getPos();
            if(blinkEntity != null) {
                 blinkEntity.copyPositionAndRotation(mc.player);
            }
        }
    }
    
    @Override
    public void onRender3D(MatrixStack matrices) {
        if (mc.player == null || startPos == null || !render.getValue()) return;
        
        if (renderMode.getValue().equals("Circle") || renderMode.getValue().equals("Both")) {
             // Simply draw a line from start pos to current pos for now, circle is complex without Utils
            Vec3d currentPos = mc.player.getPos();
            
            Color c = new Color(color.getRGB());
            float r = c.getRed() / 255f;
            float g = c.getGreen() / 255f;
            float b = c.getBlue() / 255f;
            
            matrices.push();
            // Undo camera translation to draw in world space relative to camera
            Vec3d camPos = mc.gameRenderer.getCamera().getPos();
            matrices.translate(-camPos.x, -camPos.y, -camPos.z);
            
            RenderUtil2.drawLine(matrices, (float)startPos.x, (float)startPos.y + 0.1f, (float)startPos.z, 
                                 (float)currentPos.x, (float)currentPos.y + 0.1f, (float)currentPos.z, 
                                 r, g, b, 1.0f);
                                 
            matrices.pop();
        }
    }
}
