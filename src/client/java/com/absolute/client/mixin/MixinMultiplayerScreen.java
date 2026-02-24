package com.absolute.client.mixin;

import com.absolute.client.ui.ProxyScreen;
import com.absolute.client.module.impl.misc.ProxyChanger;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiplayerScreen.class)
public class MixinMultiplayerScreen extends Screen {
    protected MixinMultiplayerScreen(Text title) { super(title); }

    @Inject(method = "init", at = @At("TAIL"))
    private void addProxyButton(CallbackInfo ci) {
        this.addDrawableChild(ButtonWidget.builder(Text.of("Proxy: " + (ProxyChanger.isProxyEnabled ? "§aON" : "§cOFF")), button -> {
            this.client.setScreen(new ProxyScreen(this));
        }).dimensions(5, 5, 80, 20).build());
    }
}