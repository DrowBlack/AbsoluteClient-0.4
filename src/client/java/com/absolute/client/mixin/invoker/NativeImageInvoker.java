package com.absolute.client.mixin.invoker;

import net.minecraft.client.texture.NativeImage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(NativeImage.class)
public interface NativeImageInvoker {
    // Gizli 'setColor' metodunu çağırmamızı sağlayan anahtar
    @Invoker("setColor")
    void invokeSetColor(int x, int y, int color);
}