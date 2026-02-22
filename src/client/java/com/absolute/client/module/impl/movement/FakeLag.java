package com.absolute.client.module.impl.movement;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.login.LoginHelloC2SPacket;
import net.minecraft.network.packet.c2s.login.LoginKeyC2SPacket;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.Deque;

public class FakeLag extends Module {

    private final NumberSetting delay = new NumberSetting("Delay (ms)", 500, 100, 5000, 50);
    private final ColorSetting fillColor = new ColorSetting("Fill Color", new Color(0, 255, 255, 100).getRGB());
    private final ColorSetting borderColor = new ColorSetting("Border Color", new Color(255, 255, 255, 200).getRGB());
    
    private final Deque<Packet<?>> packetQueue = new ArrayDeque<>();
    
    public static final ThreadLocal<Boolean> IS_FLUSHING = ThreadLocal.withInitial(() -> false);
    
    private Vec3d frozenPos;
    private Box frozenBox;
    private long lastFlushTime = 0;

    public FakeLag() {
        super("FakeLag", "Chokes packets to simulate lag (Blink)", Category.MOVEMENT, 0);
        addSetting(delay);
        addSetting(fillColor);
        addSetting(borderColor);
    }

    @Override
    public void onEnable() {
        synchronized (packetQueue) {
            packetQueue.clear();
        }
        capturePosition();
        lastFlushTime = System.currentTimeMillis();
    }

    @Override
    public void onDisable() {
        flushPackets();
        frozenPos = null;
        frozenBox = null;
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        
        if (System.currentTimeMillis() - lastFlushTime > delay.getValue().doubleValue()) {
            flushPackets();
            capturePosition();
        }
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (frozenPos == null || frozenBox == null || mc.player == null) return;

        double camX = mc.gameRenderer.getCamera().getPos().x;
        double camY = mc.gameRenderer.getCamera().getPos().y;
        double camZ = mc.gameRenderer.getCamera().getPos().z;

        // Calculate relative position
        double x = frozenPos.x - camX;
        double y = frozenPos.y - camY;
        double z = frozenPos.z - camZ;
        
        matrices.push();
        matrices.translate(x, y, z);

        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        
        Box localBox = frozenBox.offset(-frozenPos.x, -frozenPos.y, -frozenPos.z);
        
        // 1. Draw Outline (Border) - Fill is disabled due to missing mappings for Translucent Layer
        Color border = new Color(borderColor.getValue(), true);
        if (border.getAlpha() > 0) {
            // Use Lines layer for the outline - verified working in RenderUtil
            VertexConsumer buffer = immediate.getBuffer(RenderLayer.getLines());
            
            float r = border.getRed() / 255f;
            float g = border.getGreen() / 255f;
            float b = border.getBlue() / 255f;
            float a = border.getAlpha() / 255f;
            
            drawBoxOutline(buffer, matrix, localBox, r, g, b, a);
        }

        matrices.pop();
    }
    
    // Fill method removed due to missing SpriteAtlasTexture mapping
    
    private void drawBoxOutline(VertexConsumer buffer, Matrix4f matrix, Box box, float r, float g, float b, float a) {
        float minX = (float) box.minX; float minY = (float) box.minY; float minZ = (float) box.minZ;
        float maxX = (float) box.maxX; float maxY = (float) box.maxY; float maxZ = (float) box.maxZ;
        
        // Use normal(0, 1, 0) for lines as standard placeholder
        // Note: No .next() call, as per RenderUtil pattern
        
        // Bottom Rect
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a).normal(0, 1, 0); 
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a).normal(0, 1, 0);
        
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a).normal(0, 1, 0); 
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a).normal(0, 1, 0);
        
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a).normal(0, 1, 0); 
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a).normal(0, 1, 0);
        
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a).normal(0, 1, 0); 
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a).normal(0, 1, 0);

        // Top Rect
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a).normal(0, 1, 0); 
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a).normal(0, 1, 0);
        
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a).normal(0, 1, 0); 
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a).normal(0, 1, 0);
        
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a).normal(0, 1, 0); 
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a).normal(0, 1, 0);
        
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a).normal(0, 1, 0); 
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a).normal(0, 1, 0);

        // Vertical Lines
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a).normal(0, 1, 0); 
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a).normal(0, 1, 0);
        
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a).normal(0, 1, 0); 
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a).normal(0, 1, 0);
        
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a).normal(0, 1, 0); 
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a).normal(0, 1, 0);
        
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a).normal(0, 1, 0); 
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a).normal(0, 1, 0);
    }

    public boolean onSendPacket(Packet<?> packet) {
        if (IS_FLUSHING.get()) return false;
        
        if (packet instanceof HandshakeC2SPacket || 
            packet instanceof LoginHelloC2SPacket || 
            packet instanceof LoginKeyC2SPacket ||
            packet instanceof KeepAliveC2SPacket ||
            packet instanceof ChatMessageC2SPacket) {
            return false;
        }

        synchronized (packetQueue) {
            packetQueue.add(packet);
        }
        
        return true;
    }
    
    private void flushPackets() {
        if (mc.getNetworkHandler() == null) {
             synchronized (packetQueue) {
                 packetQueue.clear();
             }
             return;
        }
        
        ClientConnection connection = mc.getNetworkHandler().getConnection();
        
        IS_FLUSHING.set(true);
        try {
            synchronized (packetQueue) {
                while (!packetQueue.isEmpty()) {
                    Packet<?> packet = packetQueue.poll();
                    if (packet != null) {
                        connection.send(packet);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            IS_FLUSHING.set(false);
            lastFlushTime = System.currentTimeMillis();
        }
    }

    private void capturePosition() {
        if (mc.player != null) {
            frozenPos = mc.player.getPos();
            frozenBox = mc.player.getBoundingBox();
        }
    }
}