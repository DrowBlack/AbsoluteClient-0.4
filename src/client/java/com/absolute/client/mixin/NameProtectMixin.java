package com.absolute.client.mixin;

import com.absolute.client.module.impl.misc.NameProtect;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerListEntry.class)
public class NameProtectMixin {
    
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void onGetDisplayName(CallbackInfoReturnable<Text> cir) {
        if (cir.getReturnValue() == null) return;
        
        String originalName = cir.getReturnValue().getString();
        String protectedName = NameProtect.protect(originalName);
        
        if (!originalName.equals(protectedName)) {
            cir.setReturnValue(Text.literal(protectedName));
        }
    }
}

@Mixin(PlayerEntity.class)
class PlayerEntityNameMixin {
    
    @Inject(method = "getName", at = @At("RETURN"), cancellable = true)
    private void onGetName(CallbackInfoReturnable<Text> cir) {
        if (cir.getReturnValue() == null) return;
        
        String originalName = cir.getReturnValue().getString();
        String protectedName = NameProtect.protect(originalName);
        
        if (!originalName.equals(protectedName)) {
            cir.setReturnValue(Text.literal(protectedName));
        }
    }
    
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void onGetDisplayName(CallbackInfoReturnable<Text> cir) {
        if (cir.getReturnValue() == null) return;
        
        String originalName = cir.getReturnValue().getString();
        String protectedName = NameProtect.protect(originalName);
        
        if (!originalName.equals(protectedName)) {
            cir.setReturnValue(Text.literal(protectedName));
        }
    }
}

@Mixin(AbstractClientPlayerEntity.class)
class AbstractClientPlayerEntityNameMixin {
    
    @Inject(method = "getName", at = @At("RETURN"), cancellable = true)
    private void onGetName(CallbackInfoReturnable<Text> cir) {
        if (cir.getReturnValue() == null) return;
        
        String originalName = cir.getReturnValue().getString();
        String protectedName = NameProtect.protect(originalName);
        
        if (!originalName.equals(protectedName)) {
            cir.setReturnValue(Text.literal(protectedName));
        }
    }
}
