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

/**
 * TargetESP - 2D Billboard Glowing Target Box
 * Renders glowing L-shaped corner brackets in front of players.
 * Optimized: cached Quaternionf, no java.awt.Color allocations.
 */
public class TargetESP extends Module {

    private final ModeSetting colorMode = new ModeSetting("Color Mode", "Static", "Static", "RGB Chroma", "Health Based", "Rainbow Pulse", "Gradient");
    private final ColorSetting baseColor = new ColorSetting("Base Color", 0xFFFF00FF);
    private final ColorSetting gradientColor = new ColorSetting("Gradient Color", 0xFF00FFFF);
    private final NumberSetting rotationSpeed = new NumberSetting("Rotation Speed", 2.0, 0.0, 10.0, 0.1);
    private final NumberSetting scale = new NumberSetting("Scale", 1.0, 0.3, 3.0, 0.05);
    private final NumberSetting distance = new NumberSetting("Distance", 0.5, 0.1, 2.0, 0.05);
    private final NumberSetting lineWidth = new NumberSetting("Line Width", 3.0, 1.0, 10.0, 0.5);
    private final NumberSetting glowRadius = new NumberSetting("Glow Radius", 0.15, 0.05, 0.5, 0.01);
    private final NumberSetting glowLayers = new NumberSetting("Glow Layers", 1.0, 1.0, 15.0, 1.0);
    private final NumberSetting glowIntensity = new NumberSetting("Glow Intensity", 1.5, 0.3, 3.0, 0.1);
    private final NumberSetting bracketSize = new NumberSetting("Bracket Size", 0.35, 0.1, 0.5, 0.05);
    private final NumberSetting opacity = new NumberSetting("Opacity", 255, 50, 255, 5);
    private final BooleanSetting pulse = new BooleanSetting("Pulse Effect", true);
    private final NumberSetting pulseSpeed = new NumberSetting("Pulse Speed", 2.0, 0.5, 5.0, 0.1);
    private final BooleanSetting renderThroughWalls = new BooleanSetting("Through Walls", true);

    // Animation state
    private float rotationAngle = 0f;
    private long lastFrameTime = System.currentTimeMillis();

    // Cached Quaternionf — reuse instead of 3 new allocations per player per frame
    private final Quaternionf qYaw = new Quaternionf();
    private final Quaternionf qPitch = new Quaternionf();
    private final Quaternionf qRoll = new Quaternionf();

    public TargetESP() {
        super("TargetESP", "2D billboard glowing target box in front of players", Category.RENDER, 0);
        addSetting(colorMode);
        addSetting(baseColor);
        addSetting(gradientColor);
        addSetting(rotationSpeed);
        addSetting(scale);
        addSetting(distance);
        addSetting(lineWidth);
        addSetting(glowRadius);
        addSetting(glowLayers);
        addSetting(glowIntensity);
        addSetting(bracketSize);
        addSetting(opacity);
        addSetting(pulse);
        addSetting(pulseSpeed);
        addSetting(renderThroughWalls);
    }

