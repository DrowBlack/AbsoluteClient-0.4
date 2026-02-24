package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.hud.CpsCounterHudModule;
import com.absolute.client.module.impl.render.Freelook;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.lwjgl.glfw.GLFW;

@Mixin(Mouse.class)
public abstract class MouseMixin {

    @Shadow private double x;
    @Shadow private double y;

    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void onMouseButton(long window, int button, int action, int mods, CallbackInfo ci) {
        if (action == GLFW.GLFW_PRESS) {
            CpsCounterHudModule cpsCounter = ModuleManager.INSTANCE.getModule(CpsCounterHudModule.class);
            if (cpsCounter != null) {
                if (button == 0) cpsCounter.onLeftClick();
                else if (button == 1) cpsCounter.onRightClick();
            }
        }
    }

    @Inject(method = "onCursorPos", at = @At("HEAD"), cancellable = true)
    private void onCursorPos(long window, double x, double y, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Freelook freelook = ModuleManager.INSTANCE.getModule(Freelook.class);

        if (freelook != null && freelook.isEnabled()) {
            // Mevcut konum ile yeni konum arasındaki farkı Freelook'a gönder
            double deltaX = x - this.x;
            double deltaY = y - this.y;
            
            freelook.updateRot(deltaX, deltaY);
            
            // Mouse konumunu güncelle ki bir sonraki sefer delta doğru hesaplansın
            this.x = x;
            this.y = y;

            // Hold Mode kontrolü
            if (freelook.isHoldMode() && GLFW.glfwGetKey(window, freelook.getKey()) == GLFW.GLFW_RELEASE) {
                freelook.toggle();
            }

            // Minecraft'ın karakteri döndürmesini engelle
            ci.cancel(); 
        }
    }
}