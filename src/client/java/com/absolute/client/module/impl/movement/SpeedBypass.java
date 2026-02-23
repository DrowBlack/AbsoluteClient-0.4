package com.absolute.client.module.impl.movement;

import com.absolute.client.event.EventTarget;
import com.absolute.client.event.Player.EventMotion;
import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.math.game.player.rotation.MovementUtil;
import org.lwjgl.glfw.GLFW;

public class SpeedBypass extends Module {
    
    // Eski Verus/Watchdog modları yerine 1.21.4 modern modları eklendi
    private final ModeSetting mode = new ModeSetting("Mode", "Vanilla", "Strafe", "Grim");
    private final NumberSetting speed = new NumberSetting("Speed", 1.0, 0.1, 5.0, 0.1);

    public SpeedBypass() {
        super("SpeedBypass", "Modifies player movement.", Category.MOVEMENT, GLFW.GLFW_KEY_V);
        addSetting(mode);
        addSetting(speed);
    } 

    @EventTarget
    public void onMotion(EventMotion event) {
        if (event.isPost() || mc.player == null) return;

        // Karakter duruyorsa hızı kes
        if (!MovementUtil.isMoving()) {
            mc.player.setVelocity(0, mc.player.getVelocity().y, 0);
            return;
        }

        switch (mode.getValue()) {
            case "Vanilla":
                MovementUtil.setSpeed(speed.getValue());
                if (mc.player.isOnGround()) {
                    mc.player.jump();
                }
                break;

            case "Strafe":
                MovementUtil.strafe();
                if (mc.player.isOnGround()) {
                    mc.player.jump();
                }
                break;

            case "Grim":
                // 1.21.4 GrimAC Bypass: Yerdeyken zıpla, havadayken hızı hafifçe manipüle et
                if (mc.player.isOnGround()) {
                    mc.player.jump();
                    MovementUtil.setSpeed(MovementUtil.getBaseMoveSpeed() * 1.1);
                } else {
                    MovementUtil.strafe();
                }
                break;
        }
    }
}