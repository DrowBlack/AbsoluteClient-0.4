package com.absolute.client.mixin;

import com.absolute.client.module.impl.Xray;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.block.AbstractBlock$AbstractBlockState")
public abstract class XrayMixin {

    @Inject(method = "isSideInvisible", at = @At("HEAD"), cancellable = true)
    private void onIsSideInvisible(BlockState state, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (Xray.isXrayEnabled()) {
            boolean visible = Xray.isVisible(state.getBlock());
            if (visible) {
                cir.setReturnValue(false); // Do NOT hide ores
            } else {
                cir.setReturnValue(true); // HIDE stone/others
            }
        }
    }
}