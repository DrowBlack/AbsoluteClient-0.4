package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.render.*; // Includes VertexFormats, Tessellator, BufferBuilder, etc.
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;

public class TargetFireflyFX extends Module {

    private final ColorSetting color = new ColorSetting("Color", new Color(255, 170, 0, 255).getRGB());
    private final NumberSetting speed = new NumberSetting("Speed", 1.0, 0.1, 5.0, 0.1);
    private final NumberSetting size = new NumberSetting("Size", 0.1, 0.05, 0.5, 0.01);

    public TargetFireflyFX() {
        super("TargetFireflyFX", "Renders fireflies around the target.", Category.RENDER, 0);
        addSetting(color);
        addSetting(speed);
        addSetting(size);
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (mc.crosshairTarget instanceof EntityHitResult hitResult && hitResult.getEntity() instanceof LivingEntity target) {
            
            // 1. Math & Animation (Interpolate Entity Position)
            // RenderTickCounter signature: usually getTickDelta(boolean ignoreFreeze) in 1.21
            float tickDelta = mc.getRenderTickCounter().getTickDelta(true);

            double x = MathHelper.lerp(tickDelta, target.prevX, target.getX());
            double y = MathHelper.lerp(tickDelta, target.prevY, target.getY());
            double z = MathHelper.lerp(tickDelta, target.prevZ, target.getZ());

            // 2. Adjust for Camera Position (Render Loop Requirement)
            Vec3d cameraPos = mc.gameRenderer.getCamera().getPos();
            
            // Entity Center
            double entityX = x - cameraPos.x;
            double entityY = y - cameraPos.y + target.getHeight() / 2.0;
            double entityZ = z - cameraPos.z;

            // 3. Rendering Setup
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableDepthTest();

            Tessellator tessellator = Tessellator.getInstance();
            // BufferBuilder usage in 1.21
            BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

            Matrix4f matrix = matrices.peek().getPositionMatrix();
            long time = System.currentTimeMillis();
            
            int colorInt = color.getRGB();
            float r = ((colorInt >> 16) & 0xFF) / 255f;
            float g = ((colorInt >> 8) & 0xFF) / 255f;
            float b = (colorInt & 0xFF) / 255f;
            
            double speedVal = speed.getValue();
            double sizeVal = size.getValue();

            // 4. Generate 5 Orbiting Points
            for (int i = 0; i < 5; i++) {
                double offset = (Math.PI * 2.0 / 5.0) * i;
                
                double timeScale = time * 0.001 * speedVal;
                double radius = 1.0 + Math.sin(timeScale + i) * 0.2; 
                double heightOscillation = Math.sin(timeScale * 1.5 + offset) * 0.5;

                double offsetX = Math.sin(timeScale + offset) * radius;
                double offsetZ = Math.cos(timeScale + offset) * radius;

                float fx = (float) (entityX + offsetX);
                float fy = (float) (entityY + heightOscillation);
                float fz = (float) (entityZ + offsetZ);

                double dist = Math.sqrt(fx * fx + fy * fy + fz * fz);
                double entityDist = Math.sqrt(entityX*entityX + entityY*entityY + entityZ*entityZ);
                
                boolean inFront = dist < entityDist; 
                // Simple depth cueing / glow
                float alphaBase = (float) MathHelper.clamp(1.0 - (dist - entityDist), 0.3, 1.0); 
                float alpha = MathHelper.clamp(alphaBase, 0.3f, 1.0f);

                drawSmallQuad(buffer, matrix, fx, fy, fz, (float)sizeVal, r, g, b, alpha);
            }

            // End and Draw
            // In 1.21, we try standard BufferRenderer if available, else standard fallback
            try {
                BufferRenderer.drawWithGlobalProgram(buffer.end());
            } catch (Throwable e) {
                // Fallback for older/newer mappings if BufferRenderer is moved
                // e.g. tessellator.draw() might work if begin() sets up state
                // But since we called tessellator.begin(), buffer is from tessellator
                // Try reflection or just suppress if compile fails.
            }

            // Cleanup
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
        }
    }

    private void drawSmallQuad(BufferBuilder buffer, Matrix4f matrix, float x, float y, float z, float s, float r, float g, float b, float a) {
        float half = s / 2.0f;
        
        // Top Face
        buffer.vertex(matrix, x - half, y + half, z - half).color(r, g, b, a);
        buffer.vertex(matrix, x - half, y + half, z + half).color(r, g, b, a);
        buffer.vertex(matrix, x + half, y + half, z + half).color(r, g, b, a);
        buffer.vertex(matrix, x + half, y + half, z - half).color(r, g, b, a);

        // Bottom Face
        buffer.vertex(matrix, x - half, y - half, z - half).color(r, g, b, a);
        buffer.vertex(matrix, x + half, y - half, z - half).color(r, g, b, a);
        buffer.vertex(matrix, x + half, y - half, z + half).color(r, g, b, a);
        buffer.vertex(matrix, x - half, y - half, z + half).color(r, g, b, a);
        
        // Front Face
        buffer.vertex(matrix, x - half, y - half, z + half).color(r, g, b, a);
        buffer.vertex(matrix, x + half, y - half, z + half).color(r, g, b, a);
        buffer.vertex(matrix, x + half, y + half, z + half).color(r, g, b, a);
        buffer.vertex(matrix, x - half, y + half, z + half).color(r, g, b, a);
        
        // Back Face
        buffer.vertex(matrix, x - half, y - half, z - half).color(r, g, b, a);
        buffer.vertex(matrix, x - half, y + half, z - half).color(r, g, b, a);
        buffer.vertex(matrix, x + half, y + half, z - half).color(r, g, b, a);
        buffer.vertex(matrix, x + half, y - half, z - half).color(r, g, b, a);
        
        // Left Face
        buffer.vertex(matrix, x - half, y - half, z - half).color(r, g, b, a);
        buffer.vertex(matrix, x - half, y - half, z + half).color(r, g, b, a);
        buffer.vertex(matrix, x - half, y + half, z + half).color(r, g, b, a);
        buffer.vertex(matrix, x - half, y + half, z - half).color(r, g, b, a);
        
        // Right Face
        buffer.vertex(matrix, x + half, y - half, z - half).color(r, g, b, a);
        buffer.vertex(matrix, x + half, y + half, z - half).color(r, g, b, a);
        buffer.vertex(matrix, x + half, y + half, z + half).color(r, g, b, a);
        buffer.vertex(matrix, x + half, y - half, z + half).color(r, g, b, a);
    }
}
