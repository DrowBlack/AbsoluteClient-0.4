package com.absolute.client.util.render.shaders;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.client.gl.ShaderProgramKeys;
import org.joml.Matrix4f;
import java.awt.Color;

public class ShaderBridge {

    public static void drawShaderRoundedRect(DrawContext ctx, float x, float y, float width, float height, float radius, Color color) {
        if (RectangleShader.INSTANCE == null) new RectangleShader();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        
        RectangleShader.INSTANCE.use();
        RectangleShader.INSTANCE.setUniform2f("uSize", width, height);
        RectangleShader.INSTANCE.setParameters(x, y, width, height, radius, color.getAlpha() / 255f, color, color, color, color);

        drawQuad(ctx, x, y, width, height);

        GlShader.stop();
        
        // METOD REFERANSI YERINE LAMBDA KULLANIMI (Kesin Cozum)
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
    }

    public static void drawShaderGlow(DrawContext ctx, float x, float y, float width, float height, float radius, Color color) {
        if (HudShader.INSTANCE == null) new HudShader();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        
        HudShader.INSTANCE.use();
        HudShader.INSTANCE.setParameters(x, y, width, height, radius, color);

        float exp = radius * 2.0f; 
        drawQuad(ctx, x - exp, y - exp, width + (exp * 2), height + (exp * 2));

        GlShader.stop();
        
        // AYNI DUZELTME BURAYA DA
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
    }

    private static void drawQuad(DrawContext ctx, float x, float y, float width, float height) {
        Matrix4f matrix = ctx.getMatrices().peek().getPositionMatrix();
        Tessellator tessellator = Tessellator.getInstance();
        
        // POSITION_TEXTURE formatini kullaniyoruz
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
        
        buffer.vertex(matrix, x, y + height, 0).texture(0f, 1f);
        buffer.vertex(matrix, x + width, y + height, 0).texture(1f, 1f);
        buffer.vertex(matrix, x + width, y, 0).texture(1f, 0f);
        buffer.vertex(matrix, x, y, 0).texture(0f, 0f);
        
        BufferRenderer.draw(buffer.end());
    }
}