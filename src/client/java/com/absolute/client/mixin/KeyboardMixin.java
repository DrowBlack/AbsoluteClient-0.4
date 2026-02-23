package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.client.MusicPlayerModule;
import com.absolute.client.module.impl.client.ClickGuiModule;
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
            MinecraftClient mc = MinecraftClient.getInstance();
            
            if (mc.currentScreen == null) {
                ModuleManager.INSTANCE.onKeyPress(key);
                
                // ESC tuşuna basıldığında müziği kapat
                if (key == GLFW.GLFW_KEY_ESCAPE) {
                    MusicPlayerModule musicModule = ModuleManager.INSTANCE.getModule(MusicPlayerModule.class);
                    if (musicModule != null && musicModule.isEnabled()) {
                        musicModule.toggle(); // Disable module completely
                    }
                }
            } else if (mc.currentScreen instanceof com.absolute.client.ui.clickgui.ClickGUI) {
                // Allow closing the ClickGUI with its bound key, AS LONG AS no module is currently binding
                ClickGuiModule guiMod = ModuleManager.INSTANCE.getModule(ClickGuiModule.class);
                com.absolute.client.ui.clickgui.ClickGUI gui = (com.absolute.client.ui.clickgui.ClickGUI) mc.currentScreen;
                
                boolean isBinding = false;
                for (com.absolute.client.ui.clickgui.Panel p : gui.panels) {
                    for (com.absolute.client.module.Module mod : p.modules) {
                        if (mod.binding) {
                            isBinding = true;
                            break;
                        }
                    }
                }
                
                if (gui.hudPanel != null) {
                    for (com.absolute.client.module.Module mod : gui.hudPanel.modules) {
                        if (mod.binding) {
                            isBinding = true;
                            break;
                        }
                    }
                }
                
                if (!isBinding && gui.editingStringSetting == null && guiMod != null && guiMod.getKey() == key && key != GLFW.GLFW_KEY_ESCAPE && key != 0) {
                    guiMod.toggle();
                }
            }
        }
    }
}
