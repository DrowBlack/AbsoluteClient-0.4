package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.settings.BooleanSetting;

/**
 * CustomFOV - Allows customization of field of view
 */
public class CustomFOV extends Module {
    
    private final NumberSetting fov = new NumberSetting("FOV", 90.0, 30.0, 180.0, 1.0);
    private final BooleanSetting modifyHandFOV = new BooleanSetting("Modify Hand FOV", false);
    private final NumberSetting handFOV = new NumberSetting("Hand FOV", 1.0, 0.1, 2.0, 0.05);
    
    private double originalFOV = 90.0;
    
    public CustomFOV() {
        super("CustomFOV", "Customize your field of view", Category.RENDER, 0);
        addSetting(fov);
        addSetting(modifyHandFOV);
        addSetting(handFOV);
    }
    
    @Override
    public void onEnable() {
        if (mc.options != null) {
            originalFOV = mc.options.getFov().getValue();
        }
    }
    
    @Override
    public void onDisable() {
        if (mc.options != null) {
            mc.options.getFov().setValue((int) originalFOV);
        }
    }
    
    @Override
    public void onTick() {
        if (mc.options != null) {
            mc.options.getFov().setValue(fov.getValue().intValue());
        }
    }
    
    public double getFOV() {
        return fov.getValue();
    }
    
    public boolean shouldModifyHandFOV() {
        return isEnabled() && modifyHandFOV.getValue();
    }
    
    public double getHandFOV() {
        return handFOV.getValue();
    }
}
