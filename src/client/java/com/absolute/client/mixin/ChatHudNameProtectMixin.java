package com.absolute.client.mixin;

import com.absolute.client.module.impl.misc.NameProtect;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ChatHud.class)
public class ChatHudNameProtectMixin {
    
    @ModifyVariable(
        method = "addMessage(Lnet/minecraft/text/Text;)V",
        at = @At("HEAD"),
        argsOnly = true
    )
    private Text protectChatMessage(Text message) {
        if (message == null) return message;
        
        NameProtect nameProtect = NameProtect.getInstance();
        if (nameProtect == null || !nameProtect.isEnabled()) {
            return message;
        }
        
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.getSession() == null) {
            return message;
        }
        
        String messageStr = message.getString();
        String username = mc.getSession().getUsername();
        
        // Replace username in chat messages
        if (messageStr.contains(username)) {
            String protectedName = nameProtect.getCustomName();
            String newMessage = messageStr.replace(username, protectedName);
            return Text.literal(newMessage);
        }
        
        return message;
    }
}
