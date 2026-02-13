package com.absolute.client.mixin;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(ClientWorld.class)
public interface ClientWorldAccessor {
    //@Accessor("blockEntities")
    //List<BlockEntity> getBlockEntities();
}
