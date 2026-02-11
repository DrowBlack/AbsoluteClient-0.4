package com.absolute.client.module.impl.client;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.ui.terminal.TerminalScreen;
import org.lwjgl.glfw.GLFW;

public class TerminalModule extends Module {
    public TerminalModule() {
        super("Terminal", "Client Command Terminal", Category.CLIENT, GLFW.GLFW_KEY_UNKNOWN);
    }

    @Override
    public void onEnable() {
        if (mc.currentScreen == null) {
            mc.setScreen(new TerminalScreen());
        }
    }

    @Override
    public void onDisable() {
        if (mc.currentScreen instanceof TerminalScreen) {
            mc.setScreen(null);
        }
    }
}
