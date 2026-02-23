package com.absolute.client.module.impl.client;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import org.lwjgl.glfw.GLFW;

public class HudEditorModule extends Module {
    public HudEditorModule() {
        super("HudEditor", "Edit HUD positions (Right click in ClickGUI)", Category.CLIENT, GLFW.GLFW_KEY_UNKNOWN); // In CLIENT Category
    }

    @Override
    public void onEnable() {
        if (mc.currentScreen == null || mc.currentScreen instanceof com.absolute.client.ui.clickgui.ClickGUI) {
            mc.setScreen(new com.absolute.client.ui.clickgui.HudEditorScreen());
        }
        toggle(); // Turn off immediately
    }
}
