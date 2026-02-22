package com.absolute.client.module.impl.movement;

import com.absolute.client.event.PacketEvent;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import org.lwjgl.glfw.GLFW;

public class Fly extends Module {
    // Settings
    private final ModeSetting mode = new ModeSetting("Mode", "MatrixChunk",
            "MatrixChunk", "MatrixOld", "NCP", "StormHVH", "Jartex", "AAC", "Rage", "Motion", "Grim");
    
    // MatrixChunk settings
    private final BooleanSetting upWard = new BooleanSetting("UpWard", true);
    private final BooleanSetting downWard = new BooleanSetting("DownWard", true);
    private final BooleanSetting autoUp = new BooleanSetting("AutoUp", true);
    private final BooleanSetting smoothSpeed = new BooleanSetting("SmoothSpeed", true);
    
    // Speed settings
    private final NumberSetting speedY = new NumberSetting("SpeedY", 1.0, 0.0, 10.0, 0.1);
    private final NumberSetting speedXZ = new NumberSetting("SpeedXZ", 4.5, 0.0, 10.0, 0.1);
    
    // Rage mode settings
    private final NumberSetting speedCrate = new NumberSetting("SpeedCrate", 6.0, 0.0, 10.0, 0.1);
    private final NumberSetting stepCrate = new NumberSetting("StepCrate", 3.0, 0.0, 10.0, 0.1);
    
    // General settings
    private final BooleanSetting noVanillaKick = new BooleanSetting("NoVanillaKick", false);
    private final BooleanSetting disableOnFlag = new BooleanSetting("DisableOnFlag", true);
    private final BooleanSetting visualization = new BooleanSetting("Visualization", true);
    private final BooleanSetting showHUD = new BooleanSetting("Show HUD", true);
    
    // State variables
    private long tickerTime = 0;
    private long ticker2Time = 0;
    private long timeFlyingStart = 0;
    private int tickerFinalling = 0;
    private boolean enableGround = false;
    private double flySpeed = 0;
    
    // HUD position
    private int hudX = 10;
    private int hudY = 100;

    public Fly() {
        super("Fly", "Advanced fly module with multiple bypass modes", Category.MOVEMENT, GLFW.GLFW_KEY_UNKNOWN);
        
        // Mode setting
        addSetting(mode);
        
        // MatrixChunk specific settings
        addSetting(upWard.setVisible(() -> mode.getValue().equals("MatrixChunk")));
        addSetting(downWard.setVisible(() -> mode.getValue().equals("MatrixChunk")));
        addSetting(autoUp.setVisible(() -> mode.getValue().equals("MatrixChunk")));
        addSetting(smoothSpeed.setVisible(() -> mode.getValue().equals("MatrixChunk")));
        
        // Speed settings - visible for specific modes
        addSetting(speedY.setVisible(() -> 
            mode.getValue().equals("StormHVH") || mode.getValue().equals("Motion")));
        addSetting(speedXZ.setVisible(() -> 
            mode.getValue().equals("MatrixChunk") || mode.getValue().equals("Motion")));
        
        // Rage mode settings
        addSetting(speedCrate.setVisible(() -> mode.getValue().equals("Rage")));
        addSetting(stepCrate.setVisible(() -> mode.getValue().equals("Rage")));
        
        // General settings
        addSetting(noVanillaKick.setVisible(() -> 
            mode.getValue().equals("MatrixChunk") || mode.getValue().equals("Rage")));
        addSetting(disableOnFlag.setVisible(() -> 
            mode.getValue().equals("MatrixChunk") || mode.getValue().equals("MatrixOld")));
        
        // Visual settings
        addSetting(visualization.setVisible(() -> 
            !mode.getValue().equals("Jartex") && !mode.getValue().equals("NCP")));
        addSetting(showHUD);
    }
    
