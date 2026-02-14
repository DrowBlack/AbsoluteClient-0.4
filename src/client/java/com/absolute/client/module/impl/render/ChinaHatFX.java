package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;

public class ChinaHatFX extends Module {

    private final ColorSetting color = new ColorSetting("Color", new Color(255, 0, 0, 150).getRGB());
    private final BooleanSetting outline = new BooleanSetting("Outline", true);
    private final BooleanSetting others = new BooleanSetting("Others", false);

    public ChinaHatFX() {
        super("ChinaHatFX", "Renders a china hat on your head.", Category.RENDER, 0);
        addSetting(color);
        addSetting(outline);
        addSetting(others);
    }

    @Override
    public void onRender3D(WorldRenderContext context) {
        if (mc.player == null || mc.gameRenderer.getCamera() == null) return;
        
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

        // 1. Interpolate Entity Position
        // Fallback to 1.0f for tickDelta
        float tickDelta = 1.0f;
        
        double x = MathHelper.lerp(tickDelta, entity.lastRenderX, entity.getX());
        double y = MathHelper.lerp(tickDelta, entity.lastRenderY, entity.getY());
        double z = MathHelper.lerp(tickDelta, entity.lastRenderZ, entity.getZ());
        
        // Camera subtraction
        double rX = x - camPos.x;
        double rY = y - camPos.y;
        double rZ = z - camPos.z;

        matrices.push();
        matrices.translate(rX, rY, rZ); 
        
        // Apply Head Rotation
        // tickDelta is 1.0f, so interpolation is not needed (and prevHeadYaw might be missing)
        float currentYaw = entity.headYaw;
        // Correct rotation: Minecraft yaw is inverted/offset often. usually -yaw works.
        matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(-currentYaw));

        Matrix4f matrix = matrices.peek().getPositionMatrix();

        // 2. Geometry Calculation
        double headHeight = entity.getHeight(); 
        
        // Draw offsets relative to entity feet (0,0,0) after translation
        double topY = headHeight + 0.5; // Adjusted height
        double baseY = headHeight;      // Adjusted base 
        double radius = 0.6;            // Adjusted radius

        Color c = new Color(color.getValue(), true);
        float r = c.getRed() / 255f;
        float g = c.getGreen() / 255f;
        float b = c.getBlue() / 255f;
        float a = c.getAlpha() / 255f;

        // 3. Draw Body
        VertexConsumer buffer = context.consumers().getBuffer(RenderLayer.getLightning());
        
        int segments = 45; 
        for (int i = 0; i < segments; i++) {
            double angle1 = 2 * Math.PI * i / segments;
            double angle2 = 2 * Math.PI * (i + 1) / segments;
            
            float x1 = (float) (Math.cos(angle1) * radius);
            float z1 = (float) (Math.sin(angle1) * radius);
            float x2 = (float) (Math.cos(angle2) * radius);
            float z2 = (float) (Math.sin(angle2) * radius);
            
            // Draw Quad (Outside)
            buffer.vertex(matrix, 0, (float) topY, 0).color(r, g, b, a);
            buffer.vertex(matrix, x1, (float) baseY, z1).color(r, g, b, a);
            buffer.vertex(matrix, x2, (float) baseY, z2).color(r, g, b, a);
            buffer.vertex(matrix, 0, (float) topY, 0).color(r, g, b, a);

            // Draw Quad (Inside) - Reverse winding for visibility from below/inside
            buffer.vertex(matrix, 0, (float) topY, 0).color(r, g, b, a);
            buffer.vertex(matrix, x2, (float) baseY, z2).color(r, g, b, a);
            buffer.vertex(matrix, x1, (float) baseY, z1).color(r, g, b, a);
            buffer.vertex(matrix, 0, (float) topY, 0).color(r, g, b, a);
        }

        // 4. Draw Outline
        if (outline.getValue()) {
            VertexConsumer lineBuffer = context.consumers().getBuffer(RenderLayer.getLines());
            
            Color oc = new Color(borderColor(c)); 
            float or = oc.getRed() / 255f;
            float og = oc.getGreen() / 255f;
            float ob = oc.getBlue() / 255f;
            float oa = oc.getAlpha() / 255f; 
            
            // Base Ring
            for (int i = 0; i < segments; i++) {
                double angle1 = 2 * Math.PI * i / segments;
                double angle2 = 2 * Math.PI * (i + 1) / segments;
                
                float x1 = (float) (Math.cos(angle1) * radius);
                float z1 = (float) (Math.sin(angle1) * radius);
                float x2 = (float) (Math.cos(angle2) * radius);
                float z2 = (float) (Math.sin(angle2) * radius);
                
                lineBuffer.vertex(matrix, x1, (float) baseY, z1).color(or, og, ob, oa).normal(0, 1, 0);
                lineBuffer.vertex(matrix, x2, (float) baseY, z2).color(or, og, ob, oa).normal(0, 1, 0);
            }
        }

        matrices.pop();
    }
    
    private int borderColor(Color c) {
        return c.darker().getRGB(); 
    }
}
