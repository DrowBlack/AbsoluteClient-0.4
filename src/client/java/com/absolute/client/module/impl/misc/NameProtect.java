package com.absolute.client.module.impl.misc;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.StringSetting;
import org.lwjgl.glfw.GLFW;

public class NameProtect extends Module {
    public final StringSetting customName = new StringSetting("Name", "Player");
    public final BooleanSetting hideFriends = new BooleanSetting("Hide Friends", false);
    
    private static NameProtect INSTANCE;

    public NameProtect() {
        super("NameProtect", "Hides your name locally", Category.MISC, GLFW.GLFW_KEY_UNKNOWN);
        addSetting(customName);
        addSetting(hideFriends);
        INSTANCE = this;
    }
    
    public static NameProtect getInstance() {
        return INSTANCE;
    }

    /**
     * Get the custom name with formatting applied
     */
    public String getCustomName() {
        if (!isEnabled()) {
            return mc.getSession().getUsername();
        }
        return applyFormatting(customName.getValue());
    }

    /**
     * Get protected name for any player
     * @param originalName The original player name
     * @return Protected name if applicable, otherwise original name
     */
    public String getProtectedName(String originalName) {
        if (!isEnabled()) {
            return originalName;
        }

        // Replace self
        if (isSelf(originalName)) {
            return applyFormatting(customName.getValue());
        }

        // Replace friends if enabled
        if (hideFriends.getValue() && isFriend(originalName)) {
            return applyFormatting(customName.getValue());
        }

        return originalName;
    }

    /**
     * Apply color code formatting
     */
    private String applyFormatting(String name) {
        return name.replace('&', '§');
    }

    /**
     * Check if name is the current player
     */
    private boolean isSelf(String name) {
        if (mc.getSession() == null) return false;
        return name.equals(mc.getSession().getUsername());
    }

    /**
     * Check if name is a friend
     * TODO: Implement friend system integration
     */
    private boolean isFriend(String name) {
        // Friend system not implemented yet
        // You can add friend manager integration here
        return false;
    }

    /**
     * Static method for easy access from mixins
     */
    public static String protect(String originalName) {
        if (INSTANCE == null || !INSTANCE.isEnabled()) {
            return originalName;
        }
        return INSTANCE.getProtectedName(originalName);
    }
}
