package com.absolute.client.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.MinecraftClient;

import com.absolute.client.module.impl.render.NoRender;
import java.awt.Color;

@Mixin(Screen.class)
public class ScreenMixin {
    
    @Inject(method = "renderDarkening", at = @At("HEAD"), cancellable = true)
    public void onRenderDarkening(DrawContext context, CallbackInfo ci) {
        NoRender noRender = NoRender.getInstance();
        if (noRender != null && noRender.isEnabled() && noRender.background.getValue() && MinecraftClient.getInstance().world != null) {
            ci.cancel();
        }
    }

    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void onRenderBackground(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Screen screen = (Screen)(Object)this;
        
        // Black background
        context.fill(0, 0, screen.width, screen.height, new Color(0, 0, 0, 255).getRGB());
        
        ci.cancel();
    }
}