    @Override
    public void onRender2D(DrawContext context, float tickDelta) {
        if (!isEnabled() || !showHUD.getValue() || mc.player == null) return;
        
        int x = hudX;
        int y = hudY;
        int lineHeight = 10;
        int color = 0xFF00FFAA; // Cyan color like in the image
        
        // Calculate values
        double speed = Math.hypot(mc.player.getVelocity().x, mc.player.getVelocity().z);
        double speedBPS = speed * 20.0; // Convert to blocks per second
        double yMotion = mc.player.getVelocity().y;
        boolean onGround = mc.player.isOnGround();
        float fallDistance = mc.player.fallDistance;
        
        // Calculate fly time
        long flyTimeMs = System.currentTimeMillis() - timeFlyingStart;
        double flyTimeSec = flyTimeMs / 1000.0;
        
        // Format fly time
        String flyTimeStr;
        if (flyTimeSec < 60) {
            flyTimeStr = String.format("%.2fs", flyTimeSec);
        } else {
            int minutes = (int) (flyTimeSec / 60);
            double seconds = flyTimeSec % 60;
            flyTimeStr = String.format("%dm %.2fs", minutes, seconds);
        }
        
        // Draw background
        int bgColor = 0x80000000; // Semi-transparent black
        int width = 150;
        int height = lineHeight * 6 + 4;
        context.fill(x - 2, y - 2, x + width, y + height, bgColor);
        
        // Draw text
        context.drawText(mc.textRenderer, 
            String.format("Speed = %.2f | %.2f", speed, speedBPS), 
            x, y, color, true);
        y += lineHeight;
        
        context.drawText(mc.textRenderer, 
            String.format("Ymotion = %.2f", yMotion), 
            x, y, color, true);
        y += lineHeight;
        
        context.drawText(mc.textRenderer, 
            String.format("Ground = %s", onGround ? "YES" : "NO"), 
            x, y, color, true);
        y += lineHeight;
        
        context.drawText(mc.textRenderer, 
            String.format("Fall dst = %.1f", fallDistance), 
            x, y, color, true);
        y += lineHeight;
        
        // Hurt status (simplified - you can expand this based on your damage tracking)
        context.drawText(mc.textRenderer, 
            String.format("Hurt = M=%s,N=%s,S=%s", 
                mc.player.hurtTime > 0 ? "T" : "F",
                mc.player.hurtTime > 0 ? "T" : "F",
                mc.player.hurtTime > 0 ? "T" : "F"), 
            x, y, color, true);
        y += lineHeight;
        
        context.drawText(mc.textRenderer, 
            String.format("Fly time = %s", flyTimeStr), 
            x, y, color, true);
    }

    @Override
    public void onEnable() {
        if (mc.player == null) return;
        
        timeFlyingStart = System.currentTimeMillis();
        
        switch (mode.getValue()) {
            case "MatrixOld":
                enableGround = mc.player.isOnGround();
                tickerTime = System.currentTimeMillis();
                break;
                
            case "AAC":
                enableGround = mc.player.isOnGround();
                break;
                
            case "StormHVH":
                mc.player.jump();
                if (!isBlockAboveHead()) {
                    mc.player.setPos(mc.player.getX(), mc.player.getY() + 0.4, mc.player.getZ());
                }
                break;
                
            case "MatrixChunk":
                tickerFinalling = 0;
                break;
        }
    }

    @Override
    public void onDisable() {
        if (mc.player == null) return;
        
        switch (mode.getValue()) {
            case "MatrixChunk":
                if (smoothSpeed.getValue()) {
                    setSpeed(getSpeed() / 5.0);
                } else {
                    setSpeed(getSpeed() / 30.0);
                }
                break;
                
            case "Jartex":
                mc.player.setVelocity(mc.player.getVelocity().x, -0.023214, mc.player.getVelocity().z);
                setSpeed(0.0);
                mc.player.getAbilities().setFlySpeed(0.0f);
                break;
                
            case "StormHVH":
                setSpeed(getSpeed() / 4.0);
                if (mc.player.getVelocity().y > 0.0) {
                    mc.player.setVelocity(mc.player.getVelocity().x, mc.player.getVelocity().y / 3.0, mc.player.getVelocity().z);
                }
                break;
        }
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        
        switch (mode.getValue()) {
            case "Grim":
                handleGrimMode();
                break;
            case "Rage":
                handleRageMode();
                break;
            case "AAC":
                handleAACMode();
                break;
            case "MatrixOld":
                handleMatrixOldMode();
                break;
            case "NCP":
                handleNCPMode();
                break;
            case "Jartex":
                handleJartexMode();
                break;
            case "Motion":
                handleMotionMode();
                break;
            case "StormHVH":
                handleStormHVHMode();
                break;
            case "MatrixChunk":
                handleMatrixChunkMode();
                break;
        }
    }

