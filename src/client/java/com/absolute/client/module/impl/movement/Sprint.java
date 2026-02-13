package com.absolute.client.module.impl.movement;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ModeSetting;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.glfw.GLFW;

public class Sprint extends Module {
    private final ModeSetting mode = new ModeSetting("Mode", "Vanilla", "Vanilla", "Instant", "Rage");

    public Sprint() {
        super("Sprint", "Automatically sprints for you", Category.MOVEMENT, GLFW.GLFW_KEY_V);
        addSetting(mode);
    }

    @Override
    public void onTick() {
        if (mc.player == null)
            return;

        switch (mode.getValue()) {
            case "Vanilla":
                if (mc.player.forwardSpeed > 0 && !mc.player.isSneaking() && !mc.player.horizontalCollision
                        && mc.player.getHungerManager().getFoodLevel() > 6) {
                    mc.player.setSprinting(true);
                }
                break;
            case "Instant":
                if (mc.player.getVelocity().length() > 0 && !mc.player.isSneaking() && !mc.player.horizontalCollision) {
                    mc.player.setSprinting(true);
                }
                break;
            case "Rage":
                if ((mc.player.forwardSpeed != 0 || mc.player.sidewaysSpeed != 0) && !mc.player.isSneaking()
                        && !mc.player.horizontalCollision) {
                    mc.player.setSprinting(true);
                }
                break;
        }
    }

    @Override
    public void onDisable() {
        if (mc.player != null) {
            mc.player.setSprinting(false);
        }
    }
}
