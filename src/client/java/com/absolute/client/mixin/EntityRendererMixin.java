package com.absolute.client.mixin;

import com.absolute.client.module.impl.render.HealthIndicators;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin<T extends Entity> {

    @ModifyVariable(method = "renderLabelIfPresent", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private Text modifyLabelText(Text text, T entity) {
        HealthIndicators module = HealthIndicators.getInstance();
        if (module != null && module.isEnabled() && entity instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) entity;
            return text.copy().append(Text.literal(module.getHealthText(player)));
        }
        return text;
    }
}