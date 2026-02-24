package com.absolute.client.mixin;

import com.absolute.client.command.ClientCommandManager;
import com.absolute.client.command.CommandManager;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {

    @Inject(method = "sendChatMessage(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true)
    private void onSendChatMessage(String message, CallbackInfo ci) {
        if (message.startsWith(">")) {
            if (ClientCommandManager.INSTANCE.execute(message.substring(1))) {
                ci.cancel();
            }
        } else if (message.startsWith(CommandManager.INSTANCE.PREFIX)) {
            if (CommandManager.INSTANCE.processCommand(message)) {
                ci.cancel();
            }
        }
    }
}
