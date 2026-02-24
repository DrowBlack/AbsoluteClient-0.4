package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.render.FreeCam;
import com.absolute.client.module.impl.render.Freelook;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Camera.class)
public abstract class CameraMixin {
    
    @Shadow
    private boolean thirdPerson;
    
    @Inject(method = "update", at = @At("TAIL"))
    private void onUpdate(BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
        FreeCam freeCam = ModuleManager.INSTANCE.getModule(FreeCam.class);
        if (freeCam != null && freeCam.isEnabled()) {
            this.thirdPerson = true;
        }
    }
    
    @ModifyArgs(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V"))
    private void onSetRotation(Args args) {
        FreeCam freeCam = ModuleManager.INSTANCE.getModule(FreeCam.class);
        Freelook freelook = ModuleManager.INSTANCE.getModule(Freelook.class);

        if (freeCam != null && freeCam.isEnabled()) {
            args.set(0, freeCam.getFakeYaw());
            args.set(1, freeCam.getFakePitch());
        } else if (freelook != null && freelook.isEnabled()) {
            args.set(0, Freelook.xRot);
            args.set(1, Freelook.yRot);
        }
    }
    
    @ModifyArgs(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setPos(DDD)V"))
    private void onSetPos(Args args) {
        FreeCam freeCam = ModuleManager.INSTANCE.getModule(FreeCam.class);
        if (freeCam != null && freeCam.isEnabled()) {
            args.set(0, freeCam.getFakeX());
            args.set(1, freeCam.getFakeY());
            args.set(2, freeCam.getFakeZ());
        }
    }
}