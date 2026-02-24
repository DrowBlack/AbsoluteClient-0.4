package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.client.option.Perspective;
import org.lwjgl.glfw.GLFW;

public class Freelook extends Module {
    private final NumberSetting sensX = new NumberSetting("Sensitivity X", 0.05, 2.0, 1.0, 0.1);
    private final NumberSetting sensY = new NumberSetting("Sensitivity Y", 0.05, 2.0, 1.0, 0.1);
    private final BooleanSetting invertX = new BooleanSetting("Invert X", false);
    private final BooleanSetting invertY = new BooleanSetting("Invert Y", false);
    private final BooleanSetting pitchLimit = new BooleanSetting("Pitch Limit", true);
    private final BooleanSetting holdMode = new BooleanSetting("Hold Mode", true);

    public static float xRot = 0;
    public static float yRot = 0;

    public Freelook() {
        super("Freelook", "360 view around your player", Category.RENDER, GLFW.GLFW_KEY_V);
        addSetting(sensX);
        addSetting(sensY);
        addSetting(invertX);
        addSetting(invertY);
        addSetting(pitchLimit);
        addSetting(holdMode);
    }

    @Override
    public void onEnable() {
        if (mc.player == null) return;
        // Modül açıldığında kamerayı oyuncunun o anki bakışına kilitliyoruz
        xRot = mc.player.getYaw();
        yRot = mc.player.getPitch();
        mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
    }

    @Override
    public void onDisable() {
        if (mc.options != null) {
            mc.options.setPerspective(Perspective.FIRST_PERSON);
        }
    }

    public void updateRot(double deltaX, double deltaY) {
        // Minecraft hassasiyet çarpanlarını simüle et (Daha akıcı olması için)
        float finalSensX = (float) (sensX.getValue() * 0.15f);
        float finalSensY = (float) (sensY.getValue() * 0.15f);

        xRot += (float) (deltaX * (invertX.getValue() ? -1 : 1) * finalSensX);
        yRot += (float) (deltaY * (invertY.getValue() ? -1 : 1) * finalSensY);

        if (pitchLimit.getValue()) {
            yRot = Math.max(-90.0f, Math.min(90.0f, yRot));
        }
    }

    public boolean isHoldMode() {
        return holdMode.getValue();
    }
}