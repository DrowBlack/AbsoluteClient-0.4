package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.combat.Hitboxes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "getTargetingMargin", at = @At("RETURN"), cancellable = true)
    public void onGetTargetingMargin(CallbackInfoReturnable<Float> cir) {
        Hitboxes hitboxes = (Hitboxes) ModuleManager.INSTANCE.getModule(Hitboxes.class);
        if (hitboxes != null && hitboxes.isEnabled()) {
            Entity entity = (Entity) (Object) this;
            boolean isPlayer = entity instanceof PlayerEntity;
            boolean isCrystal = entity instanceof EndCrystalEntity;

            if ((isPlayer && hitboxes.targetPlayers.getValue()) || (isCrystal && hitboxes.targetCrystals.getValue())) {
                cir.setReturnValue(cir.getReturnValue() + (hitboxes.expand.getValue().floatValue() / 10f));
            }
        }
    }

    @Inject(method = "getBoundingBox", at = @At("RETURN"), cancellable = true)
    public void onGetBoundingBox(CallbackInfoReturnable<Box> cir) {
        Hitboxes hitboxes = (Hitboxes) ModuleManager.INSTANCE.getModule(Hitboxes.class);
        if (hitboxes != null && hitboxes.isEnabled()) {
            Entity entity = (Entity) (Object) this;
            boolean isPlayer = entity instanceof PlayerEntity;
            boolean isCrystal = entity instanceof EndCrystalEntity;

            if ((isPlayer && hitboxes.targetPlayers.getValue()) || (isCrystal && hitboxes.targetCrystals.getValue())) {
                Box box = cir.getReturnValue();
                cir.setReturnValue(box.expand(hitboxes.expand.getValue().floatValue() / 10f));
            }
        }
    }
}