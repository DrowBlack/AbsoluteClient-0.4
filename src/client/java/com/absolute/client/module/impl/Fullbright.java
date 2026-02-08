package com.absolute.client.module.impl;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.client.option.SimpleOption;
import org.lwjgl.glfw.GLFW;

public class Fullbright extends Module {
    private final NumberSetting gammaLevel = new NumberSetting("Gamma", 100, 1, 100, 1);
    private double oldGamma;

    public Fullbright() {
        super("Fullbright", "Maximize brightness", Category.RENDER, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(gammaLevel);
    }

    @Override
    public void onEnable() {
        oldGamma = mc.options.getGamma().getValue();
        mc.options.getGamma().setValue(gammaLevel.getValue());
    }

    @Override
    public void onDisable() {
        mc.options.getGamma().setValue(oldGamma);
    }
}
