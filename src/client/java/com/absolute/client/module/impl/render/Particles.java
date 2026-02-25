package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.client.gl.ShaderProgramKeys;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class Particles extends Module {

    private final ModeSetting mode = new ModeSetting("Mode", "Dollar", "Dollar", "Firefly", "Heart", "Snowflake", "Star", "Circle", "EndCrystal", "HitBubble", "Box");
    private final NumberSetting count = new NumberSetting("Count", 50, 10, 200, 10);
    private final NumberSetting size = new NumberSetting("Size", 1.0, 0.1, 5.0, 0.1);
    private final NumberSetting range = new NumberSetting("Range", 20, 5, 50, 1);
    private final NumberSetting boxRotationSpeed = new NumberSetting("Box Rotation Speed", 0.04, 0.01, 0.2, 0.01);
    private final NumberSetting boxMotionDecay = new NumberSetting("Box Motion Decay", 0.98, 0.9, 1.0, 0.01);
    private final com.absolute.client.settings.BooleanSetting boxFilled = new com.absolute.client.settings.BooleanSetting("Box Filled", false);
    private final NumberSetting boxFilledAlpha = new NumberSetting("Box Filled Alpha", 0.3, 0.1, 1.0, 0.05);
    private final ColorSetting color = new ColorSetting("Color", new Color(0, 200, 255).getRGB());

    private final List<Particle> particleList = new ArrayList<>();
    private final Random random = new Random();

    public Particles() {
        super("Particles", "Renders ambient particles around you", Category.RENDER, 0);
        addSetting(mode);
        addSetting(count);
        addSetting(size);
        addSetting(range);
        addSetting(boxRotationSpeed);
        addSetting(boxMotionDecay);
        addSetting(boxFilled);
        addSetting(boxFilledAlpha);
        addSetting(color);

        boxRotationSpeed.setVisible(() -> mode.getValue().equals("Box"));
        boxMotionDecay.setVisible(() -> mode.getValue().equals("Box"));
        boxFilled.setVisible(() -> mode.getValue().equals("Box"));
        boxFilledAlpha.setVisible(() -> mode.getValue().equals("Box") && boxFilled.getValue());
    }

    private class Particle {
        Vec3d pos;
        Vec3d prevPos;
        Vec3d velocity;
        Vec3d rotation;
        Vec3d prevRotation;
        Vec3d rotationVelocity;
        float age;
        float maxAge;
        long spawnTime;

        public Particle(Vec3d pos) {
            this.pos = pos;
            this.prevPos = pos;
            this.velocity = new Vec3d(
                (random.nextDouble() - 0.5) * 0.05,
                (random.nextDouble() - 0.5) * 0.05,
                (random.nextDouble() - 0.5) * 0.05
            );
            this.rotation = new Vec3d(
                (random.nextDouble() - 0.5) * Math.PI * 2,
                (random.nextDouble() - 0.5) * Math.PI * 2,
                (random.nextDouble() - 0.5) * Math.PI * 2
            );
            this.prevRotation = this.rotation;
            this.rotationVelocity = new Vec3d(
                (random.nextDouble() - 0.5) * boxRotationSpeed.getValue().doubleValue(),
                (random.nextDouble() - 0.5) * boxRotationSpeed.getValue().doubleValue(),
                (random.nextDouble() - 0.5) * boxRotationSpeed.getValue().doubleValue()
            );
            this.age = 0;
            this.maxAge = 100 + random.nextInt(100);
            this.spawnTime = System.currentTimeMillis();
        }

        public void update() {
            this.prevPos = this.pos;
            this.prevRotation = this.rotation;
            this.pos = this.pos.add(this.velocity);
            this.rotation = this.rotation.add(this.rotationVelocity);
            this.velocity = this.velocity.multiply(boxMotionDecay.getValue().doubleValue());
            this.rotationVelocity = this.rotationVelocity.multiply(boxMotionDecay.getValue().doubleValue());
            this.age++;
        }

        public float getAlpha() {
            long currentTime = System.currentTimeMillis();
            long elapsed = currentTime - spawnTime;
            long fadeInDuration = 300;
            long fadeOutStart = (long)(maxAge * 50) - 300;

            if (elapsed < fadeInDuration) {
                return (float)elapsed / fadeInDuration;
            } else if (age * 50 > fadeOutStart) {
                return 1.0f - ((age * 50 - fadeOutStart) / 300.0f);
            }
            return 1.0f;
        }
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;

        // Spawn particles
        while (particleList.size() < count.getValue().intValue()) {
            double r = range.getValue().doubleValue();
            double x = mc.player.getX() + (random.nextDouble() - 0.5) * r * 2;
            double y = mc.player.getY() + (random.nextDouble() - 0.5) * r * 2;
            double z = mc.player.getZ() + (random.nextDouble() - 0.5) * r * 2;
            particleList.add(new Particle(new Vec3d(x, y, z)));
        }

        // Update particles
        Iterator<Particle> it = particleList.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            p.update();

            if (p.age >= p.maxAge || p.pos.distanceTo(mc.player.getPos()) > range.getValue().doubleValue() + 5) {
                it.remove();
            }
        }
    }

    public void onRender3D(MatrixStack matrices) {
        if (particleList.isEmpty()) return;

        String modeVal = mode.getValue();

        if (modeVal.equals("Box")) {
            renderBoxParticles(matrices);
        } else {
            renderTextureParticles(matrices, modeVal);
        }
    }

    private void renderBoxParticles(MatrixStack matrices) {
        matrices.push();
        Vec3d camPos = mc.gameRenderer.getCamera().getPos();

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);

        Color c = new Color(color.getRGB());

        // Render filled boxes if enabled
        if (boxFilled.getValue()) {
            RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

            for (Particle p : particleList) {
                float alpha = p.getAlpha() * boxFilledAlpha.getValue().floatValue();
                if (alpha <= 0) continue;

                matrices.push();
                Vec3d renderPos = p.prevPos.lerp(p.pos, mc.getRenderTickCounter().getTickDelta(false));
                Vec3d renderRot = p.prevRotation.lerp(p.rotation, mc.getRenderTickCounter().getTickDelta(false));

                matrices.translate(renderPos.x - camPos.x, renderPos.y - camPos.y, renderPos.z - camPos.z);
                matrices.multiply(new Quaternionf().rotationXYZ((float)renderRot.x, (float)renderRot.y, (float)renderRot.z));

                float s = size.getValue().floatValue() * 0.15f;
                matrices.scale(s, s, s);

                Matrix4f matrix = matrices.peek().getPositionMatrix();

                int r = c.getRed();
                int g = c.getGreen();
                int b = c.getBlue();
                int a = (int)(alpha * 255);

                // Draw filled box faces
                drawFilledBox(buffer, matrix, r, g, b, a);

                matrices.pop();
            }

            BufferRenderer.drawWithGlobalProgram(buffer.end());
        }

        // Render box outlines
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        for (Particle p : particleList) {
            float alpha = p.getAlpha() * 0.8f;
            if (alpha <= 0) continue;

            matrices.push();
            Vec3d renderPos = p.prevPos.lerp(p.pos, mc.getRenderTickCounter().getTickDelta(false));
            Vec3d renderRot = p.prevRotation.lerp(p.rotation, mc.getRenderTickCounter().getTickDelta(false));

            matrices.translate(renderPos.x - camPos.x, renderPos.y - camPos.y, renderPos.z - camPos.z);
            matrices.multiply(new Quaternionf().rotationXYZ((float)renderRot.x, (float)renderRot.y, (float)renderRot.z));

            float s = size.getValue().floatValue() * 0.15f;
            matrices.scale(s, s, s);

            Matrix4f matrix = matrices.peek().getPositionMatrix();

            int r = c.getRed();
            int g = c.getGreen();
            int b = c.getBlue();
            int a = (int)(alpha * 255);

            // Draw box edges
            drawBoxEdges(buffer, matrix, r, g, b, a);

            matrices.pop();
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        matrices.pop();
    }

    private void drawFilledBox(BufferBuilder buffer, Matrix4f matrix, int r, int g, int b, int a) {
        // Front face (Z+)
        buffer.vertex(matrix, -0.5f, -0.5f, 0.5f).color(r, g, b, a);
        buffer.vertex(matrix, 0.5f, -0.5f, 0.5f).color(r, g, b, a);
        buffer.vertex(matrix, 0.5f, 0.5f, 0.5f).color(r, g, b, a);
        buffer.vertex(matrix, -0.5f, 0.5f, 0.5f).color(r, g, b, a);

        // Back face (Z-)
        buffer.vertex(matrix, -0.5f, -0.5f, -0.5f).color(r, g, b, a);
        buffer.vertex(matrix, -0.5f, 0.5f, -0.5f).color(r, g, b, a);
        buffer.vertex(matrix, 0.5f, 0.5f, -0.5f).color(r, g, b, a);
        buffer.vertex(matrix, 0.5f, -0.5f, -0.5f).color(r, g, b, a);

        // Top face (Y+)
        buffer.vertex(matrix, -0.5f, 0.5f, -0.5f).color(r, g, b, a);
        buffer.vertex(matrix, -0.5f, 0.5f, 0.5f).color(r, g, b, a);
        buffer.vertex(matrix, 0.5f, 0.5f, 0.5f).color(r, g, b, a);
        buffer.vertex(matrix, 0.5f, 0.5f, -0.5f).color(r, g, b, a);

        // Bottom face (Y-)
        buffer.vertex(matrix, -0.5f, -0.5f, -0.5f).color(r, g, b, a);
        buffer.vertex(matrix, 0.5f, -0.5f, -0.5f).color(r, g, b, a);
        buffer.vertex(matrix, 0.5f, -0.5f, 0.5f).color(r, g, b, a);
        buffer.vertex(matrix, -0.5f, -0.5f, 0.5f).color(r, g, b, a);

        // Right face (X+)
        buffer.vertex(matrix, 0.5f, -0.5f, -0.5f).color(r, g, b, a);
        buffer.vertex(matrix, 0.5f, 0.5f, -0.5f).color(r, g, b, a);
        buffer.vertex(matrix, 0.5f, 0.5f, 0.5f).color(r, g, b, a);
        buffer.vertex(matrix, 0.5f, -0.5f, 0.5f).color(r, g, b, a);

        // Left face (X-)
        buffer.vertex(matrix, -0.5f, -0.5f, -0.5f).color(r, g, b, a);
        buffer.vertex(matrix, -0.5f, -0.5f, 0.5f).color(r, g, b, a);
        buffer.vertex(matrix, -0.5f, 0.5f, 0.5f).color(r, g, b, a);
        buffer.vertex(matrix, -0.5f, 0.5f, -0.5f).color(r, g, b, a);
    }

    private void drawBoxEdges(BufferBuilder buffer, Matrix4f matrix, int r, int g, int b, int a) {
        // Bottom face
        buffer.vertex(matrix, -0.5f, -0.5f, -0.5f).color(r, g, b, a);
        buffer.vertex(matrix, 0.5f, -0.5f, -0.5f).color(r, g, b, a);

        buffer.vertex(matrix, 0.5f, -0.5f, -0.5f).color(r, g, b, a);
        buffer.vertex(matrix, 0.5f, -0.5f, 0.5f).color(r, g, b, a);

        buffer.vertex(matrix, 0.5f, -0.5f, 0.5f).color(r, g, b, a);
        buffer.vertex(matrix, -0.5f, -0.5f, 0.5f).color(r, g, b, a);

        buffer.vertex(matrix, -0.5f, -0.5f, 0.5f).color(r, g, b, a);
        buffer.vertex(matrix, -0.5f, -0.5f, -0.5f).color(r, g, b, a);

        // Top face
        buffer.vertex(matrix, -0.5f, 0.5f, -0.5f).color(r, g, b, a);
        buffer.vertex(matrix, 0.5f, 0.5f, -0.5f).color(r, g, b, a);

        buffer.vertex(matrix, 0.5f, 0.5f, -0.5f).color(r, g, b, a);
        buffer.vertex(matrix, 0.5f, 0.5f, 0.5f).color(r, g, b, a);

        buffer.vertex(matrix, 0.5f, 0.5f, 0.5f).color(r, g, b, a);
        buffer.vertex(matrix, -0.5f, 0.5f, 0.5f).color(r, g, b, a);

        buffer.vertex(matrix, -0.5f, 0.5f, 0.5f).color(r, g, b, a);
        buffer.vertex(matrix, -0.5f, 0.5f, -0.5f).color(r, g, b, a);

        // Vertical edges
        buffer.vertex(matrix, -0.5f, -0.5f, -0.5f).color(r, g, b, a);
        buffer.vertex(matrix, -0.5f, 0.5f, -0.5f).color(r, g, b, a);

        buffer.vertex(matrix, 0.5f, -0.5f, -0.5f).color(r, g, b, a);
        buffer.vertex(matrix, 0.5f, 0.5f, -0.5f).color(r, g, b, a);

        buffer.vertex(matrix, 0.5f, -0.5f, 0.5f).color(r, g, b, a);
        buffer.vertex(matrix, 0.5f, 0.5f, 0.5f).color(r, g, b, a);

        buffer.vertex(matrix, -0.5f, -0.5f, 0.5f).color(r, g, b, a);
        buffer.vertex(matrix, -0.5f, 0.5f, 0.5f).color(r, g, b, a);

        // Internal diagonals for extra detail
        buffer.vertex(matrix, -0.5f, -0.5f, -0.5f).color(r, g, b, (int)(a * 0.5f));
        buffer.vertex(matrix, 0.5f, 0.5f, 0.5f).color(r, g, b, (int)(a * 0.5f));

        buffer.vertex(matrix, 0.5f, -0.5f, -0.5f).color(r, g, b, (int)(a * 0.5f));
        buffer.vertex(matrix, -0.5f, 0.5f, 0.5f).color(r, g, b, (int)(a * 0.5f));

        buffer.vertex(matrix, -0.5f, -0.5f, 0.5f).color(r, g, b, (int)(a * 0.5f));
        buffer.vertex(matrix, 0.5f, 0.5f, -0.5f).color(r, g, b, (int)(a * 0.5f));

        buffer.vertex(matrix, 0.5f, -0.5f, 0.5f).color(r, g, b, (int)(a * 0.5f));
        buffer.vertex(matrix, -0.5f, 0.5f, -0.5f).color(r, g, b, (int)(a * 0.5f));
    }

    private void renderTextureParticles(MatrixStack matrices, String modeVal) {
        matrices.push();
        Vec3d camPos = mc.gameRenderer.getCamera().getPos();
        matrices.translate(-camPos.x, -camPos.y, -camPos.z);

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.depthMask(false);

        String fileName = modeVal.toLowerCase() + ".png";

        if (modeVal.equals("EndCrystal")) fileName = "end_crystal2.png";

        Identifier texture = Identifier.of("thunderhack", "textures/particles/" + fileName);

        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        Quaternionf camRot = mc.gameRenderer.getCamera().getRotation();

        Color c = new Color(color.getRGB());
        int r = c.getRed();
        int g = c.getGreen();
        int b = c.getBlue();

        float s = size.getValue().floatValue() * 0.2f;

        for (Particle p : particleList) {
             float alpha = 1.0f - (p.age / p.maxAge);
             int a = (int)(alpha * 255);
             if (a < 0) a = 0;
             if (a > 255) a = 255;

             matrices.push();
             matrices.translate(p.pos.x, p.pos.y, p.pos.z);
             matrices.multiply(camRot);
             matrices.scale(s, s, s);

             Matrix4f matrix = matrices.peek().getPositionMatrix();

             buffer.vertex(matrix, -1, -1, 0).texture(0, 1).color(r, g, b, a);
             buffer.vertex(matrix, 1, -1, 0).texture(1, 1).color(r, g, b, a);
             buffer.vertex(matrix, 1, 1, 0).texture(1, 0).color(r, g, b, a);
             buffer.vertex(matrix, -1, 1, 0).texture(0, 0).color(r, g, b, a);

             matrices.pop();
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        matrices.pop();
    }
}
