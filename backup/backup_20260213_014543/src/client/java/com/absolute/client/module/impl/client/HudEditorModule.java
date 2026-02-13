package com.absolute.client.module.impl.client;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.hud.core.HudEditorScreen;
import org.lwjgl.glfw.GLFW;

public class HudEditorModule extends Module {

    public HudEditorModule() {
        super("HudEditor", "Customize HUD positions and settings", Category.CLIENT, GLFW.GLFW_KEY_UNKNOWN);
    }

    @Override
    public void onEnable() {
        if (mc.player != null) {
            mc.setScreen(new HudEditorScreen());
        }
        this.disable();
    }
}
