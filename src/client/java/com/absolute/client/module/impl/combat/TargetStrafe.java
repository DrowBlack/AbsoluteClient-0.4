package com.absolute.client.module.impl.combat;

import com.absolute.client.event.EventTarget;
import com.absolute.client.event.Player.EventMoveInput;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.module.impl.combat.Aura;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;

import net.minecraft.entity.LivingEntity;
import org.lwjgl.glfw.GLFW;

public class TargetStrafe extends Module {
    public static TargetStrafe INSTANCE;

    private final NumberSetting range = new NumberSetting("Stop Range", 4.0, 1.0, 8.0, 0.1);
    private final BooleanSetting jump = new BooleanSetting("Auto Jump", true);
    
    private final BooleanSetting spiral = new BooleanSetting("Spiral", true);
    private final NumberSetting spiralRange = new NumberSetting("Spiral Range", 2.5, 0.5, 6.0, 0.1);

    private float direction = 1.0f;

    public TargetStrafe() {
        super("TargetStrafe", "Automatically strafes around the target safely.", Category.MOVEMENT, GLFW.GLFW_KEY_UNKNOWN);
        INSTANCE = this;

        addSetting(range);
        addSetting(jump);
        addSetting(spiral);
        addSetting(spiralRange);
    }

    @EventTarget
    public void onMoveInput(EventMoveInput event) {
        if (mc.player == null || mc.world == null) return;

        if (Aura.INSTANCE == null || !Aura.INSTANCE.isEnabled() || Aura.INSTANCE.getTarget() == null) {
            return;
        }

        LivingEntity target = Aura.INSTANCE.getTarget();
        double distance = mc.player.distanceTo(target);

        // --- NC+ & MOVE CHECK BYPASS ---
        // Sadece yerdeyken (veya blok çarptığında) yön değiştir.
        // Havadayken anlık yön değiştirmek "Unexpected Horizontal" logu düşürür.
        if (mc.player.horizontalCollision && mc.player.isOnGround()) {
            direction = -direction;
        }

        float forward = 0.0f;
        float strafe = 0.0f;

        if (distance > range.getValue()) {
            forward = 1.0f;
        } else {
            if (spiral.getValue()) {
                strafe = direction;
                double sRange = spiralRange.getValue();
                
                // Yumuşak mesafe koruma (Ani hız/input değişimlerini önler)
                if (distance > sRange + 0.4) {
                    forward = 0.8f; 
                } else if (distance < sRange - 0.4) {
                    forward = -0.8f;
                }
            }
        }

        boolean isMoving = forward != 0.0f || strafe != 0.0f;
        
        // Zıplama mantığı
        if (jump.getValue() && isMoving && mc.player.isOnGround()) {
            mc.player.jump();
        }

        if (isMoving) {
            event.setForward(forward);
            event.setStrafe(strafe);
        }
    }
}