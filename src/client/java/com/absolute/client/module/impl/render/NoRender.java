package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class NoRender extends Module {

    public final BooleanSetting hurtcam = new BooleanSetting("Hurt Cam", false);
    public final BooleanSetting fire = new BooleanSetting("Fire", false);
    public final BooleanSetting particles = new BooleanSetting("Particles", false);
    public final BooleanSetting background = new BooleanSetting("Background Tint", false);
    public final BooleanSetting fullbright = new BooleanSetting("Full Bright", false);

    private static NoRender instance;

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
    public void onDisable() {
        // Modül kapanınca veya Fullbright kapanınca gece görüşünü sil
        if (mc.player != null) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;

        // Gamma'yı bozmak yerine oyuncuya parçacıksız, sınırsız Gece Görüşü veriyoruz
        if (fullbright.getValue()) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
        } else {
            if (mc.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
                mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            }
        }
    }
}