package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import net.minecraft.client.ClientBrandRetriever;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientBrandRetriever.class)
public class ClientBrandRetrieverMixin {
    
    @Inject(method = "getClientModName", at = @At("HEAD"), cancellable = true, remap = false)
    private static void getClientModNameHook(CallbackInfoReturnable<String> cir) {
        // Example: if(ModuleManager.clientSpoof.isEnabled()) cir.setReturnValue(ModuleManager.clientSpoof.getClientName());
        // For now, we can just return a custom name if we want, or leave it.
        // cir.setReturnValue("AbsoluteClient");
    }
}
