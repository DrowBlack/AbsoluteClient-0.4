package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.render.TextureStorage;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.*;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;

/**
 * Target ESP - Rotating capture mark texture
 * Shows on crosshair target, disappears when target moves away
 */
public class TargetESP extends Module {
    
    private final ColorSetting color = new ColorSetting("Color", 0xFF00FFFF);
    private final NumberSetting maxDistance = new NumberSetting("Max Distance", 9.0, 5.0, 20.0, 0.5);
    private final NumberSetting rotationSpeed = new NumberSetting("Rotation Speed", 1.0, 0.1, 5.0, 0.1);
    private final NumberSetting size = new NumberSetting("Size", 1.5, 0.5, 3.0, 0.1);
    
    private float espValue = 1f;
    private float prevEspValue = 0f;
    private float espSpeed = 1f;
    private boolean flipSpeed = false;
    private net.minecraft.entity.LivingEntity lockedTarget = null;
    
    public TargetESP() {
        super("TargetESP", "Rotating capture mark on crosshair target", Category.RENDER, 0);
        addSetting(color);
        addSetting(maxDistance);
        addSetting(rotationSpeed);
        addSetting(size);
    }
    
    @Override
    public void onEnable() {
        lockedTarget = null;
    }
    
    @Override
    public void onDisable() {
        lockedTarget = null;
    }
    
    @Override
    public void onRender3D(MatrixStack stack) {
        if (mc.world == null || mc.player == null) return;
        
        // Target logic - same as TargetSpinningCircleFX
        if (mc.crosshairTarget instanceof net.minecraft.util.hit.EntityHitResult hit && hit.getEntity() instanceof net.minecraft.entity.LivingEntity le) {
            lockedTarget = le;
        }
        if (lockedTarget != null) {
            if (!lockedTarget.isAlive() || mc.player.distanceTo(lockedTarget) > maxDistance.getValue().doubleValue()) {
                lockedTarget = null;
            }
        }
        if (lockedTarget == null) return;
        
        Vec3d cameraPos = mc.gameRenderer.getCamera().getPos();
        renderNurikZapenESP(stack, lockedTarget, cameraPos);
    }
    
    @Override
    public void onTick() {
        prevEspValue = espValue;
        espValue += espSpeed * rotationSpeed.getValue().floatValue();
        
        if (espSpeed > 25) flipSpeed = true;
        if (espSpeed < -25) flipSpeed = false;
        espSpeed = flipSpeed ? espSpeed - 0.5f : espSpeed + 0.5f;
    }
    
    private void renderNurikZapenESP(MatrixStack stack, Entity target, Vec3d cameraPos) {
        float tickDelta = mc.getRenderTickCounter().getTickDelta(true);
        Camera camera = mc.gameRenderer.getCamera();
        
        double tPosX = MathHelper.lerp(tickDelta, target.prevX, target.getX()) - cameraPos.x;
        double tPosY = MathHelper.lerp(tickDelta, target.prevY, target.getY()) - cameraPos.y;
        double tPosZ = MathHelper.lerp(tickDelta, target.prevZ, target.getZ()) - cameraPos.z;
        
        stack.push();
        stack.translate(tPosX, tPosY + target.getEyeHeight(target.getPose()) / 2f, tPosZ);
        
        // Billboard rotation to face camera
        stack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
        stack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
        
        // Apply spinning rotation
        float interpolatedRotation = MathHelper.lerp(tickDelta, prevEspValue, espValue);
        stack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(interpolatedRotation));
        
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.setShaderTexture(0, TextureStorage.capture);
        
        float sizeValue = size.getValue().floatValue();
        stack.translate(-sizeValue / 2, -sizeValue / 2, -0.01);
        
        Matrix4f matrix = stack.peek().getPositionMatrix();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        
        BufferBuilder buffer = Tessellator.getInstance().begin(
            VertexFormat.DrawMode.QUADS, 
            VertexFormats.POSITION_TEXTURE_COLOR
        );
        
        long time = System.currentTimeMillis();
        
        // Calculate colors for each corner with hue shift
        int color1 = getColorWithHue(time, 90);
        int color2 = getColorWithHue(time, 0);
        int color3 = getColorWithHue(time, 180);
        int color4 = getColorWithHue(time, 270);
        
        buffer.vertex(matrix, 0, sizeValue, 0).texture(0f, 1f).color(color1);
        buffer.vertex(matrix, sizeValue, sizeValue, 0).texture(1f, 1f).color(color2);
        buffer.vertex(matrix, sizeValue, 0, 0).texture(1f, 0).color(color3);
        buffer.vertex(matrix, 0, 0, 0).texture(0, 0).color(color4);
        
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        
        stack.pop();
    }
    
    private int getColorWithHue(long time, int offset) {
        int baseColor = color.getValue();
        
        // Extract RGB from base color
        int r = (baseColor >> 16) & 0xFF;
        int g = (baseColor >> 8) & 0xFF;
        int b = baseColor & 0xFF;
        int a = (baseColor >> 24) & 0xFF;
        if (a == 0) a = 255;
        
        // Apply hue shift based on time and offset
        float hueShift = ((offset / 360f) + (time / 3600f)) % 1.0f;
        Color shiftedColor = Color.getHSBColor(hueShift, 1.0f, 1.0f);
        
        // Blend with base color
        int sr = shiftedColor.getRed();
        int sg = shiftedColor.getGreen();
        int sb = shiftedColor.getBlue();
        
        // Mix 50/50
        r = (r + sr) / 2;
        g = (g + sg) / 2;
        b = (b + sb) / 2;
        
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
