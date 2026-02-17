package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.movement.Scaffold;
import com.absolute.client.module.impl.movement.AutoWalk;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class ClientPlayerEntitySafeWalkMixin {
    
    @Inject(method = "isInSneakingPose", at = @At("HEAD"), cancellable = true)
    private void onIsInSneakingPose(CallbackInfoReturnable<Boolean> cir) {
        // Only apply to local player
        Entity entity = (Entity) (Object) this;
        if (!(entity instanceof net.minecraft.client.network.ClientPlayerEntity)) {
            return;
        }
        if (entity != net.minecraft.client.MinecraftClient.getInstance().player) {
            return;
        }
        
        // Check Scaffold safe walk
        Scaffold scaffold = ModuleManager.INSTANCE.getModule(Scaffold.class);
        if (scaffold != null && scaffold.isEnabled() && scaffold.isSafeWalkEnabled()) {
            cir.setReturnValue(true);
            return;
        }
        
        // Check AutoWalk safe walk
        AutoWalk autoWalk = ModuleManager.INSTANCE.getModule(AutoWalk.class);
        if (autoWalk != null && autoWalk.isEnabled() && autoWalk.isSafeWalkEnabled()) {
            cir.setReturnValue(true);
        }
    }
    
    @Inject(method = "adjustMovementForSneaking", at = @At("HEAD"), cancellable = true)
    private void onAdjustMovementForSneaking(Vec3d movement, MovementType type, CallbackInfoReturnable<Vec3d> cir) {
        // Only apply to local player
        Entity entity = (Entity) (Object) this;
        if (!(entity instanceof net.minecraft.client.network.ClientPlayerEntity)) {
            return;
        }
        if (entity != net.minecraft.client.MinecraftClient.getInstance().player) {
            return;
        }
        
        // Check Scaffold safe walk
        Scaffold scaffold = ModuleManager.INSTANCE.getModule(Scaffold.class);
        if (scaffold != null && scaffold.isEnabled() && scaffold.isSafeWalkEnabled()) {
            // Apply safe walk movement adjustment
            double x = movement.x;
            double z = movement.z;
            double stepHeight = 0.05;
            
            // Limit movement at ledges
            while (x != 0.0 && ((Entity)(Object)this).getWorld().isSpaceEmpty((Entity)(Object)this, ((Entity)(Object)this).getBoundingBox().offset(x, -stepHeight, 0.0))) {
                if (x < 0.05 && x >= -0.05) {
                    x = 0.0;
                } else if (x > 0.0) {
                    x -= 0.05;
                } else {
                    x += 0.05;
                }
            }
            
            while (z != 0.0 && ((Entity)(Object)this).getWorld().isSpaceEmpty((Entity)(Object)this, ((Entity)(Object)this).getBoundingBox().offset(0.0, -stepHeight, z))) {
                if (z < 0.05 && z >= -0.05) {
                    z = 0.0;
                } else if (z > 0.0) {
                    z -= 0.05;
                } else {
                    z += 0.05;
                }
            }
            
            while (x != 0.0 && z != 0.0 && ((Entity)(Object)this).getWorld().isSpaceEmpty((Entity)(Object)this, ((Entity)(Object)this).getBoundingBox().offset(x, -stepHeight, z))) {
                if (x < 0.05 && x >= -0.05) {
                    x = 0.0;
                } else if (x > 0.0) {
                    x -= 0.05;
                } else {
                    x += 0.05;
                }
                
                if (z < 0.05 && z >= -0.05) {
                    z = 0.0;
                } else if (z > 0.0) {
                    z -= 0.05;
                } else {
                    z += 0.05;
                }
            }
            
            cir.setReturnValue(new Vec3d(x, movement.y, z));
            return;
        }
        
        // Check AutoWalk safe walk
        AutoWalk autoWalk = ModuleManager.INSTANCE.getModule(AutoWalk.class);
        if (autoWalk != null && autoWalk.isEnabled() && autoWalk.isSafeWalkEnabled()) {
            // Apply safe walk movement adjustment
            double x = movement.x;
            double z = movement.z;
            double stepHeight = 0.05;
            
            // Limit movement at ledges
            while (x != 0.0 && ((Entity)(Object)this).getWorld().isSpaceEmpty((Entity)(Object)this, ((Entity)(Object)this).getBoundingBox().offset(x, -stepHeight, 0.0))) {
                if (x < 0.05 && x >= -0.05) {
                    x = 0.0;
                } else if (x > 0.0) {
                    x -= 0.05;
                } else {
                    x += 0.05;
                }
            }
            
            while (z != 0.0 && ((Entity)(Object)this).getWorld().isSpaceEmpty((Entity)(Object)this, ((Entity)(Object)this).getBoundingBox().offset(0.0, -stepHeight, z))) {
                if (z < 0.05 && z >= -0.05) {
                    z = 0.0;
                } else if (z > 0.0) {
                    z -= 0.05;
                } else {
                    z += 0.05;
                }
            }
            
            while (x != 0.0 && z != 0.0 && ((Entity)(Object)this).getWorld().isSpaceEmpty((Entity)(Object)this, ((Entity)(Object)this).getBoundingBox().offset(x, -stepHeight, z))) {
                if (x < 0.05 && x >= -0.05) {
                    x = 0.0;
                } else if (x > 0.0) {
                    x -= 0.05;
                } else {
                    x += 0.05;
                }
                
                if (z < 0.05 && z >= -0.05) {
                    z = 0.0;
                } else if (z > 0.0) {
                    z -= 0.05;
                } else {
                    z += 0.05;
                }
            }
            
            cir.setReturnValue(new Vec3d(x, movement.y, z));
        }
    }
}
