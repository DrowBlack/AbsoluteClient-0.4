package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.render.CustomCrosshair;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin to cancel vanilla crosshair rendering and render custom crosshair
 */
@Mixin(InGameHud.class)
public class InGameHudCrosshairMixin {
    
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void onRenderCrosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        CustomCrosshair crosshair = ModuleManager.INSTANCE.getModule(CustomCrosshair.class);
        if (crosshair != null && crosshair.isEnabled()) {
            ci.cancel();
            crosshair.onRenderHud(context, tickCounter);
        }
    }
}
