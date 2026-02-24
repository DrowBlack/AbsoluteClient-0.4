package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.hud.CpsCounterHudModule;
import com.absolute.client.module.impl.render.Freelook;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.lwjgl.glfw.GLFW;

@Mixin(Mouse.class)
public class MouseMixin {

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

    @Inject(method = "onCursorPos", at = @At("HEAD"))
    private void onCursorPos(long window, double x, double y, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Freelook freelook = ModuleManager.INSTANCE.getModule(Freelook.class);

        if (freelook != null && freelook.isEnabled()) {
            double deltaX = x - mc.mouse.getX();
            double deltaY = y - mc.mouse.getY();
            
            freelook.updateRot(deltaX, deltaY);
            
            if (freelook.isHoldMode() && GLFW.glfwGetKey(window, freelook.getKey()) == GLFW.GLFW_RELEASE) {
                freelook.toggle();
            }
        }
    }
}