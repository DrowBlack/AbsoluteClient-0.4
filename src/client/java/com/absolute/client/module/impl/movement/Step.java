package com.absolute.client.module.impl.movement;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import org.lwjgl.glfw.GLFW;

public class Step extends Module {
    private final NumberSetting height = new NumberSetting("Height", 2.0, 0.6, 10.0, 0.1);
    private final BooleanSetting reverse = new BooleanSetting("Reverse", false);
    private final NumberSetting reverseSpeed = new NumberSetting("RevSpeed", 1.0, 0.1, 5.0, 0.1).setVisible(reverse::getValue);
    private final ModeSetting mode = new ModeSetting("Mode", "Vanilla", "Vanilla"); // Placeholder for future modes like NCP

    public Step() {
        super("Step", "Allows you to step up blocks", Category.MOVEMENT, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(height);
        addSetting(mode);
        addSetting(reverse);
        addSetting(reverseSpeed);
    }
    
    @Override
    public void onDisable() {
        if (mc.player != null) {
            mc.player.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.STEP_HEIGHT).setBaseValue(0.6f);
        }
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;

        if (mode.is("Vanilla")) {
            mc.player.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.STEP_HEIGHT).setBaseValue(height.getValue());
        }
        
        if (reverse.getValue()) {
            performReverseStep();
        }
    }
    
    private void performReverseStep() {
        if (mc.player.isOnGround() || mc.player.isSubmergedInWater() || mc.player.isInLava() || mc.player.isHoldingOntoLadder()) {
            return;
        }
        
        if (mc.options.jumpKey.isPressed()) {
            return;
        }

        // Only reverse step if we are slightly off the ground (e.g. walking down)
        // Check 1 block range below
        if (!mc.world.isSpaceEmpty(mc.player.getBoundingBox().offset(0.0, -2.0, 0.0))) {
             // Avoid pulling down if we are jumping (positive Y velocity)
             if (mc.player.getVelocity().y > 0) return;
             
             mc.player.setVelocity(mc.player.getVelocity().x, -reverseSpeed.getValue(), mc.player.getVelocity().z);
        }
    }
}
