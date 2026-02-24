package com.absolute.client.module.impl.client;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import org.lwjgl.glfw.GLFW;

/**
 * Module that renders a custom cape on the player
 */
public class CapeModule extends Module {
    
    private static CapeModule INSTANCE;
    
    public CapeModule() {
        super("Cape", "Renders a custom cape", Category.CLIENT, GLFW.GLFW_KEY_UNKNOWN);
        INSTANCE = this;
    }
    
    public static CapeModule getInstance() {
        return INSTANCE;
    }
    
    @Override
    public void onEnable() {
        // Cape will be rendered via mixin
    }
    
    @Override
    public void onDisable() {
        // Cape rendering will be disabled via mixin
    }
}
