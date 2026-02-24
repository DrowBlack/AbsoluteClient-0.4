package com.absolute.client.mixin;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.PendingUpdateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientWorld.class)
public interface IClientWorld {
    @Accessor("pendingUpdateManager")
    PendingUpdateManager getPendingUpdateManager();
}