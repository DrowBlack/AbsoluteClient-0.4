package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {

    @Inject(at = @At(value = "HEAD"), method = "render")
    public void renderHook(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        // Managers.MODULE.onRender2D(context);
        // ModuleManager.INSTANCE.onRender2D(context); 
        // We haven't implemented onRender2D(DrawContext) in ModuleManager yet.
    }

    @Inject(at = @At(value = "HEAD"), method = "renderStatusBars", cancellable = true)
    private void renderStatusBarsHook(DrawContext context, CallbackInfo ci) {
        // if (ModuleManager.noRender.isEnabled()) ci.cancel();
    }
    
    // Other hooks can be added here when NoRender module is implemented
}
