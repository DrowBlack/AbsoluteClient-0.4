package com.absolute.client.module.impl.movement;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.RenderUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.login.LoginHelloC2SPacket;
import net.minecraft.network.packet.c2s.login.LoginKeyC2SPacket;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.Deque;

public class FakeLag extends Module {

    private final NumberSetting delay = new NumberSetting("Delay (ms)", 500, 100, 5000, 50);
    private final ColorSetting fillColor = new ColorSetting("Fill Color", new Color(0, 255, 255, 100).getRGB());
    private final ColorSetting lineColor = new ColorSetting("Line Color", new Color(0, 255, 255, 255).getRGB());
    
    // Packet queue - using concurrent deque for thread safety from Netty
    private final Deque<Packet<?>> packetQueue = new ArrayDeque<>();
    
    public static final ThreadLocal<Boolean> IS_FLUSHING = ThreadLocal.withInitial(() -> false);
    
    // Visuals
    private Box startBox = null;
    private long lastFlushTime = 0;

    public FakeLag() {
        super("FakeLag", "Chokes packets to simulate lag (Blink)", Category.MOVEMENT, 0);
        addSetting(delay);
        addSetting(fillColor);
        addSetting(lineColor);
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
        startBox = null;
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        
        // Auto-flush if delay exceeded
        if (System.currentTimeMillis() - lastFlushTime > delay.getValue().doubleValue()) {
            flushPackets();
            capturePosition(); // Start new blink position after flush
        }
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (mc.player == null || startBox == null) return;

        Vec3d cameraPos = mc.gameRenderer.getCamera().getPos();
        
        // Render relative to camera
        matrices.push();
        matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);
        
        // Draw Fill
        Color fill = new Color(this.fillColor.getValue(), true);
        if (fill.getAlpha() > 0) {
            RenderUtil.drawFilledBox(matrices, startBox, 
                    fill.getRed() / 255f, 
                    fill.getGreen() / 255f, 
                    fill.getBlue() / 255f, 
                    fill.getAlpha() / 255f);
        }

        // Draw Outline
        Color line = new Color(this.lineColor.getValue(), true);
        if (line.getAlpha() > 0) {
            RenderUtil.drawBox(matrices, startBox, 
                    line.getRed() / 255f, 
                    line.getGreen() / 255f, 
                    line.getBlue() / 255f, 
                    line.getAlpha() / 255f);
        }
        
        matrices.pop();
    }

    /**
     * Called from ClientConnectionMixin
     * @return true if packet should be intercepted (cancelled), false if it should pass through
     */
    public boolean onSendPacket(Packet<?> packet) {
        if (IS_FLUSHING.get()) return false; // Let flush packets pass
        
        // Whitelist critical connection packets to prevent "Took too long to log in"
        if (packet instanceof HandshakeC2SPacket || 
            packet instanceof LoginHelloC2SPacket || 
            packet instanceof LoginKeyC2SPacket ||
            packet instanceof KeepAliveC2SPacket ||
            packet instanceof ChatMessageC2SPacket) {
            return false;
        }

        // Buffer the packet
        synchronized (packetQueue) {
            packetQueue.add(packet);
        }
        
        return true; // Cancel original send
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
            startBox = mc.player.getBoundingBox();
        }
    }
}
