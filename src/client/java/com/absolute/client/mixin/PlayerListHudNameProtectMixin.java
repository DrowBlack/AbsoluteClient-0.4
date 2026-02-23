package com.absolute.client.mixin;

import com.absolute.client.module.impl.misc.NameProtect;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerListHud.class)
public class PlayerListHudNameProtectMixin {
    
    @Inject(
        method = "getPlayerName",
        at = @At("RETURN"),
        cancellable = true
    )
    private void protectPlayerListName(PlayerListEntry entry, CallbackInfoReturnable<Text> cir) {
        if (cir.getReturnValue() == null) return;
        
        NameProtect nameProtect = NameProtect.getInstance();
        if (nameProtect == null || !nameProtect.isEnabled()) {
            return;
        }
        
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.getSession() == null || entry.getProfile() == null) {
            return;
        }
        
        String username = mc.getSession().getUsername();
        String entryName = entry.getProfile().getName();
        
        // Only replace if this is the player's own name
        if (entryName.equals(username)) {
            String protectedName = nameProtect.getCustomName();
            cir.setReturnValue(Text.literal(protectedName));
        }
    }
}
