package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;

/**
 * ViewModel module for customizing first-person hand rendering.
 * Allows independent control of main hand and offhand transformations.
 */
public class ViewModel extends Module {

    // Main Hand Settings
    private final BooleanSetting mainHandEnabled = new BooleanSetting("MainHand", true);
    
    // Main Hand Translation
    private final NumberSetting mainHandX = new NumberSetting("MH X", 0.0, -2.0, 2.0, 0.01);
    private final NumberSetting mainHandY = new NumberSetting("MH Y", 0.0, -2.0, 2.0, 0.01);
    private final NumberSetting mainHandZ = new NumberSetting("MH Z", 0.0, -2.0, 2.0, 0.01);
    
    // Main Hand Rotation
    private final NumberSetting mainHandPitch = new NumberSetting("MH Pitch", 0.0, -180.0, 180.0, 1.0);
    private final NumberSetting mainHandYaw = new NumberSetting("MH Yaw", 0.0, -180.0, 180.0, 1.0);
    private final NumberSetting mainHandRoll = new NumberSetting("MH Roll", 0.0, -180.0, 180.0, 1.0);
    
    // Main Hand Scale
    private final NumberSetting mainHandScaleX = new NumberSetting("MH Scale X", 1.0, 0.1, 3.0, 0.05);
    private final NumberSetting mainHandScaleY = new NumberSetting("MH Scale Y", 1.0, 0.1, 3.0, 0.05);
    private final NumberSetting mainHandScaleZ = new NumberSetting("MH Scale Z", 1.0, 0.1, 3.0, 0.05);
    
    // Offhand Settings
    private final BooleanSetting offHandEnabled = new BooleanSetting("OffHand", true);
    
    // Offhand Translation
    private final NumberSetting offHandX = new NumberSetting("OH X", 0.0, -2.0, 2.0, 0.01);
    private final NumberSetting offHandY = new NumberSetting("OH Y", 0.0, -2.0, 2.0, 0.01);
    private final NumberSetting offHandZ = new NumberSetting("OH Z", 0.0, -2.0, 2.0, 0.01);
    
    // Offhand Rotation
    private final NumberSetting offHandPitch = new NumberSetting("OH Pitch", 0.0, -180.0, 180.0, 1.0);
    private final NumberSetting offHandYaw = new NumberSetting("OH Yaw", 0.0, -180.0, 180.0, 1.0);
    private final NumberSetting offHandRoll = new NumberSetting("OH Roll", 0.0, -180.0, 180.0, 1.0);
    
    // Offhand Scale
    private final NumberSetting offHandScaleX = new NumberSetting("OH Scale X", 1.0, 0.1, 3.0, 0.05);
    private final NumberSetting offHandScaleY = new NumberSetting("OH Scale Y", 1.0, 0.1, 3.0, 0.05);
    private final NumberSetting offHandScaleZ = new NumberSetting("OH Scale Z", 1.0, 0.1, 3.0, 0.05);
    
    // Animation Settings
    private final BooleanSetting modifySwing = new BooleanSetting("Modify Swing", false);
    private final NumberSetting swingSpeed = new NumberSetting("Swing Speed", 1.0, 0.1, 3.0, 0.1);
    private final NumberSetting swingAmount = new NumberSetting("Swing Amount", 1.0, 0.0, 2.0, 0.1);

    public ViewModel() {
        super("ViewModel", "Customize first-person hand rendering", Category.RENDER, 0);
        
        // Add Main Hand settings
        addSetting(mainHandEnabled);
        addSetting(mainHandX.setVisible(() -> mainHandEnabled.getValue()));
        addSetting(mainHandY.setVisible(() -> mainHandEnabled.getValue()));
        addSetting(mainHandZ.setVisible(() -> mainHandEnabled.getValue()));
        addSetting(mainHandPitch.setVisible(() -> mainHandEnabled.getValue()));
        addSetting(mainHandYaw.setVisible(() -> mainHandEnabled.getValue()));
        addSetting(mainHandRoll.setVisible(() -> mainHandEnabled.getValue()));
        addSetting(mainHandScaleX.setVisible(() -> mainHandEnabled.getValue()));
        addSetting(mainHandScaleY.setVisible(() -> mainHandEnabled.getValue()));
        addSetting(mainHandScaleZ.setVisible(() -> mainHandEnabled.getValue()));
        
        // Add Offhand settings
        addSetting(offHandEnabled);
        addSetting(offHandX.setVisible(() -> offHandEnabled.getValue()));
        addSetting(offHandY.setVisible(() -> offHandEnabled.getValue()));
        addSetting(offHandZ.setVisible(() -> offHandEnabled.getValue()));
        addSetting(offHandPitch.setVisible(() -> offHandEnabled.getValue()));
        addSetting(offHandYaw.setVisible(() -> offHandEnabled.getValue()));
        addSetting(offHandRoll.setVisible(() -> offHandEnabled.getValue()));
        addSetting(offHandScaleX.setVisible(() -> offHandEnabled.getValue()));
        addSetting(offHandScaleY.setVisible(() -> offHandEnabled.getValue()));
        addSetting(offHandScaleZ.setVisible(() -> offHandEnabled.getValue()));
        
        // Add Animation settings
        addSetting(modifySwing);
        addSetting(swingSpeed.setVisible(() -> modifySwing.getValue()));
        addSetting(swingAmount.setVisible(() -> modifySwing.getValue()));
    }

    // Main Hand Getters
    public boolean isMainHandEnabled() { return mainHandEnabled.getValue(); }
    public double getMainHandX() { return mainHandX.getValue(); }
    public double getMainHandY() { return mainHandY.getValue(); }
    public double getMainHandZ() { return mainHandZ.getValue(); }
    public double getMainHandPitch() { return mainHandPitch.getValue(); }
    public double getMainHandYaw() { return mainHandYaw.getValue(); }
    public double getMainHandRoll() { return mainHandRoll.getValue(); }
    public double getMainHandScaleX() { return mainHandScaleX.getValue(); }
    public double getMainHandScaleY() { return mainHandScaleY.getValue(); }
    public double getMainHandScaleZ() { return mainHandScaleZ.getValue(); }
    
    // Offhand Getters
    public boolean isOffHandEnabled() { return offHandEnabled.getValue(); }
    public double getOffHandX() { return offHandX.getValue(); }
    public double getOffHandY() { return offHandY.getValue(); }
    public double getOffHandZ() { return offHandZ.getValue(); }
    public double getOffHandPitch() { return offHandPitch.getValue(); }
    public double getOffHandYaw() { return offHandYaw.getValue(); }
    public double getOffHandRoll() { return offHandRoll.getValue(); }
    public double getOffHandScaleX() { return offHandScaleX.getValue(); }
    public double getOffHandScaleY() { return offHandScaleY.getValue(); }
    public double getOffHandScaleZ() { return offHandScaleZ.getValue(); }
    
    // Animation Getters
    public boolean isModifySwing() { return modifySwing.getValue(); }
    public double getSwingSpeed() { return swingSpeed.getValue(); }
    public double getSwingAmount() { return swingAmount.getValue(); }
}