    @Override
    public void onRender3D(MatrixStack matrices) {
        if (mc.world == null || mc.player == null) return;

        long currentTime = System.currentTimeMillis();
        float deltaTime = (currentTime - lastFrameTime) / 1000.0f;
        lastFrameTime = currentTime;

        rotationAngle += rotationSpeed.getValue().floatValue() * deltaTime * 60f;
        if (rotationAngle >= 360f) rotationAngle -= 360f;

        Vec3d cameraPos = mc.gameRenderer.getCamera().getPos();
        VertexConsumerProvider.Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
        RenderLayer renderLayer = RenderLayer.getLines();

        float tickDelta = 1.0f;

        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof PlayerEntity player)) continue;
            if (entity == mc.player) continue;

            // Interpolated position
            double ix = MathHelper.lerp(tickDelta, entity.lastRenderX, entity.getX());
            double iy = MathHelper.lerp(tickDelta, entity.lastRenderY, entity.getY());
            double iz = MathHelper.lerp(tickDelta, entity.lastRenderZ, entity.getZ());

            Vec3d interpolatedPos = new Vec3d(ix, iy, iz);
            Vec3d playerToCamera = cameraPos.subtract(interpolatedPos).normalize();
            double dist = distance.getValue().doubleValue();
            Vec3d billboardPos = interpolatedPos.add(
                    playerToCamera.x * dist,
                    player.getHeight() * 0.6,
                    playerToCamera.z * dist
            );

            double renderX = billboardPos.x - cameraPos.x;
            double renderY = billboardPos.y - cameraPos.y;
            double renderZ = billboardPos.z - cameraPos.z;

            // Inline color calculation — no java.awt.Color
            int argb = getColorARGB(player);
            int cr = (argb >> 16) & 0xFF;
            int cg = (argb >> 8) & 0xFF;
            int cb = argb & 0xFF;
            int ca = (argb >> 24) & 0xFF;
            if (ca == 0) ca = 255;

            renderBillboardBox(matrices, immediate, renderLayer, renderX, renderY, renderZ,
                    cr, cg, cb, ca);
        }

        immediate.draw();
    }

    private void renderBillboardBox(MatrixStack matrices, VertexConsumerProvider provider,
                                     RenderLayer renderLayer, double x, double y, double z,
                                     int r, int g, int b, int a) {
        matrices.push();
        matrices.translate(x, y, z);

        // Billboard rotation — reuse cached Quaternionf instead of 3 new allocations
        qYaw.identity().rotationY((float) Math.toRadians(-mc.gameRenderer.getCamera().getYaw()));
        qPitch.identity().rotationX((float) Math.toRadians(mc.gameRenderer.getCamera().getPitch()));
        qRoll.identity().rotationZ((float) Math.toRadians(rotationAngle));

        matrices.multiply(qYaw);
        matrices.multiply(qPitch);
        matrices.multiply(qRoll);

        float s = scale.getValue().floatValue();
        if (pulse.getValue()) {
            float pulseValue = (float) Math.sin(System.currentTimeMillis() / 1000.0 * pulseSpeed.getValue().floatValue()) * 0.15f + 1.0f;
            s *= pulseValue;
        }

        int layers = (int) glowLayers.getValue().floatValue();
        float glowRad = glowRadius.getValue().floatValue();
        float intensity = glowIntensity.getValue().floatValue();
        float width = lineWidth.getValue().floatValue();

        for (int layer = 0; layer < layers; layer++) {
            float layerOffset = layer * glowRad;
            float layerScale = 1.0f + (layerOffset / s);
            float normalizedLayer = layer / (float) layers;
            float alphaMultiplier = (float) Math.pow(1.0f - normalizedLayer, 2.0) * intensity;

            int alpha = (int) (a * alphaMultiplier);
            alpha = Math.max(5, Math.min(255, alpha));

            float layerWidth = width * (1.0f + normalizedLayer * 0.5f);
            drawBracketBox(matrices, provider, renderLayer, s * layerScale, r, g, b, alpha, layerWidth);
        }

        matrices.pop();
    }

    private void drawBracketBox(MatrixStack matrices, VertexConsumerProvider provider,
                                 RenderLayer renderLayer, float size,
                                 int r, int g, int b, int a, float lineWidth) {
        VertexConsumer buffer = provider.getBuffer(renderLayer);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        float half = size / 2.0f;
        float bracketLen = size * bracketSize.getValue().floatValue();

        // Gradient mode - her köşe farklı renk
        if (colorMode.getValue().equals("Gradient")) {
            // Top-Left (corner 0)
            int color0 = getGradientColor(0);
            drawThickLBracket(buffer, matrix, -half, half, 0, bracketLen, true, true, 
                (color0 >> 16) & 0xFF, (color0 >> 8) & 0xFF, color0 & 0xFF, (color0 >> 24) & 0xFF, lineWidth);
            
            // Top-Right (corner 1)
            int color1 = getGradientColor(1);
            drawThickLBracket(buffer, matrix, half, half, 0, bracketLen, false, true, 
                (color1 >> 16) & 0xFF, (color1 >> 8) & 0xFF, color1 & 0xFF, (color1 >> 24) & 0xFF, lineWidth);
            
            // Bottom-Right (corner 2)
            int color2 = getGradientColor(2);
            drawThickLBracket(buffer, matrix, half, -half, 0, bracketLen, false, false, 
                (color2 >> 16) & 0xFF, (color2 >> 8) & 0xFF, color2 & 0xFF, (color2 >> 24) & 0xFF, lineWidth);
            
            // Bottom-Left (corner 3)
            int color3 = getGradientColor(3);
            drawThickLBracket(buffer, matrix, -half, -half, 0, bracketLen, true, false, 
                (color3 >> 16) & 0xFF, (color3 >> 8) & 0xFF, color3 & 0xFF, (color3 >> 24) & 0xFF, lineWidth);
        } else {
            // Normal mode - tek renk
            drawThickLBracket(buffer, matrix, -half, half, 0, bracketLen, true, true, r, g, b, a, lineWidth);
            drawThickLBracket(buffer, matrix, half, half, 0, bracketLen, false, true, r, g, b, a, lineWidth);
            drawThickLBracket(buffer, matrix, half, -half, 0, bracketLen, false, false, r, g, b, a, lineWidth);
            drawThickLBracket(buffer, matrix, -half, -half, 0, bracketLen, true, false, r, g, b, a, lineWidth);
        }
    }

    private void drawThickLBracket(VertexConsumer buffer, Matrix4f matrix, float x, float y, float z,
                                    float length, boolean leftSide, boolean topSide,
                                    int r, int g, int b, int a, float thickness) {
        // Kalınlık için daha iyi ölçekleme
        float thicknessScale = thickness * 0.002f; // Daha belirgin kalınlık
        float horizontalEndX = leftSide ? x + length : x - length;

        // Horizontal arm - ana çizgi ve kalınlık katmanları
        int thickLayers = Math.max(1, (int) (thickness * 2));
        for (int i = 0; i < thickLayers; i++) {
            float offset = (i - thickLayers / 2.0f) * thicknessScale;
            drawLineVert(buffer, matrix, x, y + offset, z, horizontalEndX, y + offset, z, r, g, b, a);
        }

        // Vertical arm - ana çizgi ve kalınlık katmanları
        float verticalEndY = topSide ? y - length : y + length;
        for (int i = 0; i < thickLayers; i++) {
            float offset = (i - thickLayers / 2.0f) * thicknessScale;
            drawLineVert(buffer, matrix, x + offset, y, z, x + offset, verticalEndY, z, r, g, b, a);
        }
    }

    private void drawLineVert(VertexConsumer buffer, Matrix4f matrix,
                               float x1, float y1, float z1, float x2, float y2, float z2,
                               int r, int g, int b, int a) {
        buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a).normal(0, 1, 0);
        buffer.vertex(matrix, x2, y2, z2).color(r, g, b, a).normal(0, 1, 0);
    }

    /**
     * Returns ARGB color as int — no java.awt.Color allocation.
     */
    private int getColorARGB(PlayerEntity player) {
        String mode = colorMode.getValue();
        int base = baseColor.getValue();
        int opacityValue = opacity.getValue().intValue();

        switch (mode) {
            case "RGB Chroma": {
                float hue = (System.currentTimeMillis() % 3600) / 3600.0f;
                int rgb = java.awt.Color.HSBtoRGB(hue, 1.0f, 1.0f);
                return (opacityValue << 24) | (rgb & 0x00FFFFFF);
            }
            case "Rainbow Pulse": {
                float hue = (System.currentTimeMillis() % 3600) / 3600.0f;
                float brightness = (float) (Math.sin(System.currentTimeMillis() / 500.0) * 0.3 + 0.7);
                int rgb = java.awt.Color.HSBtoRGB(hue, 1.0f, brightness);
                return (opacityValue << 24) | (rgb & 0x00FFFFFF);
            }
            case "Health Based": {
                float hp = player.getHealth() / player.getMaxHealth();
                hp = MathHelper.clamp(hp, 0.0f, 1.0f);
                int red = (int) (255 * (1.0f - hp));
                int green = (int) (255 * hp);
                return (opacityValue << 24) | (red << 16) | (green << 8);
            }
            case "Gradient": {
                // Gradient mode - will be interpolated per corner
                return (opacityValue << 24) | (base & 0x00FFFFFF);
            }
            default:
                // Static mode
                return (opacityValue << 24) | (base & 0x00FFFFFF);
        }
    }
    
    /**
     * Get gradient color for specific corner (0-3)
     */
    private int getGradientColor(int corner) {
        int base = baseColor.getValue();
        int gradient = gradientColor.getValue();
        int opacityValue = opacity.getValue().intValue();
        
        // Extract RGB components
        int r1 = (base >> 16) & 0xFF;
        int g1 = (base >> 8) & 0xFF;
        int b1 = base & 0xFF;
        
        int r2 = (gradient >> 16) & 0xFF;
        int g2 = (gradient >> 8) & 0xFF;
        int b2 = gradient & 0xFF;
        
        // Interpolate based on corner (0=top-left, 1=top-right, 2=bottom-right, 3=bottom-left)
        float t = corner / 3.0f;
        
        int r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t);
        int b = (int) (b1 + (b2 - b1) * t);
        
        return (opacityValue << 24) | (r << 16) | (g << 8) | b;
    }

    @Override
    public void onEnable() {
        lastFrameTime = System.currentTimeMillis();
        rotationAngle = 0f;
    }
}
