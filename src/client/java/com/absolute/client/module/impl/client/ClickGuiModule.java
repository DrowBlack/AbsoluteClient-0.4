package com.absolute.client.module.impl.client;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.ui.ClickGUI;
import org.lwjgl.glfw.GLFW;

/**
 * Module that opens/closes the premium ClickGUI.
 */
public class ClickGuiModule extends Module {

    public ClickGuiModule() {
        super("ClickGUI", "Opens the Click GUI", Category.CLIENT, GLFW.GLFW_KEY_RIGHT_SHIFT);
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
