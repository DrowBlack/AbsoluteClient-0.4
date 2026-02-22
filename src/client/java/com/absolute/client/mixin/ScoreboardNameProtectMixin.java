package com.absolute.client.mixin;

import com.absolute.client.module.impl.misc.NameProtect;
import net.minecraft.client.MinecraftClient;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Team.class)
public class ScoreboardNameProtectMixin {
    
    @Inject(
        method = "decorateName",
        at = @At("RETURN"),
        cancellable = true
    )
    private static void protectScoreboardName(Text name, CallbackInfoReturnable<Text> cir) {
        if (cir.getReturnValue() == null) return;
        
        NameProtect nameProtect = NameProtect.getInstance();
        if (nameProtect == null || !nameProtect.isEnabled()) {
            return;
        }
        
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.getSession() == null) {
            return;
        }
        
        String displayText = cir.getReturnValue().getString();
        String username = mc.getSession().getUsername();
        
        // Replace username in scoreboard
        if (displayText.contains(username)) {
            String protectedName = nameProtect.getCustomName();
            String newText = displayText.replace(username, protectedName);
            cir.setReturnValue(Text.literal(newText));
        }
    }
}
