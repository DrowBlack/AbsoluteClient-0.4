package com.absolute.client.module.impl.client;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.util.CustomFontRenderer;
import org.lwjgl.glfw.GLFW;

/**
 * Font Manager Module
 * Allows selecting custom fonts for HUD and GUI elements
 */
public class FontManagerModule extends Module {
    
    private static FontManagerModule INSTANCE;
    
    // Font selection settings
    public final ModeSetting hudFont = new ModeSetting(
        "HUD Font", 
        "Poppins-Regular",
        "Minecraft Default",
        "Poppins-Regular",
        "Poppins-Medium",
        "Poppins-SemiBold",
        "Poppins-Light",
        "JetBrainsMono-Regular",
        "JetBrainsMono-Medium",
        "JetBrainsMono-Bold",
        "Greycliff CF Regular",
        "Greycliff CF Medium",
        "Greycliff CF Bold",
        "Comfortaa",
        "Monsterrat",
        "SF Medium",
        "SF Bold",
        "MuseoSans 700"
    );
    
    public final ModeSetting guiFont = new ModeSetting(
        "GUI Font",
        "Poppins-Medium",
        "Minecraft Default",
        "Poppins-Regular",
        "Poppins-Medium",
        "Poppins-SemiBold",
        "Poppins-Light",
        "JetBrainsMono-Regular",
        "JetBrainsMono-Medium",
        "JetBrainsMono-Bold",
        "Greycliff CF Regular",
        "Greycliff CF Medium",
        "Greycliff CF Bold",
        "Comfortaa",
        "Monsterrat",
        "SF Medium",
        "SF Bold",
        "MuseoSans 700"
    );
    
    public FontManagerModule() {
        super("Font", "Customize fonts for HUD and GUI", Category.CLIENT, GLFW.GLFW_KEY_UNKNOWN);
        
        if (INSTANCE == null) {
            INSTANCE = this;
        }
        
        // Add change listeners to apply fonts when changed
        hudFont.setOnChange(() -> applyHudFont());
        guiFont.setOnChange(() -> applyGuiFont());
        
        addSetting(hudFont);
        addSetting(guiFont);
        
        // Apply default fonts on initialization
        applyHudFont();
        applyGuiFont();
    }
    
    public static FontManagerModule getInstance() {
        return INSTANCE;
    }
    
    /**
     * Get the currently selected HUD font name
     */
    public String getHudFontName() {
        return hudFont.getValue();
    }
    
    /**
     * Get the currently selected GUI font name
     */
    public String getGuiFontName() {
        return guiFont.getValue();
    }
    
    /**
     * Check if using default Minecraft font for HUD
     */
    public boolean isUsingDefaultHudFont() {
        return hudFont.is("Minecraft Default");
    }
    
    /**
     * Check if using default Minecraft font for GUI
     */
    public boolean isUsingDefaultGuiFont() {
        return guiFont.is("Minecraft Default");
    }
    
    /**
     * Get font file path for the selected font
     */
    public String getFontPath(String fontName) {
        if (fontName.equals("Minecraft Default")) {
            return null;
        }
        
        // Map display names to actual file names
        switch (fontName) {
            case "Poppins-Regular":
                return "assets/absolute-client/fonts/Poppins-Regular.ttf";
            case "Poppins-Medium":
                return "assets/absolute-client/fonts/Poppins-Medium.ttf";
            case "Poppins-SemiBold":
                return "assets/absolute-client/fonts/Poppins-SemiBold.ttf";
            case "Poppins-Light":
                return "assets/absolute-client/fonts/Poppins-Light.ttf";
            case "JetBrainsMono-Regular":
                return "assets/absolute-client/fonts/JetBrainsMono-Regular.ttf";
            case "JetBrainsMono-Medium":
                return "assets/absolute-client/fonts/JetBrainsMono-Medium.ttf";
            case "JetBrainsMono-Bold":
                return "assets/absolute-client/fonts/JetBrainsMono-Bold.ttf";
            case "Greycliff CF Regular":
                return "assets/absolute-client/fonts/fonnts.com-Greycliff_CF_Regular.otf";
            case "Greycliff CF Medium":
                return "assets/absolute-client/fonts/fonnts.com-Greycliff_CF_Medium.otf";
            case "Greycliff CF Bold":
                return "assets/absolute-client/fonts/fonnts.com-Greycliff_CF_Bold.otf";
            case "Comfortaa":
                return "assets/absolute-client/fonts/comfortaa.ttf";
            case "Monsterrat":
                return "assets/absolute-client/fonts/monsterrat.ttf";
            case "SF Medium":
                return "assets/absolute-client/fonts/sf_medium.ttf";
            case "SF Bold":
                return "assets/absolute-client/fonts/sf_bold.ttf";
            case "MuseoSans 700":
                return "assets/absolute-client/fonts/MuseoSans_700.otf";
            default:
                return null;
        }
    }
    
    /**
     * Apply HUD font
     */
    private void applyHudFont() {
        String fontName = getHudFontName();
        String fontPath = getFontPath(fontName);
        
        System.out.println("╔════════════════════════════════════╗");
        System.out.println("║   APPLYING HUD FONT                ║");
        System.out.println("╠════════════════════════════════════╣");
        System.out.println("║ Font Name: " + fontName);
        System.out.println("║ Font Path: " + fontPath);
        System.out.println("╚════════════════════════════════════╝");
        
        CustomFontRenderer.getInstance().setFont(fontName, fontPath);
    }
    
    /**
     * Apply GUI font
     */
    private void applyGuiFont() {
        String fontName = getGuiFontName();
        String fontPath = getFontPath(fontName);
        
        System.out.println("╔════════════════════════════════════╗");
        System.out.println("║   APPLYING GUI FONT                ║");
        System.out.println("╠════════════════════════════════════╣");
        System.out.println("║ Font Name: " + fontName);
        System.out.println("║ Font Path: " + fontPath);
        System.out.println("╚════════════════════════════════════╝");
    }
    
    /**
     * Get the custom font renderer instance
     */
    public CustomFontRenderer getFontRenderer() {
        return CustomFontRenderer.getInstance();
    }
}
