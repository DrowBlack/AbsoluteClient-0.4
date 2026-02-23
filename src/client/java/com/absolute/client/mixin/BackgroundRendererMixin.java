package com.absolute.client.mixin;

import com.absolute.client.module.impl.render.Atmosphere;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Fog;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BackgroundRenderer.class)
public class BackgroundRendererMixin {

    // 1.21.4'te applyFog metodu artık bir Fog objesi "döndürüyor" (return).
    // Biz de metodun RETURN (dönüş) anına kanca atıp, orijinal Fog'u kendimizinkiyle değiştiriyoruz.
    @Inject(method = "applyFog", at = @At("RETURN"), cancellable = true)
    private static void onApplyFog(Camera camera, BackgroundRenderer.FogType fogType, Vector4f color, float viewDistance, boolean thickFog, float tickDelta, CallbackInfoReturnable<Fog> cir) {
        Atmosphere atmosphere = Atmosphere.getInstance();
        
        if (atmosphere != null && atmosphere.isEnabled() && atmosphere.modifyFog.getValue()) {
            
            // Oyunun hesapladığı orijinal sis verisini al
            Fog originalFog = cir.getReturnValue();
            if (originalFog == null) return;

            // 1. Mesafe Çarpanlarını Uygula
            float startMod = atmosphere.fogStart.getValue().floatValue();
            float endMod = atmosphere.fogEnd.getValue().floatValue();
            
            // 2. Renk Ayarlarını Uygula
            int customColorInt = atmosphere.getFogColor();
            float r = originalFog.red();
            float g = originalFog.green();
            float b = originalFog.blue();
            float a = originalFog.alpha();
            
            // Eğer temadan özel bir renk geliyorsa onu kullan
            if (customColorInt != -1) {
                r = ((customColorInt >> 16) & 0xFF) / 255.0f;
                g = ((customColorInt >> 8) & 0xFF) / 255.0f;
                b = (customColorInt & 0xFF) / 255.0f;
                a = 1.0f;
            }

            // Yeni Fog objemizi oluştur ve oyunun dönüş değerini bununla ez (cancellable = true)
            Fog customFog = new Fog(
                originalFog.start() * startMod,
                originalFog.end() * endMod,
                originalFog.shape(),
                r, g, b, a
            );
            
            cir.setReturnValue(customFog);
        }
    }
}