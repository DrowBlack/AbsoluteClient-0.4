package com.absolute.client.module.impl.client;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.ui.clickgui.ClickGUI;
import org.lwjgl.glfw.GLFW;

public class ClickGuiModule extends Module {
    
    // YENI CLICK GUI AYARLARI
    public final ModeSetting theme = new ModeSetting("Theme", "Absolute", "Absolute", "Dark", "Blood", "Ocean", "Custom");
    public final ColorSetting customColor = new ColorSetting("Custom Color", 0xFF50FF96);
    
    // HUD EDITOR BUTONU BURADA!
    public final BooleanSetting hudEditor = new BooleanSetting("HUD Editor", false);

    public ClickGuiModule() {
        super("ClickGUI", "Opens the Absolute Client GUI", Category.CLIENT, GLFW.GLFW_KEY_RIGHT_SHIFT);

        // Eger tema Custom degilse, renk seciciyi gizle
        customColor.setVisible(() -> theme.is("Custom"));

        addSetting(theme);
        addSetting(customColor);
        addSetting(hudEditor);
    }

    @Override
    public void onEnable() {
        if (mc.player != null) {
            // Client'i acarken yeni ClickGUI'yi cagiriyoruz.
            ClickGUI gui = new ClickGUI();
            // HudEditor ayari aciksa, menuyu direkt hud modunda baslat!
            gui.hudEditorMode = hudEditor.getValue(); 
            mc.setScreen(gui);
        }
    }

    public int getThemeColor() {
        switch (theme.getValue()) {
            case "Absolute":
                return 0xFF50FF96;
            case "Dark":
                return 0xFF6C63FF;
            case "Blood":
                return 0xFFFF3333;
            case "Ocean":
                return 0xFF3399FF;
            case "Custom":
                return customColor.getRGB();
            default:
                return 0xFF50FF96;
        }
    }

    @Override
    public void onDisable() {
        if (mc.currentScreen instanceof ClickGUI) {
            mc.setScreen(null);
        }
    }
}