package com.absolute.client.module.impl.misc;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.StringSetting;
import org.lwjgl.glfw.GLFW;

public class NameProtect extends Module {
    public static final StringSetting newName = new StringSetting("Name", "Hell_Raider");
    public static final BooleanSetting hideFriends = new BooleanSetting("HideFriends", true);
    
    private static NameProtect INSTANCE;

    public NameProtect() {
        super("NameProtect", "Hides your name locally", Category.MISC, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(newName);
        addSetting(hideFriends);
        INSTANCE = this;
    }
    
    public static NameProtect getInstance() {
        return INSTANCE;
    }

    public static String getCustomName(String originalName) {
        if (INSTANCE == null || !INSTANCE.isEnabled()) return originalName;
        return newName.getValue().replaceAll("&", "\u00a7");
    }
}
