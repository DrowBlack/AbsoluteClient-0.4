package com.absolute.client.module.impl.movement;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import org.lwjgl.glfw.GLFW;

public class Flight extends Module {
    // Mode Settings
    private final ModeSetting mode = new ModeSetting("Mode", "Vanilla", 
        "Vanilla", "Creative", "Jetpack", "Glide", "Packet");
    
    // Speed Settings
    private final NumberSetting speed = new NumberSetting("Speed", 1.0, 0.1, 10.0, 0.1);
    private final NumberSetting verticalSpeed = new NumberSetting("Vertical Speed", 0.5, 0.1, 5.0, 0.1);
    
    // Glide Settings
    private final NumberSetting glideSpeed = new NumberSetting("Glide Speed", 0.03, 0.01, 0.2, 0.01);
    
    // Jetpack Settings
    private final NumberSetting jetpackPower = new NumberSetting("Jetpack Power", 0.15, 0.05, 0.5, 0.01);
    private final BooleanSetting jetpackFuel = new BooleanSetting("Jetpack Fuel", false);
    
    // Anti-Kick Settings
    private final BooleanSetting antiKick = new BooleanSetting("Anti-Kick", false);
    private final NumberSetting antiKickHeight = new NumberSetting("Anti-Kick Height", 20.0, 5.0, 100.0, 1.0);
    
    // Visual Settings
    private final BooleanSetting bobbing = new BooleanSetting("View Bobbing", false);
    private final BooleanSetting damageAnimation = new BooleanSetting("Damage Animation", true);
    
    // Advanced Settings
    private final BooleanSetting bypassMode = new BooleanSetting("Bypass Mode", false);
    private final NumberSetting bypassTimer = new NumberSetting("Bypass Timer", 1.0, 0.1, 2.0, 0.1);
    
    private double startY = 0;
    private int ticksFlying = 0;
    private double fuelLevel = 100.0;

    public Flight() {
        super("Flight", "Allows you to fly", Category.MOVEMENT, GLFW.GLFW_KEY_F);
        
        // Add all settings
        addSetting(mode);
        addSetting(speed);
        addSetting(verticalSpeed);
        addSetting(glideSpeed);
        addSetting(jetpackPower);
        addSetting(jetpackFuel);
        addSetting(antiKick);
        addSetting(antiKickHeight);
        addSetting(bobbing);
        addSetting(damageAnimation);
        addSetting(bypassMode);
        addSetting(bypassTimer);
    }

    @Override
    public void onEnable() {
        if (mc.player != null) {
            startY = mc.player.getY();
            ticksFlying = 0;
            fuelLevel = 100.0;
        }
    }

    @Override
    public void onDisable() {
        if (mc.player != null) {
            mc.player.getAbilities().flying = false;
            mc.player.getAbilities().allowFlying = false;
        }
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null)
            return;

        ticksFlying++;

        // Anti-Kick logic
        if (antiKick.getValue() && ticksFlying % 40 == 0) {
            double currentHeight = mc.player.getY() - startY;
            if (currentHeight > antiKickHeight.getValue()) {
                mc.player.setVelocity(mc.player.getVelocity().x, -0.04, mc.player.getVelocity().z);
                return;
            }
        }

        // Apply flight mode
        switch (mode.getValue()) {
            case "Vanilla":
                applyVanillaFlight();
                break;
            case "Creative":
                applyCreativeFlight();
                break;
            case "Jetpack":
                applyJetpackFlight();
                break;
            case "Glide":
                applyGlideFlight();
                break;
            case "Packet":
                applyPacketFlight();
                break;
        }

