package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ModeSetting;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.awt.Color;

/**
 * TargetESP - 2D Billboard Glowing Target Box
 * Renders glowing L-shaped corner brackets in front of players
 * Billboard style - always faces camera, rotates on Z-axis
 * Fully compliant with Minecraft 1.21.8 Fabric rendering standards
 */
public class TargetESP extends Module {

    private final ModeSetting colorMode = new ModeSetting("Color Mode", "Static", "Static", "RGB Chroma", "Health Based", "Rainbow Pulse");
    private final ColorSetting baseColor = new ColorSetting("Base Color", new Color(255, 0, 255, 255).getRGB());
    private final NumberSetting rotationSpeed = new NumberSetting("Rotation Speed", 2.0, 0.0, 10.0, 0.1);
    private final NumberSetting scale = new NumberSetting("Scale", 0.8, 0.3, 2.0, 0.05);
    private final NumberSetting distance = new NumberSetting("Distance", 0.5, 0.1, 2.0, 0.05);
    private final NumberSetting lineWidth = new NumberSetting("Line Width", 2.0, 0.5, 10.0, 0.5);
    private final NumberSetting glowRadius = new NumberSetting("Glow Radius", 0.15, 0.05, 0.5, 0.01);
    private final NumberSetting glowLayers = new NumberSetting("Glow Layers", 8.0, 1.0, 15.0, 1.0);
    private final NumberSetting glowIntensity = new NumberSetting("Glow Intensity", 1.0, 0.3, 2.0, 0.1);
    private final NumberSetting bracketSize = new NumberSetting("Bracket Size", 0.3, 0.1, 0.5, 0.05);
    private final BooleanSetting pulse = new BooleanSetting("Pulse Effect", true);
    private final NumberSetting pulseSpeed = new NumberSetting("Pulse Speed", 2.0, 0.5, 5.0, 0.1);
    private final BooleanSetting renderThroughWalls = new BooleanSetting("Through Walls", true);

    // Animation state
    private float rotationAngle = 0f;
    private long lastFrameTime = System.currentTimeMillis();

