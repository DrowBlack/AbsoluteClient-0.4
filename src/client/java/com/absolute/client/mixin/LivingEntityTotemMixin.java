package com.absolute.client.mixin;

import com.absolute.client.module.impl.client.SoundsModule;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityTotemMixin {
    
    @Unique
    private boolean hadTotem = false;
    
    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity) (Object) this;
        
        // Only run on client side and only for client player
        if (!entity.getWorld().isClient) return;
        if (!(entity instanceof ClientPlayerEntity)) return;
        
        ItemStack mainHand = entity.getMainHandStack();
        ItemStack offHand = entity.getOffHandStack();
        
        boolean hasTotem = mainHand.getItem() == Items.TOTEM_OF_UNDYING || 
                          offHand.getItem() == Items.TOTEM_OF_UNDYING;
        
        // If had totem before but doesn't now, it popped
        if (hadTotem && !hasTotem && entity.getHealth() > 0) {
            SoundsModule soundsModule = SoundsModule.getInstance();
            if (soundsModule != null) {
                soundsModule.playTotemPopSound();
            }
        }
        
        hadTotem = hasTotem;
    }
}
