package com.absolute.client.module.impl.client;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.ui.clickgui.ClickGUI;
import org.lwjgl.glfw.GLFW;

public class ClickGuiModule extends Module {
    
    // GUI STYLE AYARI
    public final ModeSetting guiStyle = new ModeSetting("GUI Style", "Classic", "Classic", "Modern", "Shader");
    
    // THEME AYARLARI
    public final ModeSetting theme = new ModeSetting("Theme", "Absolute", "Absolute", "Dark", "Blood", "Ocean", "Custom");
    public final ColorSetting customColor = new ColorSetting("Custom Color", 0xFF50FF96);
    
    // HUD EDITOR BUTONU
    public final BooleanSetting hudEditor = new BooleanSetting("HUD Editor", false);
    
    // ========== SHADER GUI AYARLARI (Sadece Shader GUI'de görünür) ==========
    
    // Panel Rengi
    public final ColorSetting shaderPanelColor = new ColorSetting("Panel Color", 0xFF121216); // rgba(18, 18, 22, 255)
    
    // Panel Siyahlığı (Darkness) - REMOVED, using color picker instead
    // public final NumberSetting shaderDarkness = new NumberSetting("Panel Darkness", 18, 5, 50, 1);
    
    // Panel Şeffaflığı (Transparency)
    public final NumberSetting shaderAlpha = new NumberSetting("Panel Alpha", 235, 150, 255, 5);
    
    // Blur Efekti
    public final BooleanSetting shaderBlur = new BooleanSetting("Background Blur", false);
    public final NumberSetting shaderBlurAmount = new NumberSetting("Blur Amount", 10, 5, 30, 1);
    
    // Animasyonlar
    public final BooleanSetting shaderAnimations = new BooleanSetting("Animations", false);
    
    // Border Kalınlığı
    public final NumberSetting shaderBorderWidth = new NumberSetting("Border Width", 1, 0, 3, 0.5);
    
    // Gölge Yoğunluğu
    public final NumberSetting shaderShadowStrength = new NumberSetting("Shadow Strength", 100, 0, 150, 10);
    
    // Singleton instance for easy access
    private static ClickGuiModule instance;
    
    public static ClickGuiModule getInstance() {
        return instance;
    }

    public ClickGuiModule() {
        super("ClickGUI", "Opens the Absolute Client GUI", Category.CLIENT, GLFW.GLFW_KEY_RIGHT_SHIFT);
        
        instance = this;

        // Eger tema Custom degilse, renk seciciyi gizle
        customColor.setVisible(() -> theme.is("Custom"));
        
        // Shader GUI ayarlarını sadece Shader GUI seçiliyse göster
        shaderPanelColor.setVisible(() -> guiStyle.is("Shader"));
        shaderAlpha.setVisible(() -> guiStyle.is("Shader"));
        shaderBlur.setVisible(() -> guiStyle.is("Shader"));
        shaderBlurAmount.setVisible(() -> guiStyle.is("Shader") && shaderBlur.getValue());
        shaderAnimations.setVisible(() -> guiStyle.is("Shader"));
        shaderBorderWidth.setVisible(() -> guiStyle.is("Shader"));
        shaderShadowStrength.setVisible(() -> guiStyle.is("Shader"));

        addSetting(guiStyle);
        addSetting(theme);
        addSetting(customColor);
        addSetting(hudEditor);
        
        // Shader GUI ayarları
        addSetting(shaderPanelColor);
        addSetting(shaderAlpha);
        addSetting(shaderBlur);
        addSetting(shaderBlurAmount);
        addSetting(shaderAnimations);
        addSetting(shaderBorderWidth);
        addSetting(shaderShadowStrength);
    }

    @Override
    public void onEnable() {
        if (mc.player != null) {
            // GUI Style'a gore GUI ac
            if (guiStyle.is("Shader")) {
                mc.setScreen(new com.absolute.client.ui.shadergui.ShaderClickGUI());
            } else if (guiStyle.is("Modern")) {
                mc.setScreen(new com.absolute.client.ui.modernclickgui.ModernClickGUI());
            } else {
                ClickGUI gui = new ClickGUI();
                // HudEditor ayari aciksa, menuyu direkt hud modunda baslat!
                gui.hudEditorMode = hudEditor.getValue(); 
                mc.setScreen(gui);
            }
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
        if (mc.currentScreen instanceof ClickGUI || 
            mc.currentScreen instanceof com.absolute.client.ui.modernclickgui.ModernClickGUI ||
            mc.currentScreen instanceof com.absolute.client.ui.shadergui.ShaderClickGUI) {
            mc.setScreen(null);
        }
    }
}