    private void handleGrimMode() {
        mc.player.setVelocity(0, 0, 0);
        
        int packets = 10;
        float ySpeed = 0.02f * packets;
        
        double motionY = mc.options.jumpKey.isPressed() ? ySpeed : 
                        (mc.options.sneakKey.isPressed() ? -ySpeed : 0.0);
        mc.player.setVelocity(mc.player.getVelocity().x, motionY, mc.player.getVelocity().z);
        
        float speed = 0.05f * packets;
        setSpeed(speed);
        
        for (int i = 0; i < packets; i++) {
            if (mc.player.networkHandler != null) {
                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                    mc.player.getX(), mc.player.getY(), mc.player.getZ(), false, false));
            }
        }
    }

    private void handleRageMode() {
        int crate = (int) Math.min(Math.max(stepCrate.getValue(), 1), 10);
        for (int i = 0; i < crate; i++) {
            if (mc.player.networkHandler != null) {
                mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(
                    mc.player.getX(), mc.player.getY(), mc.player.getZ(), false, false));
            }
        }
    }

    private void handleAACMode() {
        double motY = mc.player.getVelocity().y;
        
        if (!mc.options.jumpKey.isPressed() && !isBlockBelow(0.044)) {
            enableGround = false;
        }
        
        double setedMotY;
        if (mc.options.jumpKey.isPressed()) {
            // Use standard jump velocity (0.42)
            setedMotY = enableGround ? 0.42 * 1.1 : 0.0;
        } else if (mc.options.sneakKey.isPressed()) {
            setedMotY = motY;
        } else {
            setedMotY = Math.abs(motY) > 0.1 ? motY / 3.0 + 0.02 : 0.0;
        }
        
        double speed = setedMotY != 0.0 ? 0.1 : 0.35;
        mc.player.setVelocity(mc.player.getVelocity().x, setedMotY, mc.player.getVelocity().z);
        setSpeed(speed);
    }

    private void handleMatrixOldMode() {
        boolean ground = !mc.world.getBlockCollisions(mc.player, 
            mc.player.getBoundingBox().offset(0, -0.999, 0).expand(0.999, 0, 0.999)).iterator().hasNext();
        
        mc.player.setOnGround(false);
        mc.player.jump();
        
        double currentSpeed = getSpeed();
        setSpeed(Math.min(Math.max(currentSpeed * (mc.player.isOnGround() ? 0.0 : 1.1), 0.1), 5.0));
        
        if (ground) {
            tickerTime = System.currentTimeMillis();
        }
        
        long elapsed = System.currentTimeMillis() - tickerTime;
        if (elapsed > (1500 - (enableGround ? 50 : 350))) {
            toggle();
            tickerTime = System.currentTimeMillis();
        }
        
        flySpeed = Math.min(Math.max(getCuttingSpeed() * (mc.player.isOnGround() ? 0.0 : 1.1), 0.1), 5.0);
    }

    private void handleNCPMode() {
        boolean up = mc.options.jumpKey.isPressed();
        boolean down = mc.options.sneakKey.isPressed();
        boolean move = isMoving();
        
        double speed = up || down ? 0.0 : (move ? getSpeedByBPS(4.01) : 0.0);
        float moveYaw = (float) Math.toRadians(getMoveYaw());
        
        double sinSpeed = -Math.sin(moveYaw) * speed;
        double cosSpeed = Math.cos(moveYaw) * speed;
        
        double ySpeed = up ? 0.062 : (down ? -0.102 : (move ? 0.0 : 
                       (mc.player.age % 2 == 0 && !mc.player.isOnGround() ? 0.01 : -0.01)));
        
        double pX = mc.player.getX() + sinSpeed;
        double pY = mc.player.getY() + ySpeed;
        double pZ = mc.player.getZ() + cosSpeed;
        
        setSpeed(-speed / 5.0);
        mc.player.setVelocity(mc.player.getVelocity().x, 1.0E-45, mc.player.getVelocity().z);
        
        if (mc.player.networkHandler != null) {
            mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(pX, pY, pZ, false, false));
            mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(0.0, pY + ySpeed, 0.0, true, false));
        }
    }

    private void handleJartexMode() {
        double speed = 2.0;
        setSpeed(0.0);
        
        mc.player.setVelocity(mc.player.getVelocity().x, 
            mc.player.age % 2 == 0 ? 0.1 : -0.1, 
            mc.player.getVelocity().z);
        mc.player.getAbilities().setFlySpeed(0.0f);
        
        if (mc.player.isOnGround() && !mc.options.jumpKey.isPressed()) {
            mc.player.setVelocity(mc.player.getVelocity().x, 0.425, mc.player.getVelocity().z);
        } else {
            double cuttingSpeed = mc.player.age % 2 == 0 ? speed / 1.06 : 0.0;
            setSpeed(cuttingSpeed);
        }
        
        flySpeed = speed;
    }

    private void handleMotionMode() {
        mc.player.setVelocity(0, 0, 0);
        setSpeed((9.953 * (speedXZ.getValue() / 10.0)) / 1.06);
        
        double motionY = speedY.getValue() * (mc.options.sneakKey.isPressed() ? -1 : 
                        (mc.options.jumpKey.isPressed() ? 1 : 0));
        mc.player.setVelocity(mc.player.getVelocity().x, motionY, mc.player.getVelocity().z);
    }

    private void handleStormHVHMode() {
        double motionY = mc.player.age % 2 == 0 ? 1.0E-10 : -1.0E-10;
        
        if (mc.options.jumpKey.isPressed() || mc.options.sneakKey.isPressed()) {
            if (System.currentTimeMillis() - tickerTime > 50) {
                tickerFinalling++;
                tickerTime = System.currentTimeMillis();
            }
        } else {
            tickerFinalling = 0;
        }
        
        if (tickerFinalling < 15) {
            float curMotionY = speedY.getValue().floatValue();
            motionY = mc.options.jumpKey.isPressed() ? curMotionY : 
                     (mc.options.sneakKey.isPressed() ? -curMotionY : motionY);
            ticker2Time = System.currentTimeMillis();
        } else if (System.currentTimeMillis() - ticker2Time > 300) {
            tickerFinalling = 0;
            ticker2Time = System.currentTimeMillis();
        }
        
        mc.player.setVelocity(mc.player.getVelocity().x, motionY, mc.player.getVelocity().z);
        
        if (isMoving()) {
            double speed = speedXZ.getValue() / 10.0 * 9.7675;
            setSpeed(speed);
            flySpeed = speed;
        }
    }

    private void handleMatrixChunkMode() {
        if (mc.player.fallDistance == 0.0f && autoUp.getValue() && mc.player.isOnGround()) {
            setSpeed(0.0);
            mc.player.getAbilities().setFlySpeed(0.0f);
            if (!mc.options.jumpKey.isPressed()) {
                // Use standard jump velocity (0.42)
                mc.player.setVelocity(mc.player.getVelocity().x, 0.42, mc.player.getVelocity().z);
            }
            return;
        }
        
        if (mc.player.fallDistance != 0.0f) {
            tickerFinalling++;
            float curSpeed = speedXZ.getValue().floatValue() / 10.0f;
            
            double speed = smoothSpeed.getValue() ? getCuttingSpeed() / 1.3 : 0.0;
            if (mc.player.fallDistance != 0.0f || !autoUp.getValue()) {
                speed = (mc.options.jumpKey.isPressed() && upWard.getValue() ? 8.2675 : 9.4675) * curSpeed;
            }
            
            if (isMoving() || !smoothSpeed.getValue()) {
                setSpeed(speed);
            }
            
            flySpeed = speed;
            
            // Handle vertical movement
            if (mc.options.jumpKey.isPressed() && upWard.getValue() && isMoving() && getCuttingSpeed() > 0.1) {
                double motionY = mc.player.fallDistance != 0.0f ? 0.42 : 
                                (noVanillaKick.getValue() ? -0.02 : 0.0);
                mc.player.setVelocity(mc.player.getVelocity().x, motionY, mc.player.getVelocity().z);
                
                if (tickerFinalling % 2 == 0) {
                    double yMotion = noVanillaKick.getValue() ? -0.05 : -1.0E-6;
                    mc.player.setVelocity(mc.player.getVelocity().x, yMotion, mc.player.getVelocity().z);
                }
            } else if (!mc.options.sneakKey.isPressed() || !downWard.getValue()) {
                if (noVanillaKick.getValue() && System.currentTimeMillis() - timeFlyingStart > 50) {
                    float yport = 0.035f;
                    double motionY = yport * (tickerFinalling % 2 != 1 ? -1 : 1);
                    mc.player.setVelocity(mc.player.getVelocity().x, motionY, mc.player.getVelocity().z);
                } else {
                    mc.player.setVelocity(mc.player.getVelocity().x, 0.0, mc.player.getVelocity().z);
                }
            }
        } else {
            tickerFinalling = 0;
            timeFlyingStart = System.currentTimeMillis();
        }
    }

    @Override
    public void onPacketSend(PacketEvent event) {
        if (mc.player == null || mc.world == null || !isEnabled()) return;
        
        if (event.getPacket() instanceof TeleportConfirmC2SPacket && disableOnFlag.getValue()) {
            if (mode.getValue().equals("MatrixChunk")) {
                toggle();
                setSpeed(0.0);
                mc.player.getAbilities().setFlySpeed(0.0f);
                if (mc.player.getVelocity().y == 0.0) {
                    mc.player.setVelocity(mc.player.getVelocity().x, -0.0078, mc.player.getVelocity().z);
                }
            }
            
            if (mode.getValue().equals("MatrixOld")) {
                toggle();
                if (mc.player.getVelocity().y >= 0.0) {
                    mc.player.setVelocity(mc.player.getVelocity().x, -0.023214, mc.player.getVelocity().z);
                }
            }
        }
    }

    // Helper methods
    private boolean isMoving() {
        return mc.player.input.movementForward != 0 || mc.player.input.movementSideways != 0;
    }

    private double getSpeed() {
        return Math.hypot(mc.player.getVelocity().x, mc.player.getVelocity().z);
    }

    private double getCuttingSpeed() {
        return getSpeed() * 1.06;
    }

    private void setSpeed(double speed) {
        if (mc.player == null || !isMoving()) {
            if (mc.player != null) {
                mc.player.setVelocity(0, mc.player.getVelocity().y, 0);
            }
            return;
        }

        double forward = mc.player.input.movementForward;
        double strafe = mc.player.input.movementSideways;
        float yaw = mc.player.getYaw();

        if (forward != 0.0) {
            if (strafe > 0.0) {
                yaw += (float) (forward > 0.0 ? -45 : 45);
            } else if (strafe < 0.0) {
                yaw += (float) (forward > 0.0 ? 45 : -45);
            }
            strafe = 0.0;
            forward = forward > 0.0 ? 1.0 : -1.0;
        }

        double rad = Math.toRadians(yaw);
        double sin = Math.sin(rad);
        double cos = Math.cos(rad);

        mc.player.setVelocity(
            (forward * speed * -sin) + (strafe * speed * cos),
            mc.player.getVelocity().y,
            (forward * speed * cos) - (strafe * speed * -sin)
        );
    }

    private float getMoveYaw() {
        float yaw = mc.player.getYaw();
        if (mc.player.input.movementForward < 0) yaw += 180;
        
        float forward = 1;
        if (mc.player.input.movementForward < 0) forward = -0.5f;
        else if (mc.player.input.movementForward > 0) forward = 0.5f;
        
        if (mc.player.input.movementSideways > 0) yaw -= 90 * forward;
        if (mc.player.input.movementSideways < 0) yaw += 90 * forward;
        
        return yaw;
    }

    private double getSpeedByBPS(double bps) {
        return bps / 20.0;
    }

    private boolean isBlockAboveHead() {
        return !mc.world.isSpaceEmpty(mc.player.getBoundingBox().offset(0, 0.5, 0));
    }

    private boolean isBlockBelow(double offset) {
        return !mc.world.isSpaceEmpty(mc.player.getBoundingBox().offset(0, -offset, 0));
    }

    public double getFlySpeed() {
        return flySpeed;
    }
}
