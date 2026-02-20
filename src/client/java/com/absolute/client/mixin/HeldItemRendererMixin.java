package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.render.ViewModel;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mixin for HeldItemRenderer to customize first-person hand rendering.
 * Allows modification of translation, rotation, and scale for both hands.
 */
@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {

    /**
     * Inject into renderFirstPersonItem to apply custom transformations.
     * This is called for rendering items in first-person view.
     */
    @Inject(
            method = "renderFirstPersonItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;push()V", shift = At.Shift.AFTER)
    )
    private void onRenderFirstPersonItem(
            AbstractClientPlayerEntity player,
            float tickDelta,
            float pitch,
            Hand hand,
            float swingProgress,
            ItemStack item,
            float equipProgress,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            CallbackInfo ci
    ) {
        ViewModel viewModel = ModuleManager.INSTANCE.getModule(ViewModel.class);
        if (viewModel == null || !viewModel.isEnabled()) return;

        // Determine which hand this is
        boolean isMainHand = (hand == Hand.MAIN_HAND);

        // Apply transformations based on hand
        if (isMainHand && viewModel.isMainHandEnabled()) {
            applyTransformations(matrices, viewModel, true);
        } else if (!isMainHand && viewModel.isOffHandEnabled()) {
            applyTransformations(matrices, viewModel, false);
        }
    }

    /**
     * Apply custom transformations to the MatrixStack.
     * 
     * @param matrices The MatrixStack to transform
     * @param viewModel The ViewModel module instance
     * @param isMainHand Whether this is the main hand (true) or offhand (false)
     */
    private void applyTransformations(MatrixStack matrices, ViewModel viewModel, boolean isMainHand) {
        // Get transformation values based on hand
        double transX, transY, transZ;
        double pitch, yaw, roll;
        double scaleX, scaleY, scaleZ;

        if (isMainHand) {
            transX = viewModel.getMainHandX();
            transY = viewModel.getMainHandY();
            transZ = viewModel.getMainHandZ();
            pitch = viewModel.getMainHandPitch();
            yaw = viewModel.getMainHandYaw();
            roll = viewModel.getMainHandRoll();
            scaleX = viewModel.getMainHandScaleX();
            scaleY = viewModel.getMainHandScaleY();
            scaleZ = viewModel.getMainHandScaleZ();
        } else {
            transX = viewModel.getOffHandX();
            transY = viewModel.getOffHandY();
            transZ = viewModel.getOffHandZ();
            pitch = viewModel.getOffHandPitch();
            yaw = viewModel.getOffHandYaw();
            roll = viewModel.getOffHandRoll();
            scaleX = viewModel.getOffHandScaleX();
            scaleY = viewModel.getOffHandScaleY();
            scaleZ = viewModel.getOffHandScaleZ();
        }

        // Apply translation
        matrices.translate(transX, transY, transZ);

        // Apply rotation (order: pitch -> yaw -> roll)
        if (pitch != 0.0) {
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees((float) pitch));
        }
        if (yaw != 0.0) {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float) yaw));
        }
        if (roll != 0.0) {
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float) roll));
        }

        // Apply scale
        matrices.scale((float) scaleX, (float) scaleY, (float) scaleZ);
    }
}
