package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.client.MusicPlayerModule;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public class KeyboardMixin {
    @Inject(method = "onKey", at = @At("HEAD"))
    private void onKey(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        if (action == 1) { // Press
            ModuleManager.INSTANCE.onKeyPress(key);
            
            // ESC tuşuna basıldığında müziği kapat (ama sadece oyundayken, GUI açıkken değil)
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                MinecraftClient mc = MinecraftClient.getInstance();
                // Sadece oyun ekranındayken müziği kapat (GUI açık değilse)
                if (mc.currentScreen == null) {
                    MusicPlayerModule musicModule = ModuleManager.INSTANCE.getModule(MusicPlayerModule.class);
                    if (musicModule != null && musicModule.isEnabled()) {
                        musicModule.toggle(); // Disable module completely
                    }
                }
            }
        }
    }
}
