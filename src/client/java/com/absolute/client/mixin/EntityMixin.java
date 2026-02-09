package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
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
        ESP esp = (ESP) ModuleManager.INSTANCE.getModules().stream().filter(m -> m instanceof ESP).findFirst().orElse(null);
        if (esp != null && esp.isEnabled()) {
            Entity entity = (Entity) (Object) this;
            // Avoid glowing self if not desired, usually F5 view it is good.
            // Check settings
            boolean valid = false;
            if (entity instanceof PlayerEntity) valid = esp.players.getValue();
            else if (entity instanceof MobEntity) valid = esp.mobs.getValue();
            
            // We need a way to access settings type-safely, but for now we trust logic
            // Actually ESP.java has public fields? No, private.
            // I'll update ESP to have static instance or public getters.
            if (valid) {
                cir.setReturnValue(true);
            }
        }
    }
}

