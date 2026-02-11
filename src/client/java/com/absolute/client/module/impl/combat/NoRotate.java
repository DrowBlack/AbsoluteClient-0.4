package com.absolute.client.module.impl.combat;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import org.lwjgl.glfw.GLFW;

public class NoRotate extends Module {
    public NoRotate() {
        super("NoRotate", "Server-side rotations only (Silent)", Category.MISC, GLFW.GLFW_KEY_UNKNOWN);
    }
}
