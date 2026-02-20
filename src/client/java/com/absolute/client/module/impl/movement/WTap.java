package com.absolute.client.module.impl.movement;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.NumberSetting;
import org.lwjgl.glfw.GLFW;

public class WTap extends Module {

    public final NumberSetting chance = new NumberSetting("Chance", 100.0, 0.0, 100.0, 1.0);
    public final NumberSetting holdLength = new NumberSetting("Hold Length", 100.0, 0.0, 400.0, 10.0);
    public final NumberSetting reaction = new NumberSetting("Reaction", 15.0, 0.0, 50.0, 1.0);

    private boolean waitingToRelease = false;
    private boolean waitingToPress = false;
    private long attackTime = 0;
    private long releaseTime = 0;

    private static WTap instance;

    public WTap() {
        super("WTap", "Releases W and holds it again for more knockback", Category.MOVEMENT, 0);
        addSetting(chance);
        addSetting(holdLength);
        addSetting(reaction);
        instance = this;
    }

    public static WTap getInstance() {
        return instance;
    }

    public void onAttack() {
        if (!isEnabled() || mc.player == null) return;
        
        if (!mc.player.isSprinting() || !mc.options.forwardKey.isPressed()) return;

        if (Math.random() * 100.0 <= chance.getValue().doubleValue()) {
            waitingToRelease = true;
            attackTime = System.currentTimeMillis();
        }
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.getWindow() == null) return;

        if (GLFW.glfwGetKey(mc.getWindow().getHandle(), GLFW.GLFW_KEY_W) != GLFW.GLFW_PRESS) {
            waitingToRelease = false;
            waitingToPress = false;
            return;
        }

        long currentTime = System.currentTimeMillis();

        if (waitingToRelease) {
            if (currentTime - attackTime >= reaction.getValue().longValue()) {
                mc.options.forwardKey.setPressed(false); 
                waitingToRelease = false;
                waitingToPress = true;
                releaseTime = currentTime;
            }
        }

        if (waitingToPress) {
            if (currentTime - releaseTime >= holdLength.getValue().longValue()) {
                mc.options.forwardKey.setPressed(true); 
                waitingToPress = false;
            }
        }
    }

    @Override
    public void onDisable() {
        waitingToRelease = false;
        waitingToPress = false;
    }
}