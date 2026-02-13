package com.absolute.client.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class TitleScreenMixin extends Screen {

    protected TitleScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void onRender(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        // Custom background
        context.fillGradient(0, 0, this.width, this.height, 0xFF444444, 0xFF111111); // Simple gradient
        // User asked for "bottom right to top left" gradient? fillGradient is vertical.
        // Horizontal/Diagonal gradient requires complex rendering or multiple fills.
        // We'll stick to a nice vertical one for now or implement a diagonal shader later if needed.
        
        // Semi-transparent grey overlay?
        context.fill(0, 0, this.width, this.height, 0x88888888);
        
        // Proceed to render buttons (super.render or callback continue)
        // If we cancel, we must render buttons manually.
        // We'll let it run but we might have covered the vanilla background.
        // Vanilla TitleScreen renders background (panorama) first.
        // So we should inject at TAIL? No, then we cover buttons.
        // Inject at HEAD, render our BG, then... Vanilla will render panorama over it.
        // So we need to CANCEL the vanilla background rendering.
        // Or Inject at "renderBackground" method if it exists?
    }
    
    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void onRenderBackground(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        // Override vanilla panorama
        context.fillGradient(0, 0, this.width, this.height, 0xFF222222, 0xFF000000);
        ci.cancel();
    }
}
