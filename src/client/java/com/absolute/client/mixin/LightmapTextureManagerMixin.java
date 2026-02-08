package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.Fullbright;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LightmapTextureManager.class)
public class LightmapTextureManagerMixin {
    @ModifyArg(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/texture/NativeImage;setColor(II)V"), index = 1)
    private int modifyColor(int color) {
        if (ModuleManager.INSTANCE.getModules().stream().anyMatch(m -> m instanceof Fullbright && m.isEnabled())) {
            return 0xFFFFFFFF; // Max brightness
        }
        return color;
    }
}