    public TargetESP() {
        super("TargetESP", "2D billboard glowing target box in front of players", Category.RENDER, 0);
        addSetting(colorMode);
        addSetting(baseColor);
        addSetting(rotationSpeed);
        addSetting(scale);
        addSetting(distance);
        addSetting(lineWidth);
        addSetting(glowRadius);
        addSetting(glowLayers);
        addSetting(glowIntensity);
        addSetting(bracketSize);
        addSetting(pulse);
        addSetting(pulseSpeed);
        addSetting(renderThroughWalls);
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (mc.world == null || mc.player == null) return;

        // Update rotation animation based on delta time
        long currentTime = System.currentTimeMillis();
        float deltaTime = (currentTime - lastFrameTime) / 1000.0f;
        lastFrameTime = currentTime;
        
        rotationAngle += rotationSpeed.getValue().floatValue() * deltaTime * 60f;
        if (rotationAngle >= 360f) rotationAngle -= 360f;

        // Get camera position and direction
        Vec3d cameraPos = mc.gameRenderer.getCamera().getPos();

        // Get vertex consumer provider
        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        
        // Choose render layer
        RenderLayer renderLayer = renderThroughWalls.getValue() 
            ? RenderLayer.getLines() 
            : RenderLayer.getLines();

        float tickDelta = 1.0f;

        // Render for each player entity
        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof PlayerEntity)) continue;
            if (entity == mc.player) continue;

            PlayerEntity player = (PlayerEntity) entity;

            // Get interpolated position
            Vec3d interpolatedPos = getInterpolatedPos(player, tickDelta);
            
            // Calculate position in front of player (billboard style)
            Vec3d playerToCamera = cameraPos.subtract(interpolatedPos).normalize();
            double dist = distance.getValue().doubleValue();
            Vec3d billboardPos = interpolatedPos.add(
                playerToCamera.x * dist,
                player.getHeight() * 0.6, // Göğüs hizası
                playerToCamera.z * dist
            );
            
            // Calculate render position relative to camera
            double renderX = billboardPos.x - cameraPos.x;
            double renderY = billboardPos.y - cameraPos.y;
            double renderZ = billboardPos.z - cameraPos.z;

            // Calculate color based on mode
            Color color = getColor(player);

            // Render the 2D billboard target box
            renderBillboardBox(matrices, immediate, renderLayer, renderX, renderY, renderZ, color);
        }

        // Draw all buffered vertices
        immediate.draw();
    }

    /**
     * Renders a 2D billboard box that always faces the camera
     */
    private void renderBillboardBox(MatrixStack matrices, VertexConsumerProvider provider, 
                                     RenderLayer renderLayer, double x, double y, double z, Color color) {
        matrices.push();
        
        // Translate to billboard position
        matrices.translate(x, y, z);
        
        // Billboard rotation - always face camera
        matrices.multiply(new Quaternionf().rotationY((float) Math.toRadians(-mc.gameRenderer.getCamera().getYaw())));
        matrices.multiply(new Quaternionf().rotationX((float) Math.toRadians(mc.gameRenderer.getCamera().getPitch())));
        
        // Apply Z-axis rotation for the spinning effect
        matrices.multiply(new Quaternionf().rotationZ((float) Math.toRadians(rotationAngle)));

        float size = scale.getValue().floatValue();
        
        // Pulse effect (sadece pulse varsa büyür/küçülür)
        if (pulse.getValue()) {
            float pulseValue = (float) Math.sin(System.currentTimeMillis() / 1000.0 * pulseSpeed.getValue().floatValue()) * 0.15f + 1.0f;
            size *= pulseValue;
        }

        int layers = (int) glowLayers.getValue().floatValue();
        float glowRad = glowRadius.getValue().floatValue();
        float intensity = glowIntensity.getValue().floatValue();
        float width = lineWidth.getValue().floatValue();

        // Draw multiple layers for intense glow effect
        for (int layer = 0; layer < layers; layer++) {
            float layerOffset = layer * glowRad;
            float layerScale = 1.0f + (layerOffset / size);
            
            // More aggressive alpha falloff for brighter core
            float normalizedLayer = layer / (float) layers;
            float alphaMultiplier = (float) Math.pow(1.0f - normalizedLayer, 2.0) * intensity;
            
            int alpha = (int) (color.getAlpha() * alphaMultiplier);
            alpha = Math.max(5, Math.min(255, alpha));
            
            Color layerColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);

            // Draw the bracket box at this layer with line width
            float layerWidth = width * (1.0f + normalizedLayer * 0.5f); // Dış katmanlar daha kalın
            drawBracketBox(matrices, provider, renderLayer, size * layerScale, layerColor, layerWidth);
        }

        matrices.pop();
    }

    /**
     * Draws the L-shaped corner brackets forming a 2D square
     */
    private void drawBracketBox(MatrixStack matrices, VertexConsumerProvider provider, 
                                 RenderLayer renderLayer, float size, Color color, float lineWidth) {
        VertexConsumer buffer = provider.getBuffer(renderLayer);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        float half = size / 2.0f;
        float bracketLen = size * bracketSize.getValue().floatValue();

        // Draw 4 L-shaped corner brackets with thickness
        // Top-Left corner
        drawThickLBracket(buffer, matrix, -half, half, 0, bracketLen, true, true, color, lineWidth);
        
        // Top-Right corner
        drawThickLBracket(buffer, matrix, half, half, 0, bracketLen, false, true, color, lineWidth);
        
        // Bottom-Right corner
        drawThickLBracket(buffer, matrix, half, -half, 0, bracketLen, false, false, color, lineWidth);
        
        // Bottom-Left corner
        drawThickLBracket(buffer, matrix, -half, -half, 0, bracketLen, true, false, color, lineWidth);
    }

    /**
     * Draws a thick L-shaped bracket at the specified corner
     */
    private void drawThickLBracket(VertexConsumer buffer, Matrix4f matrix, float x, float y, float z, 
                                    float length, boolean leftSide, boolean topSide, Color color, float thickness) {
        int r = color.getRed();
        int g = color.getGreen();
        int b = color.getBlue();
        int a = color.getAlpha();

        float halfThickness = thickness * 0.001f; // Kalınlık için offset

        // Horizontal arm of the L (with thickness)
        float horizontalEndX = leftSide ? x + length : x - length;
        
        // Ana çizgi
        drawLine(buffer, matrix, x, y, z, horizontalEndX, y, z, r, g, b, a);
        
        // Kalınlık için ek çizgiler
        for (int i = 1; i <= (int) thickness; i++) {
            float offset = i * halfThickness;
            drawLine(buffer, matrix, x, y + offset, z, horizontalEndX, y + offset, z, r, g, b, a);
            drawLine(buffer, matrix, x, y - offset, z, horizontalEndX, y - offset, z, r, g, b, a);
        }

        // Vertical arm of the L (with thickness)
        float verticalEndY = topSide ? y - length : y + length;
        
        // Ana çizgi
        drawLine(buffer, matrix, x, y, z, x, verticalEndY, z, r, g, b, a);
        
        // Kalınlık için ek çizgiler
        for (int i = 1; i <= (int) thickness; i++) {
            float offset = i * halfThickness;
            drawLine(buffer, matrix, x + offset, y, z, x + offset, verticalEndY, z, r, g, b, a);
            drawLine(buffer, matrix, x - offset, y, z, x - offset, verticalEndY, z, r, g, b, a);
        }
    }

    /**
     * Draws a line between two points using VertexConsumer
     * CRITICAL: Must include .normal() for every vertex to prevent crashes
     */
    private void drawLine(VertexConsumer buffer, Matrix4f matrix, 
                         float x1, float y1, float z1, float x2, float y2, float z2,
                         int r, int g, int b, int a) {
        // First vertex - MUST include normal
        buffer.vertex(matrix, x1, y1, z1)
              .color(r, g, b, a)
              .normal(0, 1, 0);

        // Second vertex - MUST include normal
        buffer.vertex(matrix, x2, y2, z2)
              .color(r, g, b, a)
              .normal(0, 1, 0);
    }

    /**
     * Gets the interpolated position of an entity for smooth rendering
     */
    private Vec3d getInterpolatedPos(Entity entity, float tickDelta) {
        double x = MathHelper.lerp(tickDelta, entity.lastRenderX, entity.getX());
        double y = MathHelper.lerp(tickDelta, entity.lastRenderY, entity.getY());
        double z = MathHelper.lerp(tickDelta, entity.lastRenderZ, entity.getZ());
        return new Vec3d(x, y, z);
    }

    /**
     * Calculates the color based on the selected color mode
     */
    private Color getColor(PlayerEntity player) {
        String mode = colorMode.getValue();
        
        switch (mode) {
            case "RGB Chroma":
                return getChromaColor();
                
            case "Rainbow Pulse":
                return getRainbowPulseColor();
                
            case "Health Based":
                return getHealthBasedColor(player);
                
            case "Static":
            default:
                return new Color(baseColor.getValue(), true);
        }
    }

    /**
     * Generates a rainbow chroma color based on time
     */
    private Color getChromaColor() {
        float hue = (System.currentTimeMillis() % 3600) / 3600.0f;
        Color chromaColor = Color.getHSBColor(hue, 1.0f, 1.0f);
        
        Color baseColorObj = new Color(baseColor.getValue(), true);
        return new Color(chromaColor.getRed(), chromaColor.getGreen(), chromaColor.getBlue(), baseColorObj.getAlpha());
    }

    /**
     * Generates a pulsing rainbow color
     */
    private Color getRainbowPulseColor() {
        float hue = (System.currentTimeMillis() % 3600) / 3600.0f;
        float brightness = (float) (Math.sin(System.currentTimeMillis() / 500.0) * 0.3 + 0.7);
        Color chromaColor = Color.getHSBColor(hue, 1.0f, brightness);
        
        Color baseColorObj = new Color(baseColor.getValue(), true);
        return new Color(chromaColor.getRed(), chromaColor.getGreen(), chromaColor.getBlue(), baseColorObj.getAlpha());
    }

    /**
     * Generates a color based on player's health (green = full, red = low)
     */
    private Color getHealthBasedColor(PlayerEntity player) {
        float healthPercent = player.getHealth() / player.getMaxHealth();
        healthPercent = MathHelper.clamp(healthPercent, 0.0f, 1.0f);
        
        // Interpolate from red (low health) to green (full health)
        int red = (int) (255 * (1.0f - healthPercent));
        int green = (int) (255 * healthPercent);
        int blue = 0;
        
        // Preserve alpha from base color
        Color baseColorObj = new Color(baseColor.getValue(), true);
        return new Color(red, green, blue, baseColorObj.getAlpha());
    }

    @Override
    public void onEnable() {
        lastFrameTime = System.currentTimeMillis();
        rotationAngle = 0f;
    }
}
