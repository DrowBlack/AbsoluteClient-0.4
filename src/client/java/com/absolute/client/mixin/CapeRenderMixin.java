package com.absolute.client.mixin;

import com.absolute.client.module.impl.client.CapeModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public abstract class CapeRenderMixin {
    
    private static final Identifier CAPE_TEXTURE = Identifier.of("cape", "cape.png");
    
    @Shadow
    public abstract SkinTextures getSkinTextures();
    
    @Inject(method = "getSkinTextures", at = @At("RETURN"), cancellable = true)
    private void modifySkinTextures(CallbackInfoReturnable<SkinTextures> cir) {
        try {
            CapeModule capeModule = CapeModule.getInstance();
            if (capeModule == null || !capeModule.isEnabled()) {
                return;
            }
            
            AbstractClientPlayerEntity player = (AbstractClientPlayerEntity) (Object) this;
            MinecraftClient mc = MinecraftClient.getInstance();
            
            // Only apply to the local player
            if (mc.player == null || !player.getUuid().equals(mc.player.getUuid())) {
                return;
            }
            
            SkinTextures original = cir.getReturnValue();
            if (original == null) {
                return;
            }
            
            // Create new SkinTextures with custom cape
            SkinTextures modified = new SkinTextures(
                original.texture(),
                original.textureUrl(),
                CAPE_TEXTURE,
                original.elytraTexture(),
                original.model(),
                original.secure()
            );
            cir.setReturnValue(modified);
        } catch (Throwable e) {
            // Silently fail to prevent crashes
        }
    }
}
