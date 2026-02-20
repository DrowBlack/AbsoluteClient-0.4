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
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;

/**
 * Ghost Particles ESP - Floating firefly particles
 * Shows on crosshair target, disappears when target moves away
 */
public class GhostParticlesESP extends Module {
    
    private final ColorSetting color = new ColorSetting("Color", 0xFF00FFFF);
    private final NumberSetting maxDistance = new NumberSetting("Max Distance", 9.0, 5.0, 20.0, 0.5);
    private final NumberSetting particleCount = new NumberSetting("Particle Count", 14, 1, 40, 1);
    private final NumberSetting spiralFactor = new NumberSetting("Spiral Factor", 8, 1, 20, 1);
    private final NumberSetting waveIntensity = new NumberSetting("Wave Intensity", 1.8, 1.0, 10.0, 0.1);
    private final NumberSetting waveAmplitude = new NumberSetting("Wave Amplitude", 3.0, 0.1, 8.0, 0.1);
    
    private LivingEntity lockedTarget = null;
    
    public GhostParticlesESP() {
        super("GhostParticlesESP", "Floating ghost particles on crosshair target", Category.RENDER, 0);
        addSetting(color);
        addSetting(maxDistance);
        addSetting(particleCount);
        addSetting(spiralFactor);
        addSetting(waveIntensity);
        addSetting(waveAmplitude);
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
        renderGhosts(lockedTarget, cameraPos);
    }
    
    private void renderGhosts(Entity target, Vec3d cameraPos) {
        Camera camera = mc.gameRenderer.getCamera();
        float tickDelta = mc.getRenderTickCounter().getTickDelta(true);
        
        double tPosX = MathHelper.lerp(tickDelta, target.prevX, target.getX()) - cameraPos.x;
        double tPosY = MathHelper.lerp(tickDelta, target.prevY, target.getY()) - cameraPos.y;
        double tPosZ = MathHelper.lerp(tickDelta, target.prevZ, target.getZ()) - cameraPos.z;
        float iAge = MathHelper.lerp(tickDelta, target.age - 1, target.age);
        
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.setShaderTexture(0, TextureStorage.firefly);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        
        BufferBuilder buffer = Tessellator.getInstance().begin(
            VertexFormat.DrawMode.QUADS, 
            VertexFormats.POSITION_TEXTURE_COLOR
        );
        
        boolean canSee = mc.player.canSee(target);
        
        if (canSee) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
        } else {
            RenderSystem.disableDepthTest();
        }
        
        int length = (int) particleCount.getValue().doubleValue();
        int factor = (int) spiralFactor.getValue().doubleValue();
        float shaking = waveIntensity.getValue().floatValue();
        float amplitude = waveAmplitude.getValue().floatValue();
        long time = System.currentTimeMillis();
        
        int baseColor = color.getValue();
        int baseR = (baseColor >> 16) & 0xFF;
        int baseG = (baseColor >> 8) & 0xFF;
        int baseB = baseColor & 0xFF;
        
        // Three spirals with 120° offset
        for (int j = 0; j < 3; j++) {
            for (int i = 0; i <= length; i++) {
                double radians = Math.toRadians((((float) i / 1.5f + iAge) * factor + (j * 120)) % (factor * 360));
                double sinQuad = Math.sin(Math.toRadians(iAge * 2.5f + i * (j + 1)) * amplitude) / shaking;
                
                float offset = ((float) i / length);
                
                // Calculate position in world space
                double particleX = tPosX + Math.cos(radians) * target.getWidth();
                double particleY = tPosY + 1 + sinQuad;
                double particleZ = tPosZ + Math.sin(radians) * target.getWidth();
                
                // Create billboard matrix for this particle
                MatrixStack matrices = new MatrixStack();
                matrices.translate(particleX, particleY, particleZ);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camera.getYaw()));
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
                
                Matrix4f matrix = matrices.peek().getPositionMatrix();
                
                // Use base color with slight hue variation
                float hueShift = (offset * 0.3f + (time / 5000f)) % 1.0f * 0.2f;
                Color shiftedColor = Color.getHSBColor(hueShift, 0.5f, 1.0f);
                
                // Blend with base color
                int r = (baseR + shiftedColor.getRed()) / 2;
                int g = (baseG + shiftedColor.getGreen()) / 2;
                int b = (baseB + shiftedColor.getBlue()) / 2;
                int alpha = (int) (255 * offset);
                int colorValue = (alpha << 24) | (r << 16) | (g << 8) | b;
                
                float scale = Math.max(0.24f * offset, 0.2f);
                
                buffer.vertex(matrix, -scale, scale, 0).texture(0f, 1f).color(colorValue);
                buffer.vertex(matrix, scale, scale, 0).texture(1f, 1f).color(colorValue);
                buffer.vertex(matrix, scale, -scale, 0).texture(1f, 0).color(colorValue);
                buffer.vertex(matrix, -scale, -scale, 0).texture(0, 0).color(colorValue);
            }
        }
        
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        
        if (canSee) {
            RenderSystem.depthMask(true);
            RenderSystem.disableDepthTest();
        } else {
            RenderSystem.enableDepthTest();
        }
        
        RenderSystem.disableBlend();
    }
}
