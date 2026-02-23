package com.absolute.client.module.impl.movement;

import com.absolute.client.event.PacketEvent;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class LongJump extends Module {
    // Mode selection
    private final ModeSetting mode = new ModeSetting("Mode", "LongJump", 
        "LongJump", "BowBoost", "Solid", "DamageFly", "InstantLong", "FlagBoost");
    
    // General settings
    private final BooleanSetting autoBow = new BooleanSetting("AutoBow", true);
    private final BooleanSetting groundSpoof = new BooleanSetting("Ground Spoof", false);
    private final NumberSetting maxSpeed = new NumberSetting("Max Speed", 10.0, 1.0, 20.0, 0.5);
    private final BooleanSetting strictMode = new BooleanSetting("Strict Mode", false);
    private final NumberSetting strictDelay = new NumberSetting("Strict Delay", 50, 0, 200, 10)
        .setVisible(() -> strictMode.getValue());
    
    // LongJump mode settings
    private final NumberSetting longJumpSpeed = new NumberSetting("LJ Speed", 0.3, 0.1, 1.0, 0.05)
        .setVisible(() -> mode.getValue().equals("LongJump"));
    
    // BowBoost mode settings
    private final NumberSetting bowBoostSpeed = new NumberSetting("BB Speed", 0.8, 0.1, 2.0, 0.1)
        .setVisible(() -> mode.getValue().equals("BowBoost"));
    private final NumberSetting bowBoostTimeout = new NumberSetting("BB Timeout", 1300, 500, 3000, 100)
        .setVisible(() -> mode.getValue().equals("BowBoost"));
    
    // Solid mode settings
    private final NumberSetting solidBoostMultiplier = new NumberSetting("Solid Boost", 2.0, 1.0, 5.0, 0.1)
        .setVisible(() -> mode.getValue().equals("Solid"));
    private final NumberSetting solidTimeout = new NumberSetting("Solid Timeout", 1350, 500, 3000, 100)
        .setVisible(() -> mode.getValue().equals("Solid"));
    
    // DamageFly mode settings
    private final NumberSetting damageFlySlow = new NumberSetting("DF Slow", 1.06, 1.0, 2.0, 0.01)
        .setVisible(() -> mode.getValue().equals("DamageFly"));
    private final NumberSetting damageFlyMotionY = new NumberSetting("DF MotionY", 0.42, 0.1, 1.0, 0.01)
        .setVisible(() -> mode.getValue().equals("DamageFly"));
    
    // InstantLong mode settings
    private final NumberSetting instantSpeed = new NumberSetting("Instant Speed", 6.6, 1.0, 10.0, 0.1)
        .setVisible(() -> mode.getValue().equals("InstantLong"));
    private final NumberSetting instantMotionY = new NumberSetting("Instant MotionY", 0.42, 0.1, 1.0, 0.01)
        .setVisible(() -> mode.getValue().equals("InstantLong"));
    
    // FlagBoost mode settings
    private final NumberSetting flagBoostSpeed = new NumberSetting("Flag Speed", 1.953, 0.5, 5.0, 0.1)
        .setVisible(() -> mode.getValue().equals("FlagBoost"));
    private final NumberSetting flagBoostMotionY = new NumberSetting("Flag MotionY", 0.4229, 0.1, 1.0, 0.01)
        .setVisible(() -> mode.getValue().equals("FlagBoost"));
    private final NumberSetting flagBoostDelay = new NumberSetting("Flag Delay", 100, 50, 500, 10)
        .setVisible(() -> mode.getValue().equals("FlagBoost"));
    private final BooleanSetting flagBoostTimer = new BooleanSetting("Flag Timer", false);
    private final NumberSetting flagTimerSpeed = new NumberSetting("Timer Speed", 1.5, 0.5, 3.0, 0.1)
        .setVisible(() -> mode.getValue().equals("FlagBoost") && flagBoostTimer.getValue());
    private final BooleanSetting flagBoostStrafe = new BooleanSetting("Flag Strafe", true);
    private final BooleanSetting flagBoostOnGround = new BooleanSetting("Only OnGround", false);
    
    // State variables
    private static boolean isFallDamage = false;
    private int ticks = 0;
    private double packetMotionY = 0;
    private static boolean doSpeed = false;
    private static boolean doBow = false;
    private static boolean stopBow = false;
    private static int oldSlot = -1;
    private long lastBoostTime = 0;
    private boolean isDamaged = false;

    public LongJump() {
        super("LongJump", "Enhanced jump distance with various modes", Category.MOVEMENT, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(mode);
        addSetting(autoBow);
        addSetting(groundSpoof);
        addSetting(maxSpeed);
        addSetting(strictMode);
        addSetting(strictDelay);
        
        // LongJump settings
        addSetting(longJumpSpeed);
        
        // BowBoost settings
        addSetting(bowBoostSpeed);
        addSetting(bowBoostTimeout);
        
        // Solid settings
        addSetting(solidBoostMultiplier);
        addSetting(solidTimeout);
        
        // DamageFly settings
        addSetting(damageFlySlow);
        addSetting(damageFlyMotionY);
        
        // InstantLong settings
        addSetting(instantSpeed);
        addSetting(instantMotionY);
        
        // FlagBoost settings
        addSetting(flagBoostSpeed);
        addSetting(flagBoostMotionY);
        addSetting(flagBoostDelay);
        
        flagBoostTimer.setVisible(() -> mode.getValue().equals("FlagBoost"));
        addSetting(flagBoostTimer);
        addSetting(flagTimerSpeed);
        
        flagBoostStrafe.setVisible(() -> mode.getValue().equals("FlagBoost"));
        addSetting(flagBoostStrafe);
        
        flagBoostOnGround.setVisible(() -> mode.getValue().equals("FlagBoost"));
        addSetting(flagBoostOnGround);
    }

    @Override
    public void onEnable() {
        ticks = 0;
        packetMotionY = 0;
        doSpeed = false;
        doBow = false;
        stopBow = false;
        isFallDamage = false;
        isDamaged = false;
        oldSlot = -1;
        lastBoostTime = 0;
    }

    @Override
    public void onDisable() {
        stopBow = false;
        ticks = 0;
        isFallDamage = false;
        doSpeed = false;
        doBow = false;
        isDamaged = false;
        oldSlot = -1;
        packetMotionY = 0;
        lastBoostTime = 0;
        
        if (mc.player != null) {
            // Reset abilities
            mc.player.getAbilities().flying = false;
            mc.player.getAbilities().setFlySpeed(0.05f);
            
            // Reset step height
            mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT).setBaseValue(0.6);
            
            // Release use key
            mc.options.useKey.setPressed(false);
            
            // Restore old slot if needed
            if (oldSlot != -1 && oldSlot < 9) {
                mc.player.getInventory().selectedSlot = oldSlot;
                oldSlot = -1;
            }
        }
    }

    @Override
    public void onPacketReceive(PacketEvent event) {
        if (mc.player == null || mc.world == null || !isEnabled()) return;

        // Handle FlagBoost teleport packets
        if (event.getPacket() instanceof PlayerPositionLookS2CPacket && mode.getValue().equals("FlagBoost")) {
            try {
                PlayerPositionLookS2CPacket packet = (PlayerPositionLookS2CPacket) event.getPacket();
                
                // Use reflection to access packet fields
                java.lang.reflect.Field xField = packet.getClass().getDeclaredField("x");
                java.lang.reflect.Field yField = packet.getClass().getDeclaredField("y");
                java.lang.reflect.Field zField = packet.getClass().getDeclaredField("z");
                java.lang.reflect.Field teleportIdField = packet.getClass().getDeclaredField("teleportId");
                
                xField.setAccessible(true);
                yField.setAccessible(true);
                zField.setAccessible(true);
                teleportIdField.setAccessible(true);
                
                double x = xField.getDouble(packet);
                double y = yField.getDouble(packet);
                double z = zField.getDouble(packet);
                int teleportId = teleportIdField.getInt(packet);
                
                mc.player.setPosition(x, y, z);
                mc.player.networkHandler.sendPacket(new TeleportConfirmC2SPacket(teleportId));
                flagHop();
                event.cancel();
            } catch (Exception e) {
                // Fallback if reflection fails
                e.printStackTrace();
            }
            return;
        }

        // Handle velocity packets for damage detection
        if (event.getPacket() instanceof EntityVelocityUpdateS2CPacket) {
            EntityVelocityUpdateS2CPacket packet = (EntityVelocityUpdateS2CPacket) event.getPacket();
            if (packet.getEntityId() == mc.player.getId()) {
                packetMotionY = (double) packet.getVelocityY() / 8000.0;
                // Mark as damaged when we receive velocity
                if (!isFallDamage) {
                    isDamaged = true;
                    doSpeed = true;
                    lastBoostTime = System.currentTimeMillis();
                }
            }
        }
        
        // Handle entity status for damage confirmation
        if (event.getPacket() instanceof EntityStatusS2CPacket) {
            EntityStatusS2CPacket packet = (EntityStatusS2CPacket) event.getPacket();
            if (packet.getStatus() == 2 && packet.getEntity(mc.world) == mc.player) {
                if (!isFallDamage) {
                    isDamaged = true;
                    doSpeed = true;
                    lastBoostTime = System.currentTimeMillis();
                }
            }
        }
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || !isEnabled()) return;

        String currentMode = mode.getValue();

        switch (currentMode) {
            case "FlagBoost":
                handleFlagBoost();
                break;
            case "InstantLong":
                handleInstantLong();
                break;
            case "BowBoost":
                handleBowBoost();
                break;
            case "LongJump":
                handleLongJump();
                break;
            case "Solid":
                handleSolid();
                break;
            case "DamageFly":
                handleDamageFly();
                break;
        }
    }

    private void flagHop() {
        if (mc.player == null) return;
        mc.player.setVelocity(mc.player.getVelocity().x, flagBoostMotionY.getValue(), mc.player.getVelocity().z);
        setSpeed(flagBoostSpeed.getValue());
    }

    private void handleFlagBoost() {
        if (mc.player == null) return;
        
        // Only boost on ground if setting enabled
        if (flagBoostOnGround.getValue() && !mc.player.isOnGround()) {
            return;
        }
        
        if (mc.player.getVelocity().y != -0.0784000015258789) {
            lastBoostTime = System.currentTimeMillis();
        }
        
        if (!isMoving() && flagBoostStrafe.getValue()) {
            lastBoostTime = System.currentTimeMillis() - 50;
        }
        
        if (System.currentTimeMillis() - lastBoostTime > flagBoostDelay.getValue()) {
            flagHop();
            
            // Apply timer if enabled
            if (flagBoostTimer.getValue()) {
                // Timer implementation would go here if you have a timer utility
                // For now, we'll just boost more frequently
            }
        }
    }

    private void handleInstantLong() {
        if (mc.player == null) return;
        
        // Detect damage
        if (mc.player.hurtTime > 0 && !isDamaged) {
            isDamaged = true;
            lastBoostTime = System.currentTimeMillis();
        }
        
        // Apply boost when damaged
        if (mc.player.hurtTime == 7 || (isDamaged && mc.player.hurtTime > 0)) {
            setSpeed(instantSpeed.getValue());
            mc.player.setVelocity(mc.player.getVelocity().x, instantMotionY.getValue(), mc.player.getVelocity().z);
        }
        
        // Reset after timeout
        if (isDamaged && System.currentTimeMillis() - lastBoostTime > 2000) {
            isDamaged = false;
        }
    }

    private void handleBowBoost() {
        if (mc.player == null) return;

        // Strict mode delay
        if (strictMode.getValue() && System.currentTimeMillis() - lastBoostTime < strictDelay.getValue()) {
            return;
        }

        // Handle bow shooting logic
        if (autoBow.getValue() && !stopBow && !doSpeed) {
            int bowSlot = getBowSlot();
            if (bowSlot != -1) {
                if (mc.player.getInventory().selectedSlot != bowSlot && !doBow) {
                    oldSlot = mc.player.getInventory().selectedSlot;
                }
                
                if (!doBow) {
                    mc.player.getInventory().selectedSlot = bowSlot;
                    doBow = true;
                }
                
                if (doBow && mc.player.getInventory().selectedSlot == bowSlot) {
                    mc.options.useKey.setPressed(mc.player.getItemUseTime() < 4);
                    if (mc.player.getItemUseTime() > 3) {
                        doBow = false;
                        mc.options.useKey.setPressed(false);
                    }
                }
            }
        }

        // Restore old slot
        if (!doBow && oldSlot != -1 && mc.player.getInventory().selectedSlot != oldSlot) {
            mc.player.getInventory().selectedSlot = oldSlot;
            oldSlot = -1;
        }

        // Apply speed boost after damage
        if (doSpeed && isDamaged) {
            // Check if speed is too high for anti-cheat
            double currentSpeed = getSpeed();
            
            if (mc.player.isOnGround()) {
                // Ground boost
                double yaw = Math.toRadians(mc.player.getYaw());
                double dir1 = -Math.sin(yaw);
                double dir2 = Math.cos(yaw);
                
                if (isMoving()) {
                    if (currentSpeed < 0.08) {
                        setSpeed(0.42);
                    } else if (currentSpeed < maxSpeed.getValue()) {
                        // Gradual acceleration instead of instant
                        double boost = strictMode.getValue() ? 9.8 / 30.0 : 9.8 / 25.0;
                        mc.player.addVelocity(dir1 * boost, 0.0, dir2 * boost);
                    }
                }
                
                // Jump for continued boost
                if (mc.options.jumpKey.isPressed() && !strictMode.getValue()) {
                    mc.player.jump();
                }
            } else {
                // Air boost - maintain speed with limit
                if (currentSpeed > 0.22 && currentSpeed < maxSpeed.getValue()) {
                    double multiplier = strictMode.getValue() ? 1.005 : 1.0082;
                    setSpeed(currentSpeed * multiplier);
                } else if (currentSpeed > 0.1 && currentSpeed < 0.22) {
                    setSpeed(0.22);
                }
            }
        }

        // Reset after timeout
        if (doSpeed && System.currentTimeMillis() - lastBoostTime > bowBoostTimeout.getValue()) {
            doSpeed = false;
            isDamaged = false;
            if (System.currentTimeMillis() - lastBoostTime > (bowBoostTimeout.getValue() + 160) && mc.options.forwardKey.isPressed()) {
                doBow = true;
                lastBoostTime = System.currentTimeMillis();
            }
        }
    }

    private void handleLongJump() {
        if (mc.player == null) return;
        
        // Check if player was damaged (hurtTime > 0 means recently hit)
        if (mc.player.hurtTime > 0 && !isDamaged) {
            isDamaged = true;
            doSpeed = true;
            lastBoostTime = System.currentTimeMillis();
        }
        
        if (mc.player.hurtTime > 0 || isDamaged) {
            // Apply increased air speed
            float currentSpeed = mc.player.getAbilities().getFlySpeed();
            float targetSpeed = longJumpSpeed.getValue().floatValue();
            
            if (currentSpeed != targetSpeed) {
                mc.player.getAbilities().setFlySpeed(targetSpeed);
            }
            
            // Keep boost active while in air
            if (!mc.player.isOnGround() && isMoving()) {
                double currentHSpeed = getSpeed();
                if (currentHSpeed > 0.2) {
                    setSpeed(currentHSpeed * 1.001); // Slight boost to maintain speed
                }
            }
        } else {
            // Reset to normal when not damaged
            if (mc.player.getAbilities().getFlySpeed() != 0.05f) {
                mc.player.getAbilities().setFlySpeed(0.05f);
            }
        }
        
        // Reset damage flag when on ground and timeout
        if (mc.player.isOnGround() && mc.player.hurtTime == 0) {
            if (System.currentTimeMillis() - lastBoostTime > 2000) {
                isDamaged = false;
                doSpeed = false;
            }
        }
    }

    private void handleSolid() {
        if (mc.player == null) return;
        
        // Check for damage - multiple detection methods
        if (mc.player.hurtTime > 0 && !isDamaged) {
            isDamaged = true;
            doSpeed = true;
            lastBoostTime = System.currentTimeMillis();
        }
        
        ticks = mc.player.isOnGround() ? ticks + 1 : 0;
        
        if (doSpeed && isDamaged) {
            mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT).setBaseValue(0.0);
            
            double currentSpeed = getSpeed();
            
            if (mc.player.isOnGround() && ticks > 1) {
                // Ground movement boost with speed limit
                if (currentSpeed < 1.2 && isMoving() && currentSpeed < maxSpeed.getValue()) {
                    double yaw = Math.toRadians(mc.player.getYaw());
                    double dir1 = -Math.sin(yaw);
                    double dir2 = Math.cos(yaw);
                    
                    if (currentSpeed < 0.08) {
                        setSpeed(0.42);
                    } else {
                        // Reduced boost for strict mode
                        double boost = strictMode.getValue() ? 9.8 / 30.0 : 9.8 / 25.0;
                        mc.player.addVelocity(dir1 * boost, 0.0, dir2 * boost);
                    }
                }
                
                // Jump for boost (disabled in strict mode)
                if (mc.options.jumpKey.isPressed() && mc.player.isOnGround() && !strictMode.getValue()) {
                    mc.player.jump();
                }
            } else if (!mc.player.isOnGround() && currentSpeed > 0.2 && currentSpeed < maxSpeed.getValue()) {
                // Air boost with multiplier limit
                double multiplier = strictMode.getValue() ? 1.01 : (solidBoostMultiplier.getValue() / 100.0);
                setSpeed(currentSpeed * multiplier);
            }
            
            if (System.currentTimeMillis() - lastBoostTime > solidTimeout.getValue()) {
                doSpeed = false;
                isDamaged = false;
                mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT).setBaseValue(0.6);
            }
        } else if (!doSpeed) {
            mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT).setBaseValue(0.6);
        }
    }

    private void handleDamageFly() {
        if (mc.player == null) return;

        // Auto bow logic
        if (autoBow.getValue() && !stopBow && !doSpeed) {
            int bowSlot = getBowSlot();
            if (bowSlot != -1 && !doBow) {
                if (mc.player.getInventory().selectedSlot != bowSlot) {
                    oldSlot = mc.player.getInventory().selectedSlot;
                }
                mc.player.getInventory().selectedSlot = bowSlot;
                doBow = true;
            }
            
            if (doBow && mc.player.getInventory().selectedSlot == bowSlot) {
                mc.options.useKey.setPressed(mc.player.getItemUseTime() < 3);
                if (mc.player.getItemUseTime() >= 3) {
                    doBow = false;
                }
            }
        }

        // Restore slot
        if (!doBow && oldSlot != -1) {
            mc.player.getInventory().selectedSlot = oldSlot;
            oldSlot = -1;
            stopBow = true;
        }

        // Ground spoofing for bow charge
        if (!doSpeed && autoBow.getValue() && mc.player.isOnGround()) {
            setSpeed(0.0);
            doBow = true;
        }

        // Apply fly movement after damage
        if (doSpeed && !hasBlockAbove()) {
            stopBow = false;
            ticks = 0;
            
            if (autoBow.getValue()) {
                doBow = false;
            }
            
            if (isDamaged) {
                if (mc.player.isOnGround() && !mc.options.jumpKey.isPressed()) {
                    mc.player.jump();
                }
                
                if (!doBow) {
                    double motionY = mc.player.isOnGround() ? damageFlyMotionY.getValue() : packetMotionY;
                    mc.player.setVelocity(mc.player.getVelocity().x, motionY, mc.player.getVelocity().z);
                    double currentSpeed = getSpeed();
                    if (currentSpeed > 0.1) {
                        setSpeed(currentSpeed / damageFlySlow.getValue());
                    }
                    stopBow = false;
                }
            }
        }
        
        // Timeout check
        if (doSpeed && System.currentTimeMillis() - lastBoostTime > 3000) {
            doSpeed = false;
            isDamaged = false;
            if (mc.player.isOnGround()) {
                doBow = true;
            }
        }
    }

    // Helper methods
    private boolean isMoving() {
        return mc.player != null && (mc.player.input.movementForward != 0 || mc.player.input.movementSideways != 0);
    }

    private double getSpeed() {
        if (mc.player == null) return 0;
        Vec3d vel = mc.player.getVelocity();
        return Math.sqrt(vel.x * vel.x + vel.z * vel.z);
    }

    private void setSpeed(double speed) {
        if (mc.player == null || !isMoving()) return;
        
        // Apply max speed limit
        if (speed > maxSpeed.getValue()) {
            speed = maxSpeed.getValue();
        }
        
        // Strict mode - reduce speed slightly for bypass
        if (strictMode.getValue()) {
            speed *= 0.95;
        }
        
        double forward = mc.player.input.movementForward;
        double strafe = mc.player.input.movementSideways;
        float yaw = mc.player.getYaw();
        
        if (forward == 0.0 && strafe == 0.0) {
            mc.player.setVelocity(0, mc.player.getVelocity().y, 0);
            return;
        }
        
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
        double motionX = (forward * speed * -Math.sin(rad)) + (strafe * speed * Math.cos(rad));
        double motionZ = (forward * speed * Math.cos(rad)) - (strafe * speed * -Math.sin(rad));
        
        mc.player.setVelocity(motionX, mc.player.getVelocity().y, motionZ);
    }

    private int getBowSlot() {
        if (mc.player == null) return -1;
        
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (stack.getItem() instanceof BowItem) {
                return i;
            }
        }
        return -1;
    }

    private boolean hasBlockAbove() {
        if (mc.player == null || mc.world == null) return false;
        return !mc.world.isSpaceEmpty(mc.player.getBoundingBox().offset(0, 1, 0));
    }
}
