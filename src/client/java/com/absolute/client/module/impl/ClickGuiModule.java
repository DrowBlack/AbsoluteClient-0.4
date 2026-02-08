package com.absolute.client.module.impl;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.ui.ClickGUI;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;

public class ClickGuiModule extends Module {
    public static ModeSetting theme;
    public static ColorSetting activeColor;

    public ClickGuiModule() {
        super("ClickGUI", "Opens the Click GUI", Category.CLIENT, GLFW.GLFW_KEY_RIGHT_SHIFT);
        theme = new ModeSetting("Theme", "Dark", "Dark", "Light", "Rainbow");
        activeColor = new ColorSetting("Active Color", 0xFF800080); // Purple default
        addSetting(theme);
        addSetting(activeColor);
    }

    @Override
    public void onEnable() {
        if (mc.player != null) {
            mc.setScreen(new ClickGUI());
        }
    }

    @Override
    public void onDisable() {
        if (mc.currentScreen instanceof ClickGUI) {
            mc.setScreen(null);
        }
    }
}
