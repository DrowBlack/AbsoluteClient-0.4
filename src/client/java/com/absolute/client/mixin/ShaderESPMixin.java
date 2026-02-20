package com.absolute.client.mixin;

import com.absolute.client.module.impl.render.ShaderESP;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public abstract class ShaderESPMixin {

    /**
     * Hooks into EntityRenderDispatcher.render() to collect entities for the ESP.
     * The erased signature is (Entity, DDD, F, MatrixStack, VCP, I) — no EntityRenderer param.
     */
    @Inject(method = "render", at = @At("HEAD"))
    private void onEntityRender(
            Entity entity, double x, double y, double z,
            float yaw,
            MatrixStack matrices, VertexConsumerProvider vertexConsumers,
            int light, CallbackInfo ci) {

        ShaderESP esp = ShaderESP.INSTANCE;
        if (esp == null || !esp.isEnabled()) return;

        // Skip the local player
        net.minecraft.client.MinecraftClient mc = net.minecraft.client.MinecraftClient.getInstance();
        if (entity == mc.player) return;

        int color = esp.getEntityColor(entity);
        if (color != 0) {
            ShaderESP.queueEntity(entity, color);
        }
    }
}
