package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.render.Fullbright;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.texture.NativeImage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapTextureManager.class)
public class LightmapTextureManagerMixin {
    @Inject(method = "update", at = @At("TAIL"))
    private void onUpdate(CallbackInfo ci) {
        Fullbright fullbright = (Fullbright) ModuleManager.INSTANCE.getModule(Fullbright.class);
        if (fullbright != null && fullbright.isEnabled()) {
            // Lightmap texture'ı maksimum parlaklıkla doldur
            LightmapTextureManager manager = (LightmapTextureManager) (Object) this;
            // Tüm pikselleri beyaz (maksimum parlaklık) yap
            try {
                // Reflection kullanarak texture'a erişim
                java.lang.reflect.Field textureField = LightmapTextureManager.class.getDeclaredField("texture");
                textureField.setAccessible(true);
                Object texture = textureField.get(manager);
                
                if (texture instanceof NativeImage) {
                    NativeImage image = (NativeImage) texture;
                    for (int x = 0; x < image.getWidth(); x++) {
                        for (int y = 0; y < image.getHeight(); y++) {
                            image.setColor(x, y, 0xFFFFFFFF); // Beyaz = maksimum parlaklık
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}

