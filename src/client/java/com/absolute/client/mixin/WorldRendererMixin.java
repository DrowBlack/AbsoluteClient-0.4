package com.absolute.client.mixin;

import com.absolute.client.module.impl.render.Atmosphere;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class WorldRendererMixin {

    // YILDIZ ÇÖZÜMÜ: renderSky metodunun en başında (HEAD), eğer modül açıksa,
    // kendi özel renk kuralımızı RenderSystem'e zorla kabul ettiriyoruz.
    @Inject(method = "renderSky(Lnet/minecraft/client/util/math/MatrixStack;Lorg/joml/Matrix4f;FLnet/minecraft/client/render/Camera;ZLjava/lang/Runnable;)V", 
            at = @At("HEAD"))
    private void onRenderSkyHead(CallbackInfo ci) {
        Atmosphere atmosphere = Atmosphere.getInstance();
        if (atmosphere != null && atmosphere.isEnabled()) {
            // Oyun yıldızları çizerken kendi alpha değerini kullanır. Biz burada
            // Global bir renk çarpanı ayarlayarak (r, g, b, a) tüm gökyüzü renderını etkiliyoruz.
            // Bu yöntem InjectionError vermez çünkü kanca atmıyoruz, sadece bir state (durum) değiştiriyoruz.
            float brightness = atmosphere.starBrightness.getValue().floatValue();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, Math.min(1.0f, brightness));
        }
    }
    
    // HAVA DURUMU ÇÖZÜMÜ: renderWeather metodunun başında, 
    // kendi özel hava durumu rengimizi uyguluyoruz.
    @Inject(method = "renderWeather", at = @At("HEAD"))
    private void onRenderWeatherHead(CallbackInfo ci) {
         Atmosphere atmosphere = Atmosphere.getInstance();
         if (atmosphere != null && atmosphere.isEnabled() && atmosphere.modifyWeather.getValue()) {
            int color = atmosphere.getWeatherColor();
            float r = ((color >> 16) & 0xFF) / 255.0f;
            float g = ((color >> 8) & 0xFF) / 255.0f;
            float b = (color & 0xFF) / 255.0f;
            
            // Yağmur/Kar çizilmeden hemen önce rengi değiştir
            RenderSystem.setShaderColor(r, g, b, 1.0f);
         }
    }
    
    // Temizlik: Oyun renderı bitirdikten sonra (TAIL), renkleri normale (beyaz ve tam opak) döndürüyoruz
    // Yoksa menüler ve bloklar da renk değiştirir.
    @Inject(method = "renderWeather", at = @At("TAIL"))
    private void onRenderWeatherTail(CallbackInfo ci) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }
}