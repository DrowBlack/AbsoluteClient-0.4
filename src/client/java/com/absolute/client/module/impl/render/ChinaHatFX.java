package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;

public class ChinaHatFX extends Module {

    private final ModeSetting texture = new ModeSetting("Texture", "Hat 1", "Hat 1", "Hat 2", "Hat 3", "Hat 4", "Hat 5", "Hat 6", "Hat 7", "Hat 8");
    private final BooleanSetting colorize = new BooleanSetting("Colorize", false);
    private final ColorSetting color = new ColorSetting("Color", new Color(255, 255, 255, 255).getRGB());
    private final NumberSetting height = new NumberSetting("Height", 0.5, 0.1, 1.0, 0.05);
    private final NumberSetting radius = new NumberSetting("Radius", 0.65, 0.3, 1.2, 0.05);
    private final NumberSetting yOffset = new NumberSetting("Y Offset", 0.0, -0.5, 0.5, 0.05);
    private final NumberSetting segments = new NumberSetting("Segments", 64, 16, 128, 4);
    private final BooleanSetting spin = new BooleanSetting("Spin", false);
    private final NumberSetting spinSpeed = new NumberSetting("Spin Speed", 1.0, 0.1, 5.0, 0.1);
    private final BooleanSetting others = new BooleanSetting("Others", false);
    
    private float spinRotation = 0;

    public ChinaHatFX() {
        super("ChinaHatFX", "Renders a smooth textured china hat on your head.", Category.RENDER, 0);
        
        // Color only visible when colorize is enabled
        color.setVisible(() -> colorize.getValue());
        
        // Spin speed only visible when spin is enabled
        spinSpeed.setVisible(() -> spin.getValue());
        
        addSetting(texture);
        addSetting(colorize);
        addSetting(color);
        addSetting(height);
        addSetting(radius);
        addSetting(yOffset);
        addSetting(segments);
        addSetting(spin);
        addSetting(spinSpeed);
        addSetting(others);
    }
    
    private Identifier getTextureIdentifier() {
        String textureName = "hat0" + texture.getValue().charAt(4); // "Hat 1" -> "hat01"
        return Identifier.of("vegaline", "modules/chinahat/" + textureName + ".png");
    }

    @Override
    public void onRender3D(WorldRenderContext context) {
        if (mc.player == null || mc.gameRenderer.getCamera() == null) return;
        
        // Update spin rotation
        if (spin.getValue()) {
            spinRotation += spinSpeed.getValue().floatValue();
            if (spinRotation >= 360) spinRotation -= 360;
        }
        
        // Render for local player ONLY if not in First Person
        if (!mc.options.getPerspective().isFirstPerson()) {
            renderHat(context, mc.player);
        }
        
        // Render for others if enabled
        if (others.getValue()) {
            for (net.minecraft.entity.player.PlayerEntity player : mc.world.getPlayers()) {
                if (player != mc.player && !player.isInvisible()) {
                    renderHat(context, player);
                }
            }
        }
    }
    
    private void renderHat(WorldRenderContext context, net.minecraft.entity.LivingEntity entity) {
        MatrixStack matrices = context.matrixStack();
        Vec3d camPos = context.camera().getPos();

        // Smooth interpolation
        float tickDelta = context.tickCounter().getTickDelta(true);
        
        double x = MathHelper.lerp(tickDelta, entity.lastRenderX, entity.getX());
        double y = MathHelper.lerp(tickDelta, entity.lastRenderY, entity.getY());
        double z = MathHelper.lerp(tickDelta, entity.lastRenderZ, entity.getZ());
        
        // Camera offset
        double rX = x - camPos.x;
        double rY = y - camPos.y;
        double rZ = z - camPos.z;

        matrices.push();
        matrices.translate(rX, rY, rZ);
        
        // Smooth head rotation interpolation
        float prevYaw = entity.prevHeadYaw;
        float currentYaw = entity.headYaw;
        float interpolatedYaw = MathHelper.lerpAngleDegrees(tickDelta, prevYaw, currentYaw);
        
        matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(-interpolatedYaw));
        
