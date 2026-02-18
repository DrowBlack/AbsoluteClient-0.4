package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.render.TimeChanger;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public class TimeChangerMixin {

    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void onGetTimeOfDay(CallbackInfoReturnable<Long> cir) {
        TimeChanger timeChanger = ModuleManager.INSTANCE.getModule(TimeChanger.class);
        if (timeChanger != null && timeChanger.isEnabled()) {
            long t = 0;
            // Access settings via public methods/fields if available, or just get instance and cast/access
            // Ideally we'd move the "getTime" logic to TimeChanger class to expose it cleanly
            // But checking settings directly here:
            
            // We need to access the setting values. 
            // Since settings are private in the module usually, we should add a getter or public field.
            // But they are usually public or package-private in this codebase?
            // Checking Trails.java/TimeChanger.java... they are private final.
            // But Modules usually have getSetting? Or I can cast.
            // Actually, in TimeChanger.java I made them private final.
            
            // Let's rely on TimeChanger having a public method `getClientTime()` or similar?
            // Or use reflection? 
            // Or better, update TimeChanger to have a helper.
            
            // For now, I'll assumme I can access them or modify TimeChanger to make them public or provide a getter.
            // I'll modify TimeChanger in the next step to add a getter if needed.
            // But wait, I can modify TimeChanger right now.
            
            // Actually, let's just use the logic in TimeChanger. 
            // I'll add a public static long overrideTime = -1; to TimeChanger?
            // No, instance based is better.
            
            // Let's expect TimeChanger to have a method.
            // I will blindly call `timeChanger.getOverrideTime()` in this mixin, and then implement it in TimeChanger.
            
             cir.setReturnValue(timeChanger.getOverrideTime());
        }
    }
}
