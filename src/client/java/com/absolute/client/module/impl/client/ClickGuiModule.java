package com.absolute.client.module.impl.client;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.*;
import com.absolute.client.ui.ClickGUI;
import org.lwjgl.glfw.GLFW;

/**
 * Module that opens/closes the premium ClickGUI.
 */
public class ClickGuiModule extends Module {

        public final NumberSetting scale = new NumberSetting(
                        "Scale", 1.0, 0.5, 1.5, 0.05);

        public final ModeSetting theme = new ModeSetting(
                        "Theme", "Absolute", "Absolute", "Dark", "Ocean", "Forest", "Sunset", "Valentine", "Custom");

        public final ModeSetting backgroundEffect = new ModeSetting(
                        "Background Effect", "Snow", "None", "Snow", "Stars", "Bubbles", "Fireflies", "Rain", "Nebula",
                        "Autumn", "Sakura", "Electric", "Snowstorm", "Matrix");

        public final BooleanSetting backgroundBlur = new BooleanSetting(
                        "Background Blur", true);

        public final NumberSetting blurIntensity = new NumberSetting(
                        "Blur Intensity", 1.0, 0.1, 5.0, 0.1);

        public final BooleanSetting grayscale = new BooleanSetting(
                        "Grayscale", false);

        public final BooleanSetting sepia = new BooleanSetting(
                        "Sepia", false);

        public final BooleanSetting grain = new BooleanSetting(
                        "Grain", false);

        public final BooleanSetting vignette = new BooleanSetting(
                        "Vignette", true);

        public final BooleanSetting scanlines = new BooleanSetting(
                        "Scanlines", false);

        public final BooleanSetting glassmorphism = new BooleanSetting(
                        "Glassmorphism", true);

        public final NumberSetting particleSpeed = new NumberSetting(
                        "Particle Speed", 1.0, 0.1, 5.0, 0.1);

        public final BooleanSetting bloom = new BooleanSetting(
                        "Bloom", true);

        public final NumberSetting glowIntensity = new NumberSetting(
                        "Glow Intensity", 1.0, 0.0, 3.0, 0.1);

        public final ColorSetting glowColor = new ColorSetting(
                        "Glow Color", 0xFF6C63FF);

        public final BooleanSetting rainbowAccent = new BooleanSetting(
                        "Rainbow Accent", false);

        public final ColorSetting headerColor = new ColorSetting(
                        "Header Color", 0xFF6C63FF);

        public final ColorSetting bodyColor = new ColorSetting(
                        "Body Color", 0xEE0E0E1E);

        public final ColorSetting accentColor = new ColorSetting(
                        "Accent Color", 0xFFB563FF);

        public final ColorSetting enabledToggleColor = new ColorSetting(
                        "Enabled Toggle Color", 0xFF6C63FF);

        public final ColorSetting enabledToggleDot = new ColorSetting(
                        "Enabled Toggle Dot", 0xFF6C63FF);

        public final ColorSetting disabledToggleColor = new ColorSetting(
                        "Disabled Toggle Color", 0xFF16162A);

        public final ColorSetting disabledToggleDot = new ColorSetting(
                        "Disabled Toggle Dot", 0xFF6C63FF);

        public ClickGuiModule() {
                super("ClickGUI", "Opens the Click GUI", Category.CLIENT, GLFW.GLFW_KEY_RIGHT_SHIFT);

                headerColor.setVisible(() -> theme.is("Custom"));
                bodyColor.setVisible(() -> theme.is("Custom"));
                accentColor.setVisible(() -> theme.is("Custom"));

                addSetting(scale);
                addSetting(theme);
                addSetting(backgroundEffect);
                addSetting(backgroundBlur);
                addSetting(blurIntensity);
                addSetting(grayscale);
                addSetting(sepia);
                addSetting(grain);
                addSetting(vignette);
                addSetting(scanlines);
                addSetting(glassmorphism);
                addSetting(particleSpeed);
                addSetting(bloom);
                addSetting(glowIntensity);
                addSetting(glowColor);
                addSetting(rainbowAccent);
                addSetting(headerColor);
                addSetting(bodyColor);
                addSetting(accentColor);
                addSetting(enabledToggleColor);
                addSetting(enabledToggleDot);
                addSetting(disabledToggleColor);
                addSetting(disabledToggleDot);
        }

        @Override
        public void onEnable() {
                if (mc.player != null) {
                        mc.setScreen(new ClickGUI());
                }
        }

        @Override
        public void onDisable() {
                if (mc.currentScreen instanceof ClickGUI) {
                        mc.setScreen(null);
                }
        }

        public NumberSetting getScaleSetting() {
                return scale;
        }
}
