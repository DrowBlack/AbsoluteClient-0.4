package com.absolute.client.mixin;

import com.absolute.client.module.impl.render.Chams;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.Color;

@Mixin(LivingEntityRenderer.class)
public abstract class ChamsMixin {
    
    @Unique
    private static final float OUTLINE_SCALE = 1.02f;
    
    @Inject(method = "render", at = @At("HEAD"))
    private void onRenderHead(LivingEntityRenderState state, MatrixStack matrixStack, 
                             VertexConsumerProvider vertexConsumerProvider, int light, CallbackInfo ci) {
        if (Chams.INSTANCE == null || !Chams.INSTANCE.isEnabled()) return;
        
        String mode = Chams.INSTANCE.getMode().getValue();
        
        // Disable depth test to render through walls
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        
        // Enable blending for transparency
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        
        // For fill or both modes
        if (mode.equals("Fill") || mode.equals("Both")) {
            // Enable polygon offset to render on top
            GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
            GL11.glPolygonOffset(1.0f, -1500000.0f);
            
            // Apply fill color with opacity
            applyChamsColor(true);
        }
        
        // For outline only mode
        if (mode.equals("Outline")) {
            // Scale up slightly for outline effect
            matrixStack.push();
            matrixStack.scale(OUTLINE_SCALE, OUTLINE_SCALE, OUTLINE_SCALE);
            
            // Enable line rendering with smooth lines
            GL11.glEnable(GL11.GL_LINE_SMOOTH);
            GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
            
            float lineWidth = Chams.INSTANCE.getGlowWidth().getValue().floatValue();
            GL11.glLineWidth(lineWidth);
            
            // Use polygon mode for wireframe
            GL11.glPolygonMode(GL11.GL_FRONT_AND_BACK, GL11.GL_LINE);
            
            // Apply outline color
            applyChamsColor(false);
        }
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void onRenderTail(LivingEntityRenderState state, MatrixStack matrixStack, 
                             VertexConsumerProvider vertexConsumerProvider, int light, CallbackInfo ci) {
        if (Chams.INSTANCE == null || !Chams.INSTANCE.isEnabled()) return;
        
        String mode = Chams.INSTANCE.getMode().getValue();
        
        // Restore polygon mode if outline was used
        if (mode.equals("Outline")) {
            GL11.glPolygonMode(GL11.GL_FRONT_AND_BACK, GL11.GL_FILL);
            GL11.glDisable(GL11.GL_LINE_SMOOTH);
            matrixStack.pop();
        }
        
        // Restore OpenGL state
        GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
        GL11.glPolygonOffset(1.0f, 0.0f);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        
        // Reset color
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        
        // For "Both" mode, render outline on top of fill
        if (mode.equals("Both")) {
            renderOutlinePass(state, matrixStack, vertexConsumerProvider, light);
        }
    }
    
    @Unique
    private void renderOutlinePass(LivingEntityRenderState state, MatrixStack matrixStack,
                                   VertexConsumerProvider vertexConsumerProvider, int light) {
        // Save current state
        matrixStack.push();
        
        // Disable depth test
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        
        // Scale up slightly for outline
        matrixStack.scale(OUTLINE_SCALE, OUTLINE_SCALE, OUTLINE_SCALE);
        
        // Enable smooth lines
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
        
        float lineWidth = Chams.INSTANCE.getGlowWidth().getValue().floatValue();
        GL11.glLineWidth(lineWidth);
        
        // Enable wireframe mode
        GL11.glPolygonMode(GL11.GL_FRONT_AND_BACK, GL11.GL_LINE);
        
        // Apply outline color with glow intensity
        applyChamsColor(false);
        
        // Restore state
        GL11.glPolygonMode(GL11.GL_FRONT_AND_BACK, GL11.GL_FILL);
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        
        matrixStack.pop();
        
        // Reset color
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
    }
    
    @Unique
    private void applyChamsColor(boolean isFill) {
        if (Chams.INSTANCE == null) return;
        
        Color color = new Color(Chams.INSTANCE.getEntityColor().getValue(), true);
        
        // Apply pulse effect
        if (Chams.INSTANCE.getPulse().getValue()) {
            color = applyPulse(color);
        }
        
        // Apply shine effect for fill
        if (isFill && Chams.INSTANCE.getShine().getValue()) {
            color = applyShine(color);
        }
        
        // Apply opacity for fill
        if (isFill) {
            int opacity = Chams.INSTANCE.getOpacity().getValue().intValue();
            color = new Color(color.getRed(), color.getGreen(), color.getBlue(), opacity);
        } else {
            // Apply glow intensity for outline
            float intensity = Chams.INSTANCE.getGlowIntensity().getValue().floatValue();
            int alpha = (int) (color.getAlpha() * intensity);
            color = new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.min(255, alpha));
        }
        
        // Extract RGBA components
        float r = color.getRed() / 255.0f;
        float g = color.getGreen() / 255.0f;
        float b = color.getBlue() / 255.0f;
        float a = color.getAlpha() / 255.0f;
        
        // Apply color to shader
        RenderSystem.setShaderColor(r, g, b, a);
    }
    
    @Unique
    private Color applyPulse(Color color) {
        long time = System.currentTimeMillis();
        double pulse = (Math.sin(time / 500.0) + 1.0) / 2.0;
        int newAlpha = (int) (color.getAlpha() * (0.5 + pulse * 0.5));
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), newAlpha);
    }
    
    @Unique
    private Color applyShine(Color color) {
        long time = System.currentTimeMillis();
        double shine = (Math.sin(time / 300.0) + 1.0) / 2.0 * 0.3;
        
        int r = Math.min(255, (int)(color.getRed() * (1.0 + shine)));
        int g = Math.min(255, (int)(color.getGreen() * (1.0 + shine)));
        int b = Math.min(255, (int)(color.getBlue() * (1.0 + shine)));
        
        return new Color(r, g, b, color.getAlpha());
    }
}
