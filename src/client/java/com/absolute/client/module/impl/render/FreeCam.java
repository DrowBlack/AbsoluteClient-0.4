package com.absolute.client.module.impl.render;

import com.absolute.client.event.PacketEvent;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class FreeCam extends Module {
    
    private final NumberSetting speed = new NumberSetting("HSpeed", 1.0, 0.1, 3.0, 0.1);
    private final NumberSetting vSpeed = new NumberSetting("VSpeed", 0.42, 0.1, 3.0, 0.01);
    private final BooleanSetting freeze = new BooleanSetting("Freeze", true);
    
    private float fakeYaw, fakePitch, prevFakeYaw, prevFakePitch;
    private double fakeX, fakeY, fakeZ, prevFakeX, prevFakeY, prevFakeZ;
    
    public FreeCam() {
        super("FreeCam", "Free camera movement", Category.RENDER, 0);
        addSetting(speed);
        addSetting(vSpeed);
        addSetting(freeze);
    }
    
    @Override
    public void onEnable() {
        if (mc.player == null) return;
        
        mc.chunkCullingEnabled = false;
        
        fakePitch = mc.player.getPitch();
        fakeYaw = mc.player.getYaw();
        
        prevFakePitch = fakePitch;
        prevFakeYaw = fakeYaw;
        
        fakeX = mc.player.getX();
        fakeY = mc.player.getY() + mc.player.getEyeHeight(mc.player.getPose());
        fakeZ = mc.player.getZ();
        
        prevFakeX = fakeX;
        prevFakeY = fakeY;
        prevFakeZ = fakeZ;
    }
    
    @Override
    public void onDisable() {
        if (mc.player == null) return;
        mc.chunkCullingEnabled = true;
    }
    
    @Override
    public void onTick() {
        if (mc.player == null) return;
        
        prevFakeYaw = fakeYaw;
        prevFakePitch = fakePitch;
        prevFakeX = fakeX;
        prevFakeY = fakeY;
        prevFakeZ = fakeZ;
        
        fakeYaw = mc.player.getYaw();
        fakePitch = mc.player.getPitch();
        
        // Calculate movement - W=forward, S=back, A=left, D=right
        double forward = 0;
        double strafe = 0;
        
        if (mc.options.forwardKey.isPressed()) forward = 1;
        if (mc.options.backKey.isPressed()) forward = -1;
        if (mc.options.leftKey.isPressed()) strafe = 1;
        if (mc.options.rightKey.isPressed()) strafe = -1;
        
        double moveSpeed = speed.getValue();
        
        if (forward != 0 || strafe != 0) {
            double yawRad = Math.toRadians(fakeYaw);
            
            // W/S: forward/backward along view direction
            // A/D: strafe left/right perpendicular to view
            fakeX += (forward * -Math.sin(yawRad) + strafe * Math.cos(yawRad)) * moveSpeed;
            fakeZ += (forward * Math.cos(yawRad) + strafe * Math.sin(yawRad)) * moveSpeed;
        }
        
        if (mc.options.jumpKey.isPressed()) {
            fakeY += vSpeed.getValue();
        }
        
        if (mc.options.sneakKey.isPressed()) {
            fakeY -= vSpeed.getValue();
        }
        
        // Reset player input
        mc.player.input.movementForward = 0;
        mc.player.input.movementSideways = 0;
        
        // Handle freeze
        if (freeze.getValue()) {
            mc.player.setVelocity(0, 0, 0);
        }
    }
    
    @Override
    public void onPacketSend(PacketEvent event) {
        if (freeze.getValue() && event.getPacket() instanceof PlayerMoveC2SPacket) {
            event.cancel();
        }
    }
    
    public float getFakeYaw() {
        return interpolate(prevFakeYaw, fakeYaw);
    }
    
    public float getFakePitch() {
        return interpolate(prevFakePitch, fakePitch);
    }
    
    public double getFakeX() {
        return interpolate(prevFakeX, fakeX);
    }
    
    public double getFakeY() {
        return interpolate(prevFakeY, fakeY);
    }
    
    public double getFakeZ() {
        return interpolate(prevFakeZ, fakeZ);
    }
    
    private float interpolate(float prev, float current) {
        return (float) (prev + (current - prev) * mc.getRenderTickCounter().getTickDelta(true));
    }
    
    private double interpolate(double prev, double current) {
        return prev + (current - prev) * mc.getRenderTickCounter().getTickDelta(true);
    }
}
