package com.absolute.client.mixin;

import com.absolute.client.module.impl.client.SoundsModule;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.*;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerEntity.class)
public class ClientPlayerEntityActionMixin {
    
    @Inject(method = "swingHand", at = @At("HEAD"))
    private void onSwingHand(Hand hand, CallbackInfo ci) {
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        ItemStack stack = player.getStackInHand(hand);
        
        if (stack.isEmpty()) return;
        
        Item item = stack.getItem();
        SoundsModule soundsModule = SoundsModule.getInstance();
        if (soundsModule == null) return;
        
        // Check for projectile items
        if (item instanceof SnowballItem || 
            item instanceof EggItem || 
            item instanceof EnderPearlItem ||
            item instanceof ExperienceBottleItem ||
            item instanceof PotionItem ||
            item instanceof BowItem ||
            item instanceof CrossbowItem ||
            item instanceof TridentItem) {
            soundsModule.playProjectileSound();
        }
    }
}

@Mixin(ItemStack.class)
class ItemStackEatMixin {
    
    @Inject(method = "finishUsing", at = @At("HEAD"))
    private void onFinishUsing(World world, LivingEntity user, CallbackInfoReturnable<ItemStack> cir) {
        if (user instanceof ClientPlayerEntity) {
            ItemStack stack = (ItemStack) (Object) this;
            if (stack.contains(DataComponentTypes.FOOD)) {
                SoundsModule soundsModule = SoundsModule.getInstance();
                if (soundsModule != null) {
                    soundsModule.playEatSound();
                }
            }
        }
    }
}
