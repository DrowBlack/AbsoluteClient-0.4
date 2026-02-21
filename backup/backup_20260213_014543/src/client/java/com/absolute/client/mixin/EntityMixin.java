package com.absolute.client.mixin;

import com.absolute.client.module.impl.render.ESP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "isGlowing", at = @At("HEAD"), cancellable = true)
    private void onIsGlowing(CallbackInfoReturnable<Boolean> cir) {
        ESP esp = ESP.INSTANCE;
        if (esp != null && esp.isEnabled()) {
            Entity entity = (Entity) (Object) this;
            // Check settings based on entity type
            boolean valid = false;
            if (entity instanceof PlayerEntity) {
                valid = esp.getShowPlayers().getValue();
            } else if (entity instanceof MobEntity) {
                // Check if it's a hostile or passive mob
                if (entity instanceof net.minecraft.entity.mob.Monster) {
                    valid = esp.getShowHostileMobs().getValue();
                } else if (entity instanceof net.minecraft.entity.passive.PassiveEntity) {
                    valid = esp.getShowPassiveMobs().getValue();
                }
            }
            
            if (valid) {
                cir.setReturnValue(true);
            }
        }
    }
}
