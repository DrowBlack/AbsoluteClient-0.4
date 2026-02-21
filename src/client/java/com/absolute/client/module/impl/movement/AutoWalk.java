package com.absolute.client.module.impl.movement;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.glfw.GLFW;

/**
 * AutoWalk Module - Automatically walks forward
 * 
 * Features:
 * - Auto forward movement
 * - Auto sprint option
 * - Auto sneak option
 * - Safe walk (prevents falling off edges)
 */
public class AutoWalk extends Module {
    
    private final BooleanSetting sprint = new BooleanSetting("Sprint", true);
    private final BooleanSetting sneak = new BooleanSetting("Sneak", false);
    private final BooleanSetting safeWalk = new BooleanSetting("Safe Walk", false);
    
    public AutoWalk() {
        super("AutoWalk", "Automatically walks forward", Category.MOVEMENT, GLFW.GLFW_KEY_UNKNOWN);
        
        addSetting(sprint);
        addSetting(sneak);
        addSetting(safeWalk);
    }
    
    @Override
    public void onEnable() {
        super.onEnable();
    }
    
    @Override
    public void onDisable() {
        super.onDisable();
        
        // Reset movement keys when disabled
        if (mc.player != null) {
            KeyBinding.setKeyPressed(mc.options.forwardKey.getDefaultKey(), false);
            KeyBinding.setKeyPressed(mc.options.sprintKey.getDefaultKey(), false);
            KeyBinding.setKeyPressed(mc.options.sneakKey.getDefaultKey(), false);
        }
    }
    
    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;
        
        // Set forward key pressed
        KeyBinding.setKeyPressed(mc.options.forwardKey.getDefaultKey(), true);
        
        // Handle sprint
        if (sprint.getValue()) {
            KeyBinding.setKeyPressed(mc.options.sprintKey.getDefaultKey(), true);
            mc.player.setSprinting(true);
        } else {
            KeyBinding.setKeyPressed(mc.options.sprintKey.getDefaultKey(), false);
        }
        
        // Handle sneak
        if (sneak.getValue()) {
            KeyBinding.setKeyPressed(mc.options.sneakKey.getDefaultKey(), true);
        } else {
            KeyBinding.setKeyPressed(mc.options.sneakKey.getDefaultKey(), false);
        }
    }
    
    /**
     * Check if safe walk is enabled
     * This is used by the SafeWalk mixin
     */
    public boolean isSafeWalkEnabled() {
        return isEnabled() && safeWalk.getValue();
    }
}
