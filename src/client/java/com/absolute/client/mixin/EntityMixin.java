package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;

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
        com.absolute.client.module.impl.render.Shaders shaders = com.absolute.client.module.ModuleManager.INSTANCE.getModule(com.absolute.client.module.impl.render.Shaders.class);
        if (shaders != null && shaders.isEnabled()) {
            // Let the module handle the logic if needed, or just force true if it matches
            // Ideally Shaders module should have a helper, but for now we trust vanilla glow if we set it.
            // However, to ensure consistency:
            // if (shaders.shouldGlow((Entity)(Object)this)) cir.setReturnValue(true);
            // Since Shaders.java sets the flag on tick, we might not need to force it here unless it flickers.
            // But if user says "nothing works", forcing it here is safer.
            // Let's force return true if the entity has the glowing flag set, effectively ensuring it renders.
            // Actually, if we setGlowing(true), vanilla returns true.
            // Maybe we want to force it even if vanilla logic says false (e.g. spectator)?
            if (((Entity)(Object)this).isGlowing()) {
                 cir.setReturnValue(true);
            }
            // Also check ESP?
             com.absolute.client.module.impl.render.ESP esp = com.absolute.client.module.ModuleManager.INSTANCE.getModule(com.absolute.client.module.impl.render.ESP.class);
             if (esp != null && esp.isEnabled()) {
                 cir.setReturnValue(true);
             }
        }
    }
}