        // Apply spin rotation if enabled
        if (spin.getValue()) {
            matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(spinRotation));
        }

        Matrix4f matrix = matrices.peek().getPositionMatrix();

        // Geometry
        double entityHeight = entity.getHeight();
        double hatHeight = height.getValue();
        double hatRadius = radius.getValue();
        double hatYOffset = yOffset.getValue();
        
        double topY = entityHeight + hatYOffset + hatHeight;
        double baseY = entityHeight + hatYOffset;
        
        int segmentCount = segments.getValue().intValue();

        // Color setup - apply to vertex colors directly
        Color c = new Color(color.getValue(), true);
        int red = colorize.getValue() ? c.getRed() : 255;
        int green = colorize.getValue() ? c.getGreen() : 255;
        int blue = colorize.getValue() ? c.getBlue() : 255;
        int alpha = c.getAlpha();

        // Enable smooth rendering
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f); // Don't tint via shader
        RenderSystem.disableCull(); // Render both sides
        
        // Get texture buffer
        Identifier hatTexture = getTextureIdentifier();
        VertexConsumer buffer = context.consumers().getBuffer(RenderLayer.getEntityTranslucent(hatTexture));
        
        // Full bright light value
        int fullBright = LightmapTextureManager.MAX_LIGHT_COORDINATE;
        
        // Render cone with smooth segments
        for (int i = 0; i < segmentCount; i++) {
            double angle1 = 2 * Math.PI * i / segmentCount;
            double angle2 = 2 * Math.PI * (i + 1) / segmentCount;
            
            // Smooth interpolation for positions
            float x1 = (float) (Math.cos(angle1) * hatRadius);
            float z1 = (float) (Math.sin(angle1) * hatRadius);
            float x2 = (float) (Math.cos(angle2) * hatRadius);
            float z2 = (float) (Math.sin(angle2) * hatRadius);
            
            // UV coordinates - radial mapping from center
            float u1 = (float) (0.5 + 0.5 * Math.cos(angle1));
            float v1 = (float) (0.5 + 0.5 * Math.sin(angle1));
            float u2 = (float) (0.5 + 0.5 * Math.cos(angle2));
            float v2 = (float) (0.5 + 0.5 * Math.sin(angle2));
            
            // Use upward normal for all vertices to avoid dark sides
            float nx = 0f;
            float ny = 1f;
            float nz = 0f;
            
            // Outside face - all vertices with same upward normal
            buffer.vertex(matrix, 0, (float) topY, 0)
                .color(red, green, blue, alpha)
                .texture(0.5f, 0.5f)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(fullBright)
                .normal(nx, ny, nz);
                
            buffer.vertex(matrix, x1, (float) baseY, z1)
                .color(red, green, blue, alpha)
                .texture(u1, v1)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(fullBright)
                .normal(nx, ny, nz);
                
            buffer.vertex(matrix, x2, (float) baseY, z2)
                .color(red, green, blue, alpha)
                .texture(u2, v2)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(fullBright)
                .normal(nx, ny, nz);
                
            buffer.vertex(matrix, 0, (float) topY, 0)
                .color(red, green, blue, alpha)
                .texture(0.5f, 0.5f)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(fullBright)
                .normal(nx, ny, nz);

            // Inside face (reverse winding) - also with upward normal
            buffer.vertex(matrix, 0, (float) topY, 0)
                .color(red, green, blue, alpha)
                .texture(0.5f, 0.5f)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(fullBright)
                .normal(nx, ny, nz);
                
            buffer.vertex(matrix, x2, (float) baseY, z2)
                .color(red, green, blue, alpha)
                .texture(u2, v2)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(fullBright)
                .normal(nx, ny, nz);
                
            buffer.vertex(matrix, x1, (float) baseY, z1)
                .color(red, green, blue, alpha)
                .texture(u1, v1)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(fullBright)
                .normal(nx, ny, nz);
                
            buffer.vertex(matrix, 0, (float) topY, 0)
                .color(red, green, blue, alpha)
                .texture(0.5f, 0.5f)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(fullBright)
                .normal(nx, ny, nz);
        }

        // Reset render state
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        
        matrices.pop();
    }
}