        // View bobbing is controlled by the setting
        // The actual bobbing effect is handled by Minecraft's rendering
    }

    private void applyVanillaFlight() {
        mc.player.getAbilities().flying = true;
        mc.player.getAbilities().setFlySpeed((float) (speed.getValue() * 0.05f));
        
        if (mc.options.jumpKey.isPressed()) {
            mc.player.setVelocity(mc.player.getVelocity().x, verticalSpeed.getValue(), mc.player.getVelocity().z);
        } else if (mc.options.sneakKey.isPressed()) {
            mc.player.setVelocity(mc.player.getVelocity().x, -verticalSpeed.getValue(), mc.player.getVelocity().z);
        } else {
            mc.player.setVelocity(mc.player.getVelocity().x, 0, mc.player.getVelocity().z);
        }
    }

    private void applyCreativeFlight() {
        mc.player.getAbilities().flying = true;
        mc.player.getAbilities().allowFlying = true;
        
        if (isMoving()) {
            setMoveSpeed(speed.getValue());
        }
        
        if (mc.options.jumpKey.isPressed()) {
            mc.player.setVelocity(mc.player.getVelocity().x, verticalSpeed.getValue(), mc.player.getVelocity().z);
        } else if (mc.options.sneakKey.isPressed()) {
            mc.player.setVelocity(mc.player.getVelocity().x, -verticalSpeed.getValue(), mc.player.getVelocity().z);
        }
    }

    private void applyJetpackFlight() {
        // Jetpack fuel system
        if (jetpackFuel.getValue()) {
            if (fuelLevel <= 0) {
                mc.player.setVelocity(mc.player.getVelocity().x, -0.08, mc.player.getVelocity().z);
                return;
            }
            fuelLevel -= 0.5;
            
            // Refuel when on ground
            if (mc.player.isOnGround()) {
                fuelLevel = Math.min(100.0, fuelLevel + 2.0);
            }
        }
        
        if (mc.options.jumpKey.isPressed()) {
            mc.player.setVelocity(
                mc.player.getVelocity().x,
                jetpackPower.getValue(),
                mc.player.getVelocity().z
            );
        } else {
            // Natural gravity
            mc.player.setVelocity(
                mc.player.getVelocity().x,
                mc.player.getVelocity().y - 0.08,
                mc.player.getVelocity().z
            );
        }
        
        if (isMoving()) {
            setMoveSpeed(speed.getValue());
        }
    }

    private void applyGlideFlight() {
        // Smooth gliding
        if (!mc.player.isOnGround()) {
            mc.player.setVelocity(
                mc.player.getVelocity().x,
                -glideSpeed.getValue(),
                mc.player.getVelocity().z
            );
            
            if (isMoving()) {
                setMoveSpeed(speed.getValue());
            }
        }
    }

    private void applyPacketFlight() {
        // Packet-based flight (bypass mode)
        mc.player.setVelocity(0, 0, 0);
        mc.player.setOnGround(false);
        
        double motionY = 0;
        if (mc.options.jumpKey.isPressed()) {
            motionY = verticalSpeed.getValue();
        } else if (mc.options.sneakKey.isPressed()) {
            motionY = -verticalSpeed.getValue();
        }
        
        if (isMoving()) {
            double forward = mc.player.forwardSpeed;
            double strafe = mc.player.sidewaysSpeed;
            float yaw = mc.player.getYaw();
            
            if (forward == 0.0 && strafe == 0.0) {
                mc.player.setVelocity(0, motionY, 0);
            } else {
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
                
                double speedValue = bypassMode.getValue() ? speed.getValue() * bypassTimer.getValue() : speed.getValue();
                
                mc.player.setVelocity(
                    (forward * speedValue * -sin) + (strafe * speedValue * cos),
                    motionY,
                    (forward * speedValue * cos) - (strafe * speedValue * -sin)
                );
            }
        } else {
            mc.player.setVelocity(0, motionY, 0);
        }
    }

    private boolean isMoving() {
        return mc.player.forwardSpeed != 0 || mc.player.sidewaysSpeed != 0;
    }

    private void setMoveSpeed(double speed) {
        if (mc.player == null)
            return;

        double forward = mc.player.forwardSpeed;
        double strafe = mc.player.sidewaysSpeed;
        float yaw = mc.player.getYaw();

        if (forward == 0.0 && strafe == 0.0) {
            mc.player.setVelocity(mc.player.getVelocity().x, mc.player.getVelocity().y, mc.player.getVelocity().z);
        } else {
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
    }

    public double getFuelLevel() {
        return fuelLevel;
    }
}
