package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.hud.CpsCounterHudModule;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void onMouseButton(long window, int button, int action, int mods, CallbackInfo ci) {
        if (action == 1) { // Press
            CpsCounterHudModule cpsCounter = ModuleManager.INSTANCE.getModule(CpsCounterHudModule.class);
            if (cpsCounter != null) {
                if (button == 0) { // Left click
                    cpsCounter.onLeftClick();
                } else if (button == 1) { // Right click
                    cpsCounter.onRightClick();
                }
            }
        }
    }
}

