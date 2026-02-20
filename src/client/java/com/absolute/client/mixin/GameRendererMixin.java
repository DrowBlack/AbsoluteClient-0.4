package com.absolute.client.mixin;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.render.AspectRatio;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @Shadow
    private float zoom;

    @Shadow
    private float zoomX;

    @Shadow
    private float zoomY;

    @Shadow
    private float viewDistance;

    @Inject(method = "getBasicProjectionMatrix", at = @At("TAIL"), cancellable = true)
    public void getBasicProjectionMatrixHook(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        AspectRatio aspectRatio = (AspectRatio) ModuleManager.INSTANCE.getModule(AspectRatio.class);
        if (aspectRatio != null && aspectRatio.isEnabled()) {
            MatrixStack matrixStack = new MatrixStack();
            matrixStack.peek().getPositionMatrix().identity();
            if (zoom != 1.0f) {
                matrixStack.translate(zoomX, -zoomY, 0.0f);
                matrixStack.scale(zoom, zoom, 1.0f);
            }
            matrixStack.peek().getPositionMatrix().mul(
                new Matrix4f().setPerspective(
                    (float) (fov * 0.01745329238474369), 
                    aspectRatio.getRatio(), 
                    0.05f, 
                    viewDistance * 4.0f
                )
            );
            cir.setReturnValue(matrixStack.peek().getPositionMatrix());
        }
    }

    // İŞTE BURADAKİ SHIFT=AFTER KISMINI SİLDİK!
    @Inject(method = "renderWorld", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/GameRenderer;renderHand(Lnet/minecraft/client/render/Camera;FLorg/joml/Matrix4f;)V"))
    public void postRender3dHook(net.minecraft.client.render.RenderTickCounter tickCounter, CallbackInfo ci) {
        if (net.minecraft.client.MinecraftClient.getInstance().player == null) return;
        
        MatrixStack matrixStack = new MatrixStack();
        ModuleManager.INSTANCE.onRender3D(matrixStack);
    }
}