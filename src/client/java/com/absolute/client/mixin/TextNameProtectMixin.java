package com.absolute.client.mixin;

import com.absolute.client.module.impl.misc.NameProtect;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Text.class)
public interface TextNameProtectMixin {
    
    @ModifyVariable(
        method = "literal",
        at = @At("HEAD"),
        argsOnly = true
    )
    private static String protectLiteralText(String string) {
        // Only protect if it looks like a player name (not too long, no special chars)
        if (string == null || string.isEmpty() || string.length() > 16) {
            return string;
        }
        
        // Don't protect if it contains common non-name patterns
        if (string.contains(" ") || string.contains(":") || string.contains("/") || 
            string.contains("[") || string.contains("]") || string.contains("§")) {
            return string;
        }
        
        // Check if it matches the player's username
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.getSession() != null) {
            String username = mc.getSession().getUsername();
            if (string.equals(username)) {
                return NameProtect.protect(string);
            }
        }
        
        return string;
    }
}
