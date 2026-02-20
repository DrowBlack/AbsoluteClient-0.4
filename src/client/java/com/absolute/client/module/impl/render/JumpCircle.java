package com.absolute.client.module.impl.render;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.BooleanSetting;
import com.absolute.client.settings.ColorSetting;
import com.absolute.client.settings.ModeSetting;
import com.absolute.client.settings.NumberSetting;
import com.absolute.client.util.render.TextureStorage;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.*;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class JumpCircle extends Module {

    private final ModeSetting mode = new ModeSetting("Mode", "Default", "Default", "Portal", "Custom");
    private final BooleanSetting easeOut = new BooleanSetting("EaseOut", true);
    private final NumberSetting rotateSpeed = new NumberSetting("RotateSpeed", 2, 0.5, 5, 0.1);
    private final NumberSetting circleScale = new NumberSetting("CircleScale", 1, 0.5, 5, 0.1);
    private final BooleanSetting onlySelf = new BooleanSetting("OnlySelf", false);
    private final ColorSetting color = new ColorSetting("Color", 0xFFFFFFFF); // Standard white, can be tinted

    private final List<Circle> circles = new ArrayList<>();
    private final List<PlayerEntity> cache = new CopyOnWriteArrayList<>();

    public JumpCircle() {
        super("JumpCircle", "Renders a circle when players jump.", Category.RENDER, 0);
        addSetting(mode);
        addSetting(easeOut);
        addSetting(rotateSpeed);
        addSetting(circleScale);
        addSetting(onlySelf);
        addSetting(color);
    }

    @Override
    public void onTick() {
        if (mc.world == null || mc.player == null) return;

        for (PlayerEntity pl : mc.world.getPlayers()) {
            if (!cache.contains(pl) && pl.isOnGround() && (mc.player == pl || !onlySelf.getValue())) {
                cache.add(pl);
            }
        }

        cache.forEach(pl -> {
            if (pl != null && !pl.isOnGround()) {
                circles.add(new Circle(new Vec3d(pl.getX(), Math.floor(pl.getY()) + 0.05, pl.getZ()), System.currentTimeMillis()));
                cache.remove(pl);
            }
        });

        // Cleanup cache if players are removed or invalid
        cache.removeIf(pl -> pl == null || !pl.isAlive() || !mc.world.getPlayers().contains(pl));

        circles.removeIf(c -> System.currentTimeMillis() - c.startTime > (easeOut.getValue() ? 5000 : 6000));
    }

    @Override
    public void onRender3D(MatrixStack stack) {
        if (circles.isEmpty()) return;
        
        RenderSystem.disableCull(); // Disable cull before drawing
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        
        // Select texture
        if (mode.is("Portal")) {
            RenderSystem.setShaderTexture(0, TextureStorage.bubble); // Use bubble as portal placeholder or similar
        } else if (mode.is("Custom")) {
             // Use custom if available, otherwise default
             RenderSystem.setShaderTexture(0, TextureStorage.default_circle);
        } else {
            RenderSystem.setShaderTexture(0, TextureStorage.default_circle);
        }

        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        
        // We use immediate mode or Tessellator manually
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        // Reverse to draw usually implicitly handles order, but here we can just iterate
        // Collections.reverse(circles); // If needed for transparency sorting

        for (Circle c : circles) {
            long passedTime = System.currentTimeMillis() - c.startTime;
            
            // Explicitly enable texture (though shader should handle it, redundancy helps in 1.21)
            RenderSystem.enableBlend();
            
            float colorAnim = (float) (passedTime) / 6000f; 
            // Simple ease out logic
            float progress = (float) passedTime / 5000f;
            float sizeAnim = (float)circleScale.getValue().floatValue() - (float) Math.pow(1 - (progress * (easeOut.getValue() ? 2f : 1f)), 4);
            
            if (sizeAnim < 0) sizeAnim = 0;

            stack.push();
            stack.translate(c.pos().x - mc.getEntityRenderDispatcher().camera.getPos().getX(), 
                          c.pos().y - mc.getEntityRenderDispatcher().camera.getPos().getY(), 
                          c.pos().z - mc.getEntityRenderDispatcher().camera.getPos().getZ());
            
            stack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90));
            stack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(sizeAnim * (float)rotateSpeed.getValue().floatValue() * 100f)); // Speed scaling
            
            float scale = sizeAnim * 2f;
            stack.scale(scale, scale, scale);
            
            Matrix4f matrix = stack.peek().getPositionMatrix();
            
            // Draw quad centered
            float alpha = 1.0f - progress;
            if (alpha < 0) alpha = 0;
            if (alpha > 1) alpha = 1;
            
            Color col = new Color(color.getValue());
            int r = col.getRed();
            int g = col.getGreen();
            int b = col.getBlue();
            int a = (int)(alpha * 255);

            buffer.vertex(matrix, -1, -1, 0).texture(0, 0).color(r, g, b, a);
            buffer.vertex(matrix, 1, -1, 0).texture(1, 0).color(r, g, b, a);
            buffer.vertex(matrix, 1, 1, 0).texture(1, 1).color(r, g, b, a);
            buffer.vertex(matrix, -1, 1, 0).texture(0, 1).color(r, g, b, a);

            stack.pop();
        }
        
        BufferRenderer.drawWithGlobalProgram(buffer.end());
        
        RenderSystem.enableCull(); // Restore cull
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
    }
    
    public record Circle(Vec3d pos, long startTime) {
    }
}
