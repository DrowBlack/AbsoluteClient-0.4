package com.absolute.client.util.render.shaders;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

import java.awt.Color;

public class ShaderBridge {
    private static int vao = -1;
    private static int vbo = -1;

    public static void drawShaderRoundedRect(DrawContext ctx, float x, float y, float width, float height, float radius, Color color) {
        if (RectangleShader.INSTANCE == null) new RectangleShader();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        RectangleShader.INSTANCE.use();

        // 1. Matrisleri Gonder
        RectangleShader.INSTANCE.setUniformMatrix4f("ProjMat", RenderSystem.getProjectionMatrix());
        RectangleShader.INSTANCE.setUniformMatrix4f("ModelViewMat", ctx.getMatrices().peek().getPositionMatrix());

        // 2. Renk ve Boyutlari Gonder
        int program = RectangleShader.INSTANCE.programId;
        GL20.glUniform2f(GL20.glGetUniformLocation(program, "uSize"), width, height);
        GL20.glUniform1f(GL20.glGetUniformLocation(program, "uRadius"), radius);
        GL20.glUniform4f(GL20.glGetUniformLocation(program, "uColor"), color.getRed() / 255f, color.getGreen() / 255f, color.getBlue() / 255f, color.getAlpha() / 255f);

        // 3. Minecraft'i Atla, Dogrudan GPU'ya Cizdir!
        drawRawQuad(x, y, width, height);

        GL20.glUseProgram(0);
        RenderSystem.disableBlend();
    }

    public static void drawShaderGlow(DrawContext ctx, float x, float y, float width, float height, float radius, Color color) {
        float expansion = radius * 0.5f;
        Color shadowColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), 60); 
        drawShaderRoundedRect(ctx, x - expansion, y - expansion, width + (expansion * 2), height + (expansion * 2), radius + expansion, shadowColor);
    }

    public static void drawRawQuad(float x, float y, float width, float height) {
        if (vao == -1) {
            vao = GL30.glGenVertexArrays();
            vbo = GL15.glGenBuffers();
        }

        GL30.glBindVertexArray(vao);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo);

        // X, Y, U, V koordinatlari
        float[] vertices = {
            x, y, 0, 0,
            x, y + height, 0, 1,
            x + width, y + height, 1, 1,
            x, y, 0, 0,
            x + width, y + height, 1, 1,
            x + width, y, 1, 0
        };

        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, vertices, GL15.GL_STATIC_DRAW);

        GL20.glEnableVertexAttribArray(0); // Position (vec2)
        GL20.glVertexAttribPointer(0, 2, GL11.GL_FLOAT, false, 16, 0);

        GL20.glEnableVertexAttribArray(1); // UV0 (vec2)
        GL20.glVertexAttribPointer(1, 2, GL11.GL_FLOAT, false, 16, 8);

        GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, 6);

        GL20.glDisableVertexAttribArray(0);
        GL20.glDisableVertexAttribArray(1);
        GL30.glBindVertexArray(0);
    }
}