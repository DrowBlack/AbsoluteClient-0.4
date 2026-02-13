package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import org.lwjgl.glfw.GLFW;

public class Chams extends Module {
    public static boolean active = false;

    public Chams() {
        super("Chams", "See entities through walls", Category.RENDER, GLFW.GLFW_KEY_UNKNOWN);
    }

    @Override
    public void onEnable() {
        active = true;
    }

    @Override
    public void onDisable() {
        active = false;
    }
}
