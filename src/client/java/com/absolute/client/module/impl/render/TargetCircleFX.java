package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.*;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;

/**
 * Target Circle FX - Rising spiral cylinder
 * Shows on crosshair target, disappears when target moves away
 */
public class TargetCircleFX extends Module {
    
    private final ColorSetting color = new ColorSetting("Color", 0xFFFF00FF);
    private final NumberSetting maxDistance = new NumberSetting("Max Distance", 9.0, 5.0, 20.0, 0.5);
    private final NumberSetting opacity = new NumberSetting("Opacity", 170, 50, 255, 5);
    private final NumberSetting speed = new NumberSetting("Animation Speed", 0.15, 0.05, 0.5, 0.05);
    
    private float circleStep = 0f;
    private float prevCircleStep = 0f;
    private LivingEntity lockedTarget = null;
    
    public TargetCircleFX() {
        super("TargetCircleFX", "Rising spiral cylinder on crosshair target", Category.RENDER, 0);
        addSetting(color);
        addSetting(maxDistance);
        addSetting(opacity);
        addSetting(speed);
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
        if (mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity le) {
            lockedTarget = le;
        }
        if (lockedTarget != null) {
            if (!lockedTarget.isAlive() || mc.player.distanceTo(lockedTarget) > maxDistance.getValue().doubleValue()) {
                lockedTarget = null;
            }
        }
        if (lockedTarget == null) return;
        
        Vec3d cameraPos = mc.gameRenderer.getCamera().getPos();
        renderCeikaPastaESP(stack, lockedTarget, cameraPos);
    }
    
    @Override
    public void onTick() {
        prevCircleStep = circleStep;
        circleStep += speed.getValue().floatValue();
    }
    
    private void renderCeikaPastaESP(MatrixStack stack, Entity target, Vec3d cameraPos) {
        float tickDelta = mc.getRenderTickCounter().getTickDelta(true);
        
        double cs = prevCircleStep + (circleStep - prevCircleStep) * tickDelta;
        double prevSinAnim = absSinAnimation(cs - 0.45f);
        double sinAnim = absSinAnimation(cs);
        
        double x = MathHelper.lerp(tickDelta, target.prevX, target.getX()) - cameraPos.x;
        double y = MathHelper.lerp(tickDelta, target.prevY, target.getY()) - cameraPos.y + prevSinAnim * target.getHeight();
        double z = MathHelper.lerp(tickDelta, target.prevZ, target.getZ()) - cameraPos.z;
        double nextY = MathHelper.lerp(tickDelta, target.prevY, target.getY()) - cameraPos.y + sinAnim * target.getHeight();
        
        stack.push();
        
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        
        BufferBuilder bufferBuilder = Tessellator.getInstance().begin(
            VertexFormat.DrawMode.TRIANGLE_STRIP, 
            VertexFormats.POSITION_COLOR
        );
        
        Matrix4f matrix = stack.peek().getPositionMatrix();
        long time = System.currentTimeMillis();
        int opacityValue = (int) opacity.getValue().doubleValue();
        
        for (int i = 0; i <= 30; i++) {
            float cos = (float) (x + Math.cos(i * 6.28 / 30) * target.getWidth() * 0.8);
            float sin = (float) (z + Math.sin(i * 6.28 / 30) * target.getWidth() * 0.8);
            
            // Use base color from settings
            int baseColor = color.getValue();
            int r = (baseColor >> 16) & 0xFF;
            int g = (baseColor >> 8) & 0xFF;
            int b = baseColor & 0xFF;
            
            // Apply slight hue shift for animation
            float hueShift = ((i / 30f) + (time / 5000f)) % 1.0f * 0.2f; // Subtle shift
            Color shiftedColor = Color.getHSBColor(hueShift, 0.5f, 1.0f);
            
            // Blend colors
            r = (r + shiftedColor.getRed()) / 2;
            g = (g + shiftedColor.getGreen()) / 2;
            b = (b + shiftedColor.getBlue()) / 2;
            
            // Top vertex with full opacity
            bufferBuilder.vertex(matrix, cos, (float) nextY, sin)
                .color(r, g, b, opacityValue);
            
            // Bottom vertex with zero opacity (fade out)
            bufferBuilder.vertex(matrix, cos, (float) y, sin)
                .color(r, g, b, 0);
        }
        
        BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
        
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        
        stack.pop();
    }
    
    private double absSinAnimation(double input) {
        return Math.abs(1 + Math.sin(input)) / 2;
    }
}
