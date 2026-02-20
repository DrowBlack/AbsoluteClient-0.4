package com.absolute.client.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.absolute.client.ui.SnowParticleSystem;
import java.awt.Color;

@Mixin(Screen.class)
public class ScreenMixin {
    private SnowParticleSystem snowSystem;
    
    @Inject(method = "init(Lnet/minecraft/client/MinecraftClient;II)V", at = @At("TAIL"))
    private void onInit(CallbackInfo ci) {
        Screen screen = (Screen)(Object)this;
        snowSystem = new SnowParticleSystem(screen.width, screen.height);
    }
    
    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void onRenderBackground(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Screen screen = (Screen)(Object)this;
        
        // Black background
        context.fill(0, 0, screen.width, screen.height, new Color(0, 0, 0, 255).getRGB());
        
        // Snow particles
        if (snowSystem != null) {
            snowSystem.update(screen.width, screen.height);
            snowSystem.render(context);
        }
        
        ci.cancel();
    }
}
