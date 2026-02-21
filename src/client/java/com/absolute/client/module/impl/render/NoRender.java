package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;

public class NoRender extends Module {

    public final BooleanSetting hurtcam = new BooleanSetting("Hurt Cam", false);
    public final BooleanSetting fire = new BooleanSetting("Fire", false);
    public final BooleanSetting particles = new BooleanSetting("Particles", false);
    public final BooleanSetting background = new BooleanSetting("Background Tint", false);
    public final BooleanSetting fullbright = new BooleanSetting("Full Bright", false);

    private static NoRender instance;
    private double oldGamma = 1.0;
    private boolean gammaChanged = false;

    public NoRender() {
        super("NoRender", "Removes certain visuals from your screen", Category.RENDER, 0);
        addSetting(hurtcam);
        addSetting(fire);
        addSetting(particles);
        addSetting(background);
        addSetting(fullbright);
        instance = this;
    }

    public static NoRender getInstance() {
        return instance;
    }

    @Override
    public void onEnable() {
        if (mc.options != null) {
            oldGamma = mc.options.getGamma().getValue();
        }
    }

    @Override
    public void onDisable() {
        if (gammaChanged && mc.options != null) {
            mc.options.getGamma().setValue(oldGamma);
            gammaChanged = false;
        }
    }

    @Override
    public void onTick() {
        if (mc.options == null) return;

        if (fullbright.getValue()) {
            if (!gammaChanged) {
                oldGamma = mc.options.getGamma().getValue();
                gammaChanged = true;
            }
            mc.options.getGamma().setValue(1000.0);
        } else if (gammaChanged) {
            mc.options.getGamma().setValue(oldGamma);
            gammaChanged = false;
        }
    }
}