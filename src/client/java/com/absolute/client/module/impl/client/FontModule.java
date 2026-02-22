package com.absolute.client.module.impl.client;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.font.FontRenderer;
import com.absolute.client.font.FontRenderers;
import org.lwjgl.glfw.GLFW;

public class FontModule extends Module {
    public final ModeSetting font = new ModeSetting("Font", "Comfortaa", "Comfortaa", "SF Bold", "SF Medium", "Profont",
            "Monsterrat", "Glitched");

    private static FontModule instance;

    public FontModule() {
        super("Font", "Custom fonts for the client", Category.CLIENT, GLFW.GLFW_KEY_UNKNOWN);
        instance = this;
        addSetting(font);

        try {
            FontRenderers.settings = FontRenderers.create(20, "comfortaa"); // comfortaa replacement
            FontRenderers.sf_bold = FontRenderers.create(20, "sf_bold");
            FontRenderers.sf_medium = FontRenderers.create(20, "sf_medium");
            FontRenderers.profont = FontRenderers.create(20, "profont");
            FontRenderers.monsterrat = FontRenderers.create(20, "monsterrat");
            FontRenderers.thglitch = FontRenderers.create(20, "glitched");
        } catch (Exception e) {
            System.err.println("Failed to load fonts!");
            e.printStackTrace();
        }
    }

    public static FontModule getInstance() {
        return instance;
    }

    public FontRenderer getCurrentFont() {
        switch (font.getValue()) {
            case "Comfortaa":
                return FontRenderers.settings;
            case "SF Bold":
                return FontRenderers.sf_bold;
            case "SF Medium":
                return FontRenderers.sf_medium;
            case "Profont":
                return FontRenderers.profont;
            case "Monsterrat":
                return FontRenderers.monsterrat;
            case "Glitched":
                return FontRenderers.thglitch;
            default:
                return FontRenderers.settings;
        }
    }
}
