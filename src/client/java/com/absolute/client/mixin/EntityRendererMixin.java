package com.absolute.client.mixin;

import com.absolute.client.module.impl.render.HealthIndicators;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity, S extends EntityRenderState> {

    @Inject(method = "updateRenderState", at = @At("RETURN"))
    public void onUpdateRenderState(T entity, S state, float tickDelta, CallbackInfo ci) {
        HealthIndicators module = HealthIndicators.getInstance();
        
        if (module != null && module.isEnabled() && entity instanceof PlayerEntity player) {
            if (state.displayName != null) {
                state.displayName = state.displayName.copy().append(Text.literal(module.getHealthText(player)));
            }
        }
    }
}