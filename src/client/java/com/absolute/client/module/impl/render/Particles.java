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

    private final ModeSetting mode = new ModeSetting("Mode", "Dollar", "Dollar", "Firefly", "Heart", "Snowflake", "Star", "Circle", "EndCrystal", "HitBubble", "Sunskin");
    private final NumberSetting count = new NumberSetting("Count", 50, 10, 200, 10);
    private final NumberSetting size = new NumberSetting("Size", 1.0, 0.1, 5.0, 0.1);
    private final NumberSetting range = new NumberSetting("Range", 20, 5, 50, 1);
    private final ColorSetting color = new ColorSetting("Color", new Color(0, 200, 255).getRGB());

    private final List<Particle> particleList = new ArrayList<>();
    private final Random random = new Random();

    public Particles() {
        super("Particles", "Renders ambient particles around you", Category.RENDER, 0);
        addSetting(mode);
        addSetting(count);
        addSetting(size);
        addSetting(range);
        addSetting(color);
    }

    private class Particle {
        Vec3d pos;
        Vec3d velocity;
        float age;
        float maxAge;

        public Particle(Vec3d pos) {
            this.pos = pos;
            this.velocity = new Vec3d(
                (random.nextDouble() - 0.5) * 0.05, 
                (random.nextDouble() - 0.5) * 0.05,
                (random.nextDouble() - 0.5) * 0.05
            );
            this.age = 0;
            this.maxAge = 100 + random.nextInt(100);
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
            p.pos = p.pos.add(p.velocity);
            p.age++;
            
            if (p.age >= p.maxAge || p.pos.distanceTo(mc.player.getPos()) > range.getValue().doubleValue() + 5) {
                it.remove();
            }
        }
    }

    public void onRender3D(MatrixStack matrices) {
        if (particleList.isEmpty()) return;

        matrices.push();
        Vec3d camPos = mc.gameRenderer.getCamera().getPos();
        matrices.translate(-camPos.x, -camPos.y, -camPos.z);

        RenderSystem.enableBlend();
        // Use additive blending for transparent "lighting" effect (removes black background)
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        RenderSystem.depthMask(false);
        // RenderSystem.disableDepthTest();

        String modeVal = mode.getValue();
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
             
             // Draw billboard quad
             buffer.vertex(matrix, -1, -1, 0).texture(0, 1).color(r, g, b, a);
             buffer.vertex(matrix, 1, -1, 0).texture(1, 1).color(r, g, b, a);
             buffer.vertex(matrix, 1, 1, 0).texture(1, 0).color(r, g, b, a);
             buffer.vertex(matrix, -1, 1, 0).texture(0, 0).color(r, g, b, a);
             
             matrices.pop();
        }
        
        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.depthMask(true);
        // RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        matrices.pop();
    }
}
