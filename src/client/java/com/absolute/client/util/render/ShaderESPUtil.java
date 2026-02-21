package com.absolute.client.util.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

public class ShaderESPUtil {

    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static Framebuffer entityFramebuffer;
    
    // 1.21.4 Düzeltmesi: 3. Parametre olarak Defines.EMPTY eklendi!
    public static final ShaderProgramKey GLOW_SHADER_KEY = new ShaderProgramKey(
            Identifier.of("absolute", "core/entityglow"), 
            VertexFormats.POSITION_TEXTURE, 
            Defines.EMPTY
    );

    public static void renderEntityGlow(MatrixStack matrices, LivingEntity target, int hexColor, float radius) {
        if (mc.getEntityRenderDispatcher().camera == null || target == null) return;

        setupFramebuffer();

        entityFramebuffer.clear();
        entityFramebuffer.beginWrite(true);
        
        RenderSystem.disableBlend();
        mc.getEntityRenderDispatcher().render(
                target, 
                target.getX() - mc.getEntityRenderDispatcher().camera.getPos().x,
                target.getY() - mc.getEntityRenderDispatcher().camera.getPos().y,
                target.getZ() - mc.getEntityRenderDispatcher().camera.getPos().z,
                mc.getRenderTickCounter().getTickDelta(true),
                matrices, 
                mc.getBufferBuilders().getEntityVertexConsumers(), 
                0xF000F0
        );
        mc.getBufferBuilders().getEntityVertexConsumers().draw();
        
        mc.getFramebuffer().beginWrite(true);

        applyGlowShader(hexColor, radius);
    }

    private static void setupFramebuffer() {
        int width = mc.getWindow().getFramebufferWidth();
        int height = mc.getWindow().getFramebufferHeight();

        if (entityFramebuffer == null) {
            entityFramebuffer = new SimpleFramebuffer(width, height, true);
        } else if (entityFramebuffer.textureWidth != width || entityFramebuffer.textureHeight != height) {
            entityFramebuffer.resize(width, height);
        }
    }

    private static void applyGlowShader(int hexColor, float radius) {
        float r = ((hexColor >> 16) & 0xFF) / 255.0f;
        float g = ((hexColor >> 8) & 0xFF) / 255.0f;
        float b = (hexColor & 0xFF) / 255.0f;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);

        RenderSystem.setShader(GLOW_SHADER_KEY);
        ShaderProgram shader = RenderSystem.getShader();

        if (shader != null) {
            if (shader.getUniform("texelSize") != null) {
                shader.getUniform("texelSize").set(1.0f / mc.getWindow().getFramebufferWidth(), 1.0f / mc.getWindow().getFramebufferHeight());
            }
            if (shader.getUniform("color") != null) {
                shader.getUniform("color").set(r, g, b);
            }
            if (shader.getUniform("radius") != null) {
                shader.getUniform("radius").set(radius);
            }
            if (shader.getUniform("divider") != null) {
                shader.getUniform("divider").set(radius / 2.0f);
            }
            if (shader.getUniform("maxSample") != null) {
                shader.getUniform("maxSample").set(10.0f);
            }
        }

        RenderSystem.setShaderTexture(0, entityFramebuffer.getColorAttachment());
        
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
        Matrix4f matrix = new Matrix4f().ortho(0, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight(), 0, 1000, 3000);
        
        bufferBuilder.vertex(matrix, 0, mc.getWindow().getScaledHeight(), 0).texture(0, 0);
        bufferBuilder.vertex(matrix, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight(), 0).texture(1, 0);
        bufferBuilder.vertex(matrix, mc.getWindow().getScaledWidth(), 0, 0).texture(1, 1);
        bufferBuilder.vertex(matrix, 0, 0, 0).texture(0, 1);
        
        BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}